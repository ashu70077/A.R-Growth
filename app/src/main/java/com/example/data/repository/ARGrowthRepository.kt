package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AppNotification
import com.example.data.model.AuditLogEntry
import com.example.data.model.GrowthPlan
import com.example.data.model.KycRecord
import com.example.data.model.KycStatus
import com.example.data.model.NotificationCategory
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.UserWallet
import com.example.data.model.WithdrawalRecord
import com.example.data.model.WithdrawalStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ARGrowthRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be authenticated before performing this operation")
    }

    // --- USER PROFILE ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(UserProfile::class.java) else null
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    throw e
                }
        )
    }

    fun createOrUpdateProfile(profile: UserProfile, onComplete: (Boolean, String) -> Unit) {
        val path = "users/${profile.userId}"
        val userMap = hashMapOf<String, Any>(
            "userId" to profile.userId,
            "fullName" to profile.fullName,
            "email" to profile.email,
            "mobile" to profile.mobile,
            "referralCode" to profile.referralCode,
            "referredBy" to profile.referredBy,
            "vipLevel" to profile.vipLevel,
            "kycStatus" to profile.kycStatus,
            "status" to profile.status,
            "role" to profile.role,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (profile.createdAt == null) {
            userMap["createdAt"] = FieldValue.serverTimestamp()
        }

        db.collection("users").document(profile.userId)
            .set(userMap, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                createWalletIfNotExist(profile.userId)
                onComplete(true, "Profile updated successfully")
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.WRITE, path)
                onComplete(false, e.localizedMessage ?: "Failed to save profile")
            }
    }

    // --- WALLET ---
    fun observeWallet(userId: String): Flow<UserWallet?> = flow {
        val path = "wallets/$userId"
        emitAll(
            db.collection("wallets").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(UserWallet::class.java) else null
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    throw e
                }
        )
    }

    fun createWalletIfNotExist(userId: String) {
        val path = "wallets/$userId"
        val docRef = db.collection("wallets").document(userId)
        docRef.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val initWallet = hashMapOf<String, Any>(
                    "userId" to userId,
                    "availableBalance" to 0.0,
                    "pendingBalance" to 0.0,
                    "totalDeposited" to 0.0,
                    "totalWithdrawn" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(initWallet).addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.CREATE, path)
                }
            }
        }.addOnFailureListener { e ->
            handleFirestoreError(e, OperationType.GET, path)
        }
    }

    // --- TRANSACTIONS ---
    fun observeTransactions(userId: String): Flow<List<TransactionRecord>> = flow {
        val path = "transactions"
        emitAll(
            db.collection("transactions")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TransactionRecord::class.java)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    throw e
                }
        )
    }

    fun createDepositOrder(
        userId: String,
        amount: Double,
        paymentMethod: String,
        reference: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val txId = "DEP-" + UUID.randomUUID().toString().take(8).uppercase()
        val path = "transactions/$txId"
        val txMap = hashMapOf<String, Any>(
            "id" to txId,
            "userId" to userId,
            "type" to TransactionType.DEPOSIT.name,
            "amount" to amount,
            "status" to TransactionStatus.PENDING.name,
            "description" to "Deposit via $paymentMethod ($reference)",
            "referenceId" to reference,
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("transactions").document(txId)
            .set(txMap)
            .addOnSuccessListener {
                // Update pending balance in wallet
                db.collection("wallets").document(userId)
                    .update("pendingBalance", FieldValue.increment(amount))
                onComplete(true, txId)
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.CREATE, path)
                onComplete(false, e.localizedMessage ?: "Failed to create deposit order")
            }
    }

    fun submitWithdrawal(
        userId: String,
        amount: Double,
        method: String,
        details: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val withdrawalId = "WTH-" + UUID.randomUUID().toString().take(8).uppercase()
        val path = "withdrawals/$withdrawalId"

        // First deduct from available balance and set pending
        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            val available = snap.getDouble("availableBalance") ?: 0.0
            if (available < amount) {
                onComplete(false, "Insufficient available balance for withdrawal")
                return@addOnSuccessListener
            }

            val withdrawalData = hashMapOf<String, Any>(
                "id" to withdrawalId,
                "userId" to userId,
                "amount" to amount,
                "payoutMethod" to method,
                "payoutDetails" to details,
                "status" to WithdrawalStatus.PENDING.name,
                "rejectionReason" to "",
                "createdAt" to FieldValue.serverTimestamp()
            )

            val txId = "TX-WTH-" + UUID.randomUUID().toString().take(6).uppercase()
            val txMap = hashMapOf<String, Any>(
                "id" to txId,
                "userId" to userId,
                "type" to TransactionType.WITHDRAWAL.name,
                "amount" to amount,
                "status" to TransactionStatus.PROCESSING.name,
                "description" to "Withdrawal request to $method ($details)",
                "referenceId" to withdrawalId,
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.collection("withdrawals").document(withdrawalId).set(withdrawalData)
                .addOnSuccessListener {
                    db.collection("transactions").document(txId).set(txMap)
                    walletRef.update(
                        "availableBalance", FieldValue.increment(-amount),
                        "pendingBalance", FieldValue.increment(amount)
                    )
                    onComplete(true, withdrawalId)
                }
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.CREATE, path)
                    onComplete(false, e.localizedMessage ?: "Withdrawal submission failed")
                }
        }.addOnFailureListener { e ->
            handleFirestoreError(e, OperationType.GET, "wallets/$userId")
            onComplete(false, "Failed to verify balance")
        }
    }

    // --- KYC ---
    fun observeKyc(userId: String): Flow<KycRecord?> = flow {
        val path = "kyc/$userId"
        emitAll(
            db.collection("kyc").document(userId)
                .snapshots()
                .map { if (it.exists()) it.toObject(KycRecord::class.java) else null }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    throw e
                }
        )
    }

    fun submitKyc(kyc: KycRecord, onComplete: (Boolean, String) -> Unit) {
        val path = "kyc/${kyc.userId}"
        val map = hashMapOf<String, Any>(
            "userId" to kyc.userId,
            "fullName" to kyc.fullName,
            "documentType" to kyc.documentType,
            "documentNumber" to kyc.documentNumber,
            "address" to kyc.address,
            "status" to KycStatus.PENDING.name,
            "rejectionReason" to "",
            "submittedAt" to FieldValue.serverTimestamp()
        )

        db.collection("kyc").document(kyc.userId)
            .set(map)
            .addOnSuccessListener {
                db.collection("users").document(kyc.userId)
                    .update("kycStatus", KycStatus.PENDING.name)
                onComplete(true, "KYC documents submitted for review")
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.WRITE, path)
                onComplete(false, e.localizedMessage ?: "KYC submission failed")
            }
    }

    // --- PLANS ---
    fun observePlans(): Flow<List<GrowthPlan>> = flow {
        val path = "plans"
        emitAll(
            db.collection("plans")
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(GrowthPlan::class.java)
                    if (items.isEmpty()) {
                        getDefaultPlans()
                    } else items
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    emit(getDefaultPlans())
                }
        )
    }

    fun getDefaultPlans(): List<GrowthPlan> {
        return listOf(
            GrowthPlan(
                id = "plan-arg-steady-01",
                title = "A.R Steady Alpha",
                category = "Steady",
                minAmount = 500.0,
                durationDays = 30,
                expectedReturnRate = 8.5,
                riskLevel = "Conservative",
                active = true,
                terms = "Low volatility sovereign & debt allocation with statutory quarterly auditing."
            ),
            GrowthPlan(
                id = "plan-arg-benefit-02",
                title = "A.R Dynamic Growth",
                category = "Benefits",
                minAmount = 1500.0,
                durationDays = 45,
                expectedReturnRate = 14.2,
                riskLevel = "Moderate",
                active = true,
                terms = "Multi-sector diversified corporate portfolio with scheduled yield realization."
            ),
            GrowthPlan(
                id = "plan-arg-event-03",
                title = "A.R Fintech Elite Tier",
                category = "Event",
                minAmount = 5000.0,
                durationDays = 60,
                expectedReturnRate = 19.5,
                riskLevel = "High Alpha",
                active = true,
                terms = "Private equity & structured trade financing. Regulated tenure settlement."
            )
        )
    }

    fun investInPlan(
        userId: String,
        plan: GrowthPlan,
        amount: Double,
        onComplete: (Boolean, String) -> Unit
    ) {
        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            val available = snap.getDouble("availableBalance") ?: 0.0
            if (available < amount) {
                onComplete(false, "Insufficient balance in wallet")
                return@addOnSuccessListener
            }

            val txId = "INV-" + UUID.randomUUID().toString().take(8).uppercase()
            val txMap = hashMapOf<String, Any>(
                "id" to txId,
                "userId" to userId,
                "type" to TransactionType.PLAN_INVEST.name,
                "amount" to amount,
                "status" to TransactionStatus.SUCCESS.name,
                "description" to "Subscribed to ${plan.title} (${plan.durationDays} Days)",
                "referenceId" to plan.id,
                "createdAt" to FieldValue.serverTimestamp()
            )

            walletRef.update("availableBalance", FieldValue.increment(-amount))
            db.collection("transactions").document(txId).set(txMap)
                .addOnSuccessListener {
                    onComplete(true, "Successfully invested ₹$amount in ${plan.title}")
                }
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.CREATE, "transactions/$txId")
                    onComplete(false, e.localizedMessage ?: "Failed to log subscription")
                }
        }.addOnFailureListener { e ->
            handleFirestoreError(e, OperationType.GET, "wallets/$userId")
            onComplete(false, "Unable to access wallet")
        }
    }

    // --- REWARDS ---
    fun claimDailyCheckin(userId: String, onComplete: (Boolean, String, Double) -> Unit) {
        val rewardAmount = 25.0
        val txId = "REW-" + UUID.randomUUID().toString().take(8).uppercase()
        val txMap = hashMapOf<String, Any>(
            "id" to txId,
            "userId" to userId,
            "type" to TransactionType.REWARD.name,
            "amount" to rewardAmount,
            "status" to TransactionStatus.SUCCESS.name,
            "description" to "Daily Sign-In Reward",
            "referenceId" to "DAILY_CHECKIN",
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("wallets").document(userId)
            .update("availableBalance", FieldValue.increment(rewardAmount))
            .addOnSuccessListener {
                db.collection("transactions").document(txId).set(txMap)
                onComplete(true, "Daily reward of ₹$rewardAmount claimed!", rewardAmount)
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.UPDATE, "wallets/$userId")
                onComplete(false, "Failed to claim daily reward", 0.0)
            }
    }

    fun spinLuckyWheel(userId: String, onComplete: (Boolean, String, Double) -> Unit) {
        val prizes = listOf(10.0, 20.0, 50.0, 100.0, 15.0, 30.0)
        val prize = prizes.random()
        val txId = "SPIN-" + UUID.randomUUID().toString().take(8).uppercase()
        val txMap = hashMapOf<String, Any>(
            "id" to txId,
            "userId" to userId,
            "type" to TransactionType.REWARD.name,
            "amount" to prize,
            "status" to TransactionStatus.SUCCESS.name,
            "description" to "Lucky Wheel Prize",
            "referenceId" to "LUCKY_WHEEL",
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("wallets").document(userId)
            .update("availableBalance", FieldValue.increment(prize))
            .addOnSuccessListener {
                db.collection("transactions").document(txId).set(txMap)
                onComplete(true, "Congratulations! You won ₹$prize from Lucky Wheel!", prize)
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.UPDATE, "wallets/$userId")
                onComplete(false, "Spin reward failed", 0.0)
            }
    }

    // --- SUPPORT TICKETS ---
    fun observeUserTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "tickets"
        emitAll(
            db.collection("tickets")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SupportTicket::class.java)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    throw e
                }
        )
    }

    fun createTicket(
        userId: String,
        userEmail: String,
        category: String,
        subject: String,
        message: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val ticketId = "TCK-" + UUID.randomUUID().toString().take(8).uppercase()
        val path = "tickets/$ticketId"
        val ticketMap = hashMapOf<String, Any>(
            "id" to ticketId,
            "userId" to userId,
            "userEmail" to userEmail,
            "category" to category,
            "subject" to subject,
            "status" to "OPEN",
            "lastMessage" to message,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        db.collection("tickets").document(ticketId)
            .set(ticketMap)
            .addOnSuccessListener {
                sendTicketMessage(ticketId, userId, userEmail.substringBefore("@"), false, message)
                onComplete(true, ticketId)
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.CREATE, path)
                onComplete(false, e.localizedMessage ?: "Failed to open ticket")
            }
    }

    fun observeTicketMessages(ticketId: String): Flow<List<TicketMessage>> = flow {
        val path = "tickets/$ticketId/messages"
        emitAll(
            db.collection("tickets").document(ticketId).collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TicketMessage::class.java)
                        .sortedBy { it.timestamp?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    throw e
                }
        )
    }

    fun sendTicketMessage(
        ticketId: String,
        senderId: String,
        senderName: String,
        isAdmin: Boolean,
        message: String
    ) {
        val msgId = UUID.randomUUID().toString()
        val msgMap = hashMapOf<String, Any>(
            "id" to msgId,
            "senderId" to senderId,
            "senderName" to senderName,
            "isAdmin" to isAdmin,
            "message" to message,
            "timestamp" to FieldValue.serverTimestamp()
        )
        db.collection("tickets").document(ticketId).collection("messages").document(msgId).set(msgMap)
        db.collection("tickets").document(ticketId).update(
            "lastMessage", message,
            "updatedAt", FieldValue.serverTimestamp()
        )
    }

    // --- NOTIFICATIONS ---
    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val path = "notifications"
        emitAll(
            db.collection("notifications")
                .snapshots()
                .map { snapshot ->
                    val all = snapshot.toObjects(AppNotification::class.java)
                    val filtered = all.filter { it.userId.isEmpty() || it.userId == userId }
                    if (filtered.isEmpty()) getDefaultNotifications() else filtered.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    emit(getDefaultNotifications())
                }
        )
    }

    fun markNotificationRead(notificationId: String) {
        db.collection("notifications").document(notificationId)
            .update("isRead", true)
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
            }
    }

    private fun getDefaultNotifications(): List<AppNotification> {
        return listOf(
            AppNotification(
                id = "notif-01",
                userId = "",
                title = "Welcome to A.R Growth Pvt. Ltd.",
                body = "Explore secure wealth management, portfolio growth plans, and VIP tier benefits.",
                category = NotificationCategory.ANNOUNCEMENT.name,
                isRead = false
            ),
            AppNotification(
                id = "notif-02",
                userId = "",
                title = "Security & Compliance Notice",
                body = "All investment and withdrawal transactions are subject to statutory KYC and RBI compliance.",
                category = NotificationCategory.SECURITY.name,
                isRead = true
            )
        )
    }

    // --- ADMIN PANEL REPOSITORY METHODS ---
    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users").snapshots().map { it.toObjects(UserProfile::class.java) }
        )
    }

    fun observeAllKyc(): Flow<List<KycRecord>> = flow {
        emitAll(
            db.collection("kyc").snapshots().map { it.toObjects(KycRecord::class.java) }
        )
    }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRecord>> = flow {
        emitAll(
            db.collection("withdrawals").snapshots().map {
                it.toObjects(WithdrawalRecord::class.java).sortedByDescending { w -> w.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAllTransactionsAdmin(): Flow<List<TransactionRecord>> = flow {
        emitAll(
            db.collection("transactions").snapshots().map {
                it.toObjects(TransactionRecord::class.java).sortedByDescending { t -> t.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAllTicketsAdmin(): Flow<List<SupportTicket>> = flow {
        emitAll(
            db.collection("tickets").snapshots().map {
                it.toObjects(SupportTicket::class.java).sortedByDescending { t -> t.updatedAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> = flow {
        emitAll(
            db.collection("audit_logs").snapshots().map {
                it.toObjects(AuditLogEntry::class.java).sortedByDescending { a -> a.timestamp?.seconds ?: 0L }
            }
        )
    }

    fun updateKycStatus(userId: String, status: String, reason: String, adminId: String, onComplete: (Boolean) -> Unit) {
        val map = mapOf(
            "status" to status,
            "rejectionReason" to reason,
            "reviewedAt" to FieldValue.serverTimestamp()
        )
        db.collection("kyc").document(userId).update(map).addOnSuccessListener {
            db.collection("users").document(userId).update("kycStatus", status)
            logAudit(adminId, "REVIEW_KYC", userId, "Status changed to $status. Reason: $reason")
            onComplete(true)
        }.addOnFailureListener { onComplete(false) }
    }

    fun verifyDepositAdmin(txId: String, userId: String, amount: Double, adminId: String, onComplete: (Boolean) -> Unit) {
        db.collection("transactions").document(txId).update("status", TransactionStatus.SUCCESS.name)
            .addOnSuccessListener {
                db.collection("wallets").document(userId).update(
                    "availableBalance", FieldValue.increment(amount),
                    "pendingBalance", FieldValue.increment(-amount),
                    "totalDeposited", FieldValue.increment(amount)
                )
                logAudit(adminId, "VERIFY_DEPOSIT", userId, "Approved deposit $txId for ₹$amount")
                onComplete(true)
            }.addOnFailureListener { onComplete(false) }
    }

    fun updateWithdrawalAdmin(
        withdrawalId: String,
        userId: String,
        amount: Double,
        status: String,
        reason: String,
        adminId: String,
        onComplete: (Boolean) -> Unit
    ) {
        db.collection("withdrawals").document(withdrawalId).update(
            "status", status,
            "rejectionReason" to reason
        ).addOnSuccessListener {
            val walletRef = db.collection("wallets").document(userId)
            if (status == WithdrawalStatus.COMPLETED.name) {
                walletRef.update(
                    "pendingBalance", FieldValue.increment(-amount),
                    "totalWithdrawn", FieldValue.increment(amount)
                )
            } else if (status == WithdrawalStatus.REJECTED.name) {
                // Refund pending balance back to available balance
                walletRef.update(
                    "pendingBalance", FieldValue.increment(-amount),
                    "availableBalance", FieldValue.increment(amount)
                )
            }
            logAudit(adminId, "UPDATE_WITHDRAWAL", userId, "Withdrawal $withdrawalId set to $status. Reason: $reason")
            onComplete(true)
        }.addOnFailureListener { onComplete(false) }
    }

    fun toggleUserSuspension(userId: String, currentStatus: String, adminId: String, onComplete: (Boolean) -> Unit) {
        val newStatus = if (currentStatus == AccountStatus.ACTIVE.name) AccountStatus.SUSPENDED.name else AccountStatus.ACTIVE.name
        db.collection("users").document(userId).update("status", newStatus).addOnSuccessListener {
            logAudit(adminId, "TOGGLE_USER_STATUS", userId, "Changed status to $newStatus")
            onComplete(true)
        }.addOnFailureListener { onComplete(false) }
    }

    fun createGrowthPlanAdmin(plan: GrowthPlan, adminId: String, onComplete: (Boolean) -> Unit) {
        val id = if (plan.id.isEmpty()) "plan-" + UUID.randomUUID().toString().take(6) else plan.id
        val newPlan = plan.copy(id = id)
        db.collection("plans").document(id).set(newPlan).addOnSuccessListener {
            logAudit(adminId, "CREATE_PLAN", id, "Created plan ${plan.title}")
            onComplete(true)
        }.addOnFailureListener { onComplete(false) }
    }

    fun broadcastAnnouncementAdmin(title: String, body: String, category: String, adminId: String, onComplete: (Boolean) -> Unit) {
        val notifId = "notif-" + UUID.randomUUID().toString().take(8)
        val notif = AppNotification(
            id = notifId,
            userId = "",
            title = title,
            body = body,
            category = category,
            isRead = false,
            createdAt = Timestamp.now()
        )
        db.collection("notifications").document(notifId).set(notif).addOnSuccessListener {
            logAudit(adminId, "BROADCAST_ANNOUNCEMENT", notifId, "Broadcasted: $title")
            onComplete(true)
        }.addOnFailureListener { onComplete(false) }
    }

    private fun logAudit(adminId: String, action: String, targetUserId: String, details: String) {
        val logId = UUID.randomUUID().toString()
        val entry = hashMapOf<String, Any>(
            "id" to logId,
            "adminId" to adminId,
            "action" to action,
            "targetUserId" to targetUserId,
            "details" to details,
            "timestamp" to FieldValue.serverTimestamp()
        )
        db.collection("audit_logs").document(logId).set(entry)
    }
}
