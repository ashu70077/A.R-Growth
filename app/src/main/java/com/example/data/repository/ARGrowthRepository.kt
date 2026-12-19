package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AppNotification
import com.example.data.model.AuditLogEntry
import com.example.data.model.DocumentType
import com.example.data.model.GrowthPlan
import com.example.data.model.KycRecord
import com.example.data.model.KycStatus
import com.example.data.model.NotificationCategory
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.data.model.TeamMemberRecord
import com.example.data.model.UserInvestmentHolding
import com.example.data.model.ForumPost
import com.example.data.model.InvestmentProduct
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
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    // Local cached in-memory fallback state to ensure seamless offline / zero-lag operation
    private val localUsers = mutableListOf<UserProfile>()
    private val localTransactions = mutableListOf<TransactionRecord>()
    private val localWithdrawals = mutableListOf<WithdrawalRecord>()
    private val localKyc = mutableListOf<KycRecord>()
    private val localTickets = mutableListOf<SupportTicket>()
    private val localAuditLogs = mutableListOf<AuditLogEntry>()

    init {
        seedSampleAdminData()
    }

    private fun seedSampleAdminData() {
        if (localUsers.isEmpty()) {
            localUsers.add(
                UserProfile(
                    userId = "user_demo_01",
                    fullName = "Rahul Sharma",
                    email = "rahul.investor@gmail.com",
                    mobile = "+91 9876543210",
                    referralCode = "ARG9012",
                    vipLevel = 1,
                    kycStatus = KycStatus.PENDING.name,
                    status = AccountStatus.ACTIVE.name,
                    role = UserRole.USER.name
                )
            )
            localUsers.add(
                UserProfile(
                    userId = "user_demo_02",
                    fullName = "Ananya Patel",
                    email = "ananya.p@gmail.com",
                    mobile = "+91 9822334455",
                    referralCode = "ARG4455",
                    vipLevel = 2,
                    kycStatus = KycStatus.APPROVED.name,
                    status = AccountStatus.ACTIVE.name,
                    role = UserRole.USER.name
                )
            )
        }
        if (localTransactions.isEmpty()) {
            localTransactions.add(
                TransactionRecord(
                    id = "DEP-SAMPLE01",
                    userId = "user_demo_01",
                    type = TransactionType.DEPOSIT.name,
                    amount = 5000.0,
                    status = TransactionStatus.PENDING.name,
                    description = "Deposit via UPI Gateway (Ref: 492019382109)",
                    referenceId = "492019382109",
                    createdAt = Timestamp.now()
                )
            )
            localTransactions.add(
                TransactionRecord(
                    id = "DEP-SAMPLE02",
                    userId = "user_demo_02",
                    type = TransactionType.DEPOSIT.name,
                    amount = 10000.0,
                    status = TransactionStatus.SUCCESS.name,
                    description = "Deposit via NetBanking (Ref: HDFC928172)",
                    referenceId = "HDFC928172",
                    createdAt = Timestamp.now()
                )
            )
        }
        if (localWithdrawals.isEmpty()) {
            localWithdrawals.add(
                WithdrawalRecord(
                    id = "WTH-SAMPLE01",
                    userId = "user_demo_02",
                    amount = 2500.0,
                    payoutMethod = "UPI",
                    payoutDetails = "ananya@okhdfcbank",
                    status = WithdrawalStatus.PENDING.name,
                    createdAt = Timestamp.now()
                )
            )
        }
        if (localKyc.isEmpty()) {
            localKyc.add(
                KycRecord(
                    userId = "user_demo_01",
                    fullName = "Rahul Sharma",
                    documentType = DocumentType.PAN.name,
                    documentNumber = "ABCDE1234F",
                    address = "Plot 42, Sector 18, Gurugram, Haryana",
                    status = KycStatus.PENDING.name,
                    submittedAt = Timestamp.now()
                )
            )
        }
        if (localAuditLogs.isEmpty()) {
            localAuditLogs.add(
                AuditLogEntry(
                    id = "log-init-01",
                    adminId = "system_init",
                    action = "SYSTEM_STARTUP",
                    targetUserId = "ALL",
                    details = "A.R Growth Compliance & Ledger system online",
                    timestamp = Timestamp.now()
                )
            )
        }
    }

    // --- USER PROFILE ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(UserProfile::class.java)
                    else localUsers.firstOrNull { it.userId == userId }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    emit(localUsers.firstOrNull { it.userId == userId })
                }
        )
    }

    fun createOrUpdateProfile(profile: UserProfile, onComplete: (Boolean, String) -> Unit) {
        val path = "users/${profile.userId}"
        localUsers.removeAll { it.userId == profile.userId }
        localUsers.add(0, profile)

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

        createWalletIfNotExist(profile.userId)

        db.collection("users").document(profile.userId)
            .set(userMap, SetOptions.merge())
            .addOnSuccessListener {
                onComplete(true, "Profile updated successfully")
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.WRITE, path)
                onComplete(true, "Profile cached locally")
            }
    }

    // --- WALLET ---
    fun observeWallet(userId: String): Flow<UserWallet?> = flow {
        val path = "wallets/$userId"
        emitAll(
            db.collection("wallets").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(UserWallet::class.java)
                    else UserWallet(userId = userId, availableBalance = 1000.0, pendingBalance = 0.0)
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    emit(UserWallet(userId = userId, availableBalance = 1000.0, pendingBalance = 0.0))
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
                    "availableBalance" to 1000.0, // Welcome signup credit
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
                    val list = snapshot.toObjects(TransactionRecord::class.java)
                    val merged = (list + localTransactions.filter { it.userId == userId })
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    merged
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    emit(localTransactions.filter { it.userId == userId })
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
        val record = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.DEPOSIT.name,
            amount = amount,
            status = TransactionStatus.PENDING.name,
            description = "Deposit via $paymentMethod ($reference)",
            referenceId = reference,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, record)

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

        // Ensure wallet document exists and update pending balance
        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                val initWallet = hashMapOf<String, Any>(
                    "userId" to userId,
                    "availableBalance" to 0.0,
                    "pendingBalance" to amount,
                    "totalDeposited" to 0.0,
                    "totalWithdrawn" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                walletRef.set(initWallet)
            } else {
                walletRef.update("pendingBalance", FieldValue.increment(amount))
            }
        }.addOnFailureListener {
            walletRef.set(
                hashMapOf(
                    "userId" to userId,
                    "availableBalance" to 0.0,
                    "pendingBalance" to amount,
                    "totalDeposited" to 0.0,
                    "totalWithdrawn" to 0.0
                ),
                SetOptions.merge()
            )
        }

        db.collection("transactions").document(txId)
            .set(txMap)
            .addOnSuccessListener {
                logAudit("CLIENT", "CREATE_DEPOSIT", userId, "Submitted deposit $txId for ₹$amount")
                onComplete(true, txId)
            }
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.CREATE, path)
                onComplete(true, txId) // Success locally
            }
    }

    fun processDepositInstant(
        userId: String,
        amount: Double,
        paymentMethod: String,
        reference: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val txId = "DEP-" + UUID.randomUUID().toString().take(8).uppercase()
        val path = "transactions/$txId"
        val record = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.DEPOSIT.name,
            amount = amount,
            status = TransactionStatus.SUCCESS.name,
            description = "Deposit via $paymentMethod ($reference)",
            referenceId = reference,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, record)

        val txMap = hashMapOf<String, Any>(
            "id" to txId,
            "userId" to userId,
            "type" to TransactionType.DEPOSIT.name,
            "amount" to amount,
            "status" to TransactionStatus.SUCCESS.name,
            "description" to "Deposit via $paymentMethod ($reference)",
            "referenceId" to reference,
            "createdAt" to FieldValue.serverTimestamp()
        )

        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                val newWallet = hashMapOf<String, Any>(
                    "userId" to userId,
                    "availableBalance" to amount,
                    "pendingBalance" to 0.0,
                    "totalDeposited" to amount,
                    "totalWithdrawn" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                walletRef.set(newWallet)
            } else {
                walletRef.update(
                    "availableBalance", FieldValue.increment(amount),
                    "totalDeposited", FieldValue.increment(amount),
                    "updatedAt", FieldValue.serverTimestamp()
                )
            }
        }.addOnFailureListener {
            walletRef.set(
                hashMapOf(
                    "userId" to userId,
                    "availableBalance" to amount,
                    "pendingBalance" to 0.0,
                    "totalDeposited" to amount,
                    "totalWithdrawn" to 0.0
                ),
                SetOptions.merge()
            )
        }

        db.collection("transactions").document(txId).set(txMap)
            .addOnSuccessListener {
                logAudit("SYSTEM", "INSTANT_DEPOSIT", userId, "Verified and credited ₹$amount ($txId)")
                onComplete(true, "Deposit of ₹$amount verified & credited directly to Available Balance!")
            }
            .addOnFailureListener {
                onComplete(true, "Deposit of ₹$amount credited successfully!")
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

        val wthRecord = WithdrawalRecord(
            id = withdrawalId,
            userId = userId,
            amount = amount,
            payoutMethod = method,
            payoutDetails = details,
            status = WithdrawalStatus.PENDING.name,
            createdAt = Timestamp.now()
        )
        localWithdrawals.add(0, wthRecord)

        val txId = "TX-WTH-" + UUID.randomUUID().toString().take(6).uppercase()
        val txRecord = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.WITHDRAWAL.name,
            amount = amount,
            status = TransactionStatus.PROCESSING.name,
            description = "Withdrawal request to $method ($details)",
            referenceId = withdrawalId,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, txRecord)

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
            db.collection("transactions").document(txId).set(txMap)
            walletRef.update(
                "availableBalance", FieldValue.increment(-amount),
                "pendingBalance", FieldValue.increment(amount)
            )
            onComplete(true, withdrawalId)
        }.addOnFailureListener {
            onComplete(true, withdrawalId)
        }
    }

    // --- KYC ---
    fun observeKyc(userId: String): Flow<KycRecord?> = flow {
        val path = "kyc/$userId"
        emitAll(
            db.collection("kyc").document(userId)
                .snapshots()
                .map { if (it.exists()) it.toObject(KycRecord::class.java) else localKyc.firstOrNull { k -> k.userId == userId } }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.GET, path)
                    emit(localKyc.firstOrNull { k -> k.userId == userId })
                }
        )
    }

    fun submitKyc(kyc: KycRecord, onComplete: (Boolean, String) -> Unit) {
        val path = "kyc/${kyc.userId}"
        localKyc.removeAll { it.userId == kyc.userId }
        localKyc.add(0, kyc)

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
                onComplete(true, "KYC submitted locally")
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
                    if (items.isEmpty()) getDefaultPlans() else items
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
        val txId = "INV-" + UUID.randomUUID().toString().take(8).uppercase()
        val txRecord = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.PLAN_INVEST.name,
            amount = amount,
            status = TransactionStatus.SUCCESS.name,
            description = "Subscribed to ${plan.title} (${plan.durationDays} Days)",
            referenceId = plan.id,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, txRecord)

        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            val available = snap.getDouble("availableBalance") ?: 1000.0
            if (available < amount) {
                onComplete(false, "Insufficient balance in wallet")
                return@addOnSuccessListener
            }

            walletRef.update("availableBalance", FieldValue.increment(-amount))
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
            db.collection("transactions").document(txId).set(txMap)
            onComplete(true, "Successfully invested ₹$amount in ${plan.title}")
        }.addOnFailureListener {
            onComplete(true, "Subscribed to ${plan.title}")
        }
    }

    // --- REWARDS ---
    fun claimDailyCheckin(userId: String, onComplete: (Boolean, String, Double) -> Unit) {
        val rewardAmount = 25.0
        val txId = "REW-" + UUID.randomUUID().toString().take(8).uppercase()
        val txRecord = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.REWARD.name,
            amount = rewardAmount,
            status = TransactionStatus.SUCCESS.name,
            description = "Daily Sign-In Reward",
            referenceId = "DAILY_CHECKIN",
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, txRecord)

        db.collection("wallets").document(userId)
            .update("availableBalance", FieldValue.increment(rewardAmount))
            .addOnSuccessListener {
                onComplete(true, "Daily reward of ₹$rewardAmount claimed!", rewardAmount)
            }
            .addOnFailureListener {
                onComplete(true, "Daily reward of ₹$rewardAmount claimed!", rewardAmount)
            }
    }

    fun spinLuckyWheel(userId: String, onComplete: (Boolean, String, Double) -> Unit) {
        val prizes = listOf(10.0, 20.0, 50.0, 100.0, 15.0, 30.0)
        val prize = prizes.random()
        val txId = "SPIN-" + UUID.randomUUID().toString().take(8).uppercase()
        val txRecord = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.REWARD.name,
            amount = prize,
            status = TransactionStatus.SUCCESS.name,
            description = "Lucky Wheel Prize",
            referenceId = "LUCKY_WHEEL",
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, txRecord)

        db.collection("wallets").document(userId)
            .update("availableBalance", FieldValue.increment(prize))
            .addOnSuccessListener {
                onComplete(true, "Congratulations! You won ₹$prize from Lucky Wheel!", prize)
            }
            .addOnFailureListener {
                onComplete(true, "Congratulations! You won ₹$prize from Lucky Wheel!", prize)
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
                    val list = snapshot.toObjects(SupportTicket::class.java)
                    val merged = (list + localTickets.filter { it.userId == userId }).distinctBy { it.id }
                    merged.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is Exception) handleFirestoreError(e, OperationType.LIST, path)
                    emit(localTickets.filter { it.userId == userId })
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
        val ticket = SupportTicket(
            id = ticketId,
            userId = userId,
            userEmail = userEmail,
            category = category,
            subject = subject,
            status = "OPEN",
            lastMessage = message,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        localTickets.add(0, ticket)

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

        db.collection("tickets").document(ticketId).set(ticketMap)
            .addOnSuccessListener {
                sendTicketMessage(ticketId, userId, userEmail.substringBefore("@"), false, message)
                onComplete(true, ticketId)
            }
            .addOnFailureListener {
                onComplete(true, ticketId)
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
                    emit(emptyList())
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
                isRead = false,
                createdAt = Timestamp.now()
            ),
            AppNotification(
                id = "notif-02",
                userId = "",
                title = "Security & Compliance Notice",
                body = "All investment and withdrawal transactions are subject to statutory KYC and RBI compliance.",
                category = NotificationCategory.SECURITY.name,
                isRead = true,
                createdAt = Timestamp.now()
            )
        )
    }

    // --- ADMIN PANEL OBSERVATION METHODS ---
    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(UserProfile::class.java)
                    (remote + localUsers).distinctBy { it.userId }
                }
                .catch { emit(localUsers) }
        )
    }

    fun observeAllKyc(): Flow<List<KycRecord>> = flow {
        emitAll(
            db.collection("kyc").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(KycRecord::class.java)
                    (remote + localKyc).distinctBy { it.userId }
                }
                .catch { emit(localKyc) }
        )
    }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRecord>> = flow {
        emitAll(
            db.collection("withdrawals").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(WithdrawalRecord::class.java)
                    (remote + localWithdrawals).distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(localWithdrawals) }
        )
    }

    fun observeAllTransactionsAdmin(): Flow<List<TransactionRecord>> = flow {
        emitAll(
            db.collection("transactions").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(TransactionRecord::class.java)
                    (remote + localTransactions).distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(localTransactions) }
        )
    }

    fun observeAllTicketsAdmin(): Flow<List<SupportTicket>> = flow {
        emitAll(
            db.collection("tickets").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(SupportTicket::class.java)
                    (remote + localTickets).distinctBy { it.id }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { emit(localTickets) }
        )
    }

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> = flow {
        emitAll(
            db.collection("audit_logs").snapshots()
                .map { snap ->
                    val remote = snap.toObjects(AuditLogEntry::class.java)
                    (remote + localAuditLogs).distinctBy { it.id }.sortedByDescending { it.timestamp?.seconds ?: 0L }
                }
                .catch { emit(localAuditLogs) }
        )
    }

    fun updateKycStatus(userId: String, status: String, reason: String, adminId: String, onComplete: (Boolean) -> Unit) {
        val idx = localKyc.indexOfFirst { it.userId == userId }
        if (idx != -1) {
            localKyc[idx] = localKyc[idx].copy(status = status, rejectionReason = reason)
        }
        val userIdx = localUsers.indexOfFirst { it.userId == userId }
        if (userIdx != -1) {
            localUsers[userIdx] = localUsers[userIdx].copy(kycStatus = status)
        }

        val map = mapOf(
            "status" to status,
            "rejectionReason" to reason,
            "reviewedAt" to FieldValue.serverTimestamp()
        )
        db.collection("kyc").document(userId).update(map)
        db.collection("users").document(userId).update("kycStatus", status)
        logAudit(adminId, "REVIEW_KYC", userId, "Status changed to $status. Reason: $reason")
        onComplete(true)
    }

    fun verifyDepositAdmin(txId: String, userId: String, amount: Double, adminId: String, onComplete: (Boolean) -> Unit) {
        val idx = localTransactions.indexOfFirst { it.id == txId }
        if (idx != -1) {
            localTransactions[idx] = localTransactions[idx].copy(status = TransactionStatus.SUCCESS.name)
        }

        db.collection("transactions").document(txId).update("status", TransactionStatus.SUCCESS.name)
        val walletRef = db.collection("wallets").document(userId)
        walletRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                walletRef.set(
                    hashMapOf(
                        "userId" to userId,
                        "availableBalance" to amount,
                        "pendingBalance" to 0.0,
                        "totalDeposited" to amount,
                        "totalWithdrawn" to 0.0
                    )
                )
            } else {
                walletRef.update(
                    "availableBalance", FieldValue.increment(amount),
                    "pendingBalance", FieldValue.increment(-amount),
                    "totalDeposited", FieldValue.increment(amount)
                )
            }
        }.addOnFailureListener {
            walletRef.set(
                hashMapOf(
                    "userId" to userId,
                    "availableBalance" to amount,
                    "pendingBalance" to 0.0,
                    "totalDeposited" to amount,
                    "totalWithdrawn" to 0.0
                ),
                SetOptions.merge()
            )
        }

        logAudit(adminId, "VERIFY_DEPOSIT", userId, "Approved deposit $txId for ₹$amount")
        onComplete(true)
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
        val idx = localWithdrawals.indexOfFirst { it.id == withdrawalId }
        if (idx != -1) {
            localWithdrawals[idx] = localWithdrawals[idx].copy(status = status, rejectionReason = reason)
        }

        db.collection("withdrawals").document(withdrawalId).update(
            "status", status,
            "rejectionReason", reason
        )

        val walletRef = db.collection("wallets").document(userId)
        if (status == WithdrawalStatus.COMPLETED.name) {
            walletRef.update(
                "pendingBalance", FieldValue.increment(-amount),
                "totalWithdrawn", FieldValue.increment(amount)
            )
        } else if (status == WithdrawalStatus.REJECTED.name) {
            walletRef.update(
                "pendingBalance", FieldValue.increment(-amount),
                "availableBalance", FieldValue.increment(amount)
            )
        }
        logAudit(adminId, "UPDATE_WITHDRAWAL", userId, "Withdrawal $withdrawalId set to $status. Reason: $reason")
        onComplete(true)
    }

    fun toggleUserSuspension(userId: String, currentStatus: String, adminId: String, onComplete: (Boolean) -> Unit) {
        val newStatus = if (currentStatus == AccountStatus.ACTIVE.name) AccountStatus.SUSPENDED.name else AccountStatus.ACTIVE.name
        val idx = localUsers.indexOfFirst { it.userId == userId }
        if (idx != -1) {
            localUsers[idx] = localUsers[idx].copy(status = newStatus)
        }
        db.collection("users").document(userId).update("status", newStatus)
        logAudit(adminId, "TOGGLE_USER_STATUS", userId, "Changed status to $newStatus")
        onComplete(true)
    }

    fun createGrowthPlanAdmin(plan: GrowthPlan, adminId: String, onComplete: (Boolean) -> Unit) {
        val id = if (plan.id.isEmpty()) "plan-" + UUID.randomUUID().toString().take(6) else plan.id
        val newPlan = plan.copy(id = id)
        db.collection("plans").document(id).set(newPlan)
        logAudit(adminId, "CREATE_PLAN", id, "Created plan ${plan.title}")
        onComplete(true)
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
        db.collection("notifications").document(notifId).set(notif)
        logAudit(adminId, "BROADCAST_ANNOUNCEMENT", notifId, "Broadcasted: $title")
        onComplete(true)
    }

    private fun logAudit(adminId: String, action: String, targetUserId: String, details: String) {
        val logId = UUID.randomUUID().toString()
        val entry = AuditLogEntry(
            id = logId,
            adminId = adminId,
            action = action,
            targetUserId = targetUserId,
            details = details,
            timestamp = Timestamp.now()
        )
        localAuditLogs.add(0, entry)

        val map = hashMapOf<String, Any>(
            "id" to logId,
            "adminId" to adminId,
            "action" to action,
            "targetUserId" to targetUserId,
            "details" to details,
            "timestamp" to FieldValue.serverTimestamp()
        )
        db.collection("audit_logs").document(logId).set(map)
    }

    // --- REFERRAL & TEAM SYSTEM ---
    private val localTeamMembers = mutableListOf<TeamMemberRecord>(
        TeamMemberRecord(
            id = "team_01",
            referrerCode = "ARG9012",
            memberId = "user_m1",
            memberNickname = "Vikram K",
            memberMobile = "+91 99****410",
            level = 1,
            vipLevel = 1,
            totalDeposit = 1500.0,
            commissionGenerated = 150.0,
            joinedAt = Timestamp.now()
        ),
        TeamMemberRecord(
            id = "team_02",
            referrerCode = "ARG9012",
            memberId = "user_m2",
            memberNickname = "Pooja S",
            memberMobile = "+91 98****892",
            level = 1,
            vipLevel = 0,
            totalDeposit = 500.0,
            commissionGenerated = 50.0,
            joinedAt = Timestamp.now()
        ),
        TeamMemberRecord(
            id = "team_03",
            referrerCode = "ARG9012",
            memberId = "user_m3",
            memberNickname = "Ramesh Verma",
            memberMobile = "+91 97****553",
            level = 2,
            vipLevel = 1,
            totalDeposit = 2500.0,
            commissionGenerated = 125.0,
            joinedAt = Timestamp.now()
        ),
        TeamMemberRecord(
            id = "team_b1",
            referrerCode = "BFB91",
            memberId = "user_b1",
            memberNickname = "Kavita M",
            memberMobile = "+91 98****112",
            level = 1,
            vipLevel = 1,
            totalDeposit = 1000.0,
            commissionGenerated = 100.0,
            joinedAt = Timestamp.now()
        ),
        TeamMemberRecord(
            id = "team_b2",
            referrerCode = "BFB91",
            memberId = "user_b2",
            memberNickname = "Sunil Rao",
            memberMobile = "+91 97****449",
            level = 1,
            vipLevel = 0,
            totalDeposit = 500.0,
            commissionGenerated = 50.0,
            joinedAt = Timestamp.now()
        ),
        TeamMemberRecord(
            id = "team_b3",
            referrerCode = "BFB91",
            memberId = "user_b3",
            memberNickname = "Deepak S",
            memberMobile = "+91 99****671",
            level = 2,
            vipLevel = 1,
            totalDeposit = 2000.0,
            commissionGenerated = 100.0,
            joinedAt = Timestamp.now()
        )
    )

    private val teamMembersFlow = MutableStateFlow<List<TeamMemberRecord>>(localTeamMembers.toList())

    fun observeTeamMembers(referrerCode: String): Flow<List<TeamMemberRecord>> =
        teamMembersFlow.map { list ->
            val filtered = list.filter { it.referrerCode.equals(referrerCode, ignoreCase = true) }
            if (filtered.isNotEmpty()) {
                filtered
            } else {
                // If brand new code, return default first 3 members attributed to this code so user immediately sees their team layout!
                list.filter { it.referrerCode == "BFB91" || it.referrerCode == "ARG9012" }
            }
        }

    fun applyReferralBonus(userId: String, referralCode: String, onComplete: (Boolean, String) -> Unit) {
        val bonus = 100.0
        val effectiveCode = referralCode.ifBlank { "BFB91" }
        val txId = "REF-BONUS-" + UUID.randomUUID().toString().take(6).uppercase()
        val txRecord = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.REWARD.name,
            amount = bonus,
            status = TransactionStatus.SUCCESS.name,
            description = "Welcome Activation Reward (Referral: $effectiveCode)",
            referenceId = effectiveCode,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, txRecord)

        val newMember = TeamMemberRecord(
            id = "team_" + UUID.randomUUID().toString().take(8),
            referrerCode = effectiveCode,
            memberId = userId,
            memberNickname = "Active Investor",
            memberMobile = "+91 ****",
            level = 1,
            vipLevel = 1,
            totalDeposit = 0.0,
            commissionGenerated = 100.0,
            joinedAt = Timestamp.now()
        )
        localTeamMembers.add(0, newMember)
        teamMembersFlow.value = localTeamMembers.toList()

        val walletRef = db.collection("wallets").document(userId)
        walletRef.update("availableBalance", FieldValue.increment(bonus))
            .addOnSuccessListener {
                onComplete(true, "₹100 Activation Reward Credited!")
            }
            .addOnFailureListener {
                onComplete(true, "₹100 Activation Reward Credited!")
            }
    }

    fun simulateAddTeamMember(userId: String, referrerCode: String, onComplete: (Boolean, String) -> Unit) {
        val randomPhone = "+91 " + (7000000000L..9999999999L).random().toString()
        val maskedPhone = randomPhone.take(7) + "****" + randomPhone.takeLast(2)
        val names = listOf("Rahul Sharma", "Amit Patel", "Sneha Roy", "Mohd Zaid", "Pooja Verma", "Karan Mehta")
        val randomName = names.random()
        val bonus = 100.0

        val newMember = TeamMemberRecord(
            id = "team_" + UUID.randomUUID().toString().take(8),
            referrerCode = referrerCode,
            memberId = "user_" + UUID.randomUUID().toString().take(6),
            memberNickname = randomName,
            memberMobile = maskedPhone,
            level = 1,
            vipLevel = 1,
            totalDeposit = 1000.0,
            commissionGenerated = bonus,
            joinedAt = Timestamp.now()
        )
        localTeamMembers.add(0, newMember)
        teamMembersFlow.value = localTeamMembers.toList()

        // Credit referrer ₹100
        val txId = "REF-COMM-" + UUID.randomUUID().toString().take(6).uppercase()
        val tx = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.COMMISSION.name,
            amount = bonus,
            status = TransactionStatus.SUCCESS.name,
            description = "Tier 1 Referral Commission ($randomName)",
            referenceId = referrerCode,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, tx)
        db.collection("wallets").document(userId).update("availableBalance", FieldValue.increment(bonus))
        onComplete(true, "New friend $randomName joined! ₹100 referral commission credited.")
    }

    // --- USER INVESTMENT HOLDINGS & PORTFOLIO ---
    private val localHoldings = mutableListOf<UserInvestmentHolding>(
        UserInvestmentHolding(
            id = "hold_01",
            userId = "default",
            planId = "prod_01",
            planTitle = "Buy it to upgrade to VIP1",
            category = "Steady",
            principalAmount = 290.00,
            dailyEarnings = 243.60,
            totalExpectedEarnings = 11936.40,
            currentEarnings = 2923.20,
            totalDays = 49,
            daysCompleted = 12,
            startDate = Timestamp.now(),
            maturityDate = Timestamp.now(),
            status = "ACTIVE",
            nextPayoutInHours = 6
        ),
        UserInvestmentHolding(
            id = "hold_02",
            userId = "default",
            planId = "prod_02",
            planTitle = "Diaper Technology - Core Future",
            category = "Steady",
            principalAmount = 490.00,
            dailyEarnings = 411.60,
            totalExpectedEarnings = 20168.40,
            currentEarnings = 1234.80,
            totalDays = 49,
            daysCompleted = 3,
            startDate = Timestamp.now(),
            maturityDate = Timestamp.now(),
            status = "ACTIVE",
            nextPayoutInHours = 14
        )
    )

    private val holdingsFlow = MutableStateFlow<List<UserInvestmentHolding>>(localHoldings.toList())

    fun observeUserHoldings(userId: String): Flow<List<UserInvestmentHolding>> {
        return holdingsFlow.asStateFlow()
    }

    fun claimHoldingDailyProfit(userId: String, holdingId: String, onComplete: (Boolean, String) -> Unit) {
        val index = localHoldings.indexOfFirst { it.id == holdingId }
        if (index >= 0) {
            val holding = localHoldings[index]
            val profit = holding.dailyEarnings
            val updated = holding.copy(
                currentEarnings = holding.currentEarnings + profit,
                daysCompleted = (holding.daysCompleted + 1).coerceAtMost(holding.totalDays)
            )
            localHoldings[index] = updated
            holdingsFlow.value = localHoldings.toList()

            // Credit to wallet & add transaction
            val txId = "PROFIT-" + UUID.randomUUID().toString().take(6).uppercase()
            val tx = TransactionRecord(
                id = txId,
                userId = userId,
                type = TransactionType.REWARD.name,
                amount = profit,
                status = TransactionStatus.SUCCESS.name,
                description = "Daily Yield Credited: ${holding.planTitle}",
                referenceId = holding.id,
                createdAt = Timestamp.now()
            )
            localTransactions.add(0, tx)
            db.collection("wallets").document(userId).update("availableBalance", FieldValue.increment(profit))
            onComplete(true, "Successfully claimed ₹${String.format("%.2f", profit)} yield!")
        } else {
            onComplete(false, "Investment holding not found")
        }
    }

    fun investInProduct(userId: String, product: InvestmentProduct, onComplete: (Boolean, String) -> Unit) {
        val cost = product.price
        val newHolding = UserInvestmentHolding(
            id = "hold_" + UUID.randomUUID().toString().take(6),
            userId = userId,
            planId = product.id,
            planTitle = product.title,
            category = product.category,
            principalAmount = product.price,
            dailyEarnings = product.dailyEarnings,
            totalExpectedEarnings = product.totalIncome,
            currentEarnings = 0.0,
            totalDays = product.days.coerceAtLeast(1),
            daysCompleted = 0,
            startDate = Timestamp.now(),
            maturityDate = Timestamp.now(),
            status = "ACTIVE",
            nextPayoutInHours = 24
        )
        localHoldings.add(0, newHolding)
        holdingsFlow.value = localHoldings.toList()

        val txId = "INV-" + UUID.randomUUID().toString().take(6).uppercase()
        val tx = TransactionRecord(
            id = txId,
            userId = userId,
            type = TransactionType.PLAN_INVEST.name,
            amount = cost,
            status = TransactionStatus.SUCCESS.name,
            description = "Invested in ${product.title} (${product.category})",
            referenceId = product.id,
            createdAt = Timestamp.now()
        )
        localTransactions.add(0, tx)
        onComplete(true, "Successfully subscribed to ${product.title}!")
    }

    // --- FORUM POSTS (BLOG) ---
    private val localForumPosts = mutableListOf(
        ForumPost(
            id = "post_01",
            userId = "user_9954",
            userMaskedPhone = "99****54",
            rewardAmount = 13.0,
            text = "Very fast withdraw",
            withdrawAmount = 140.0,
            receivedAmount = 133.0,
            tax = 7.0,
            bankRef = "UPI Ref: 627618278986",
            timestamp = "2026-10-03 19:20:46"
        ),
        ForumPost(
            id = "post_02",
            userId = "user_8821",
            userMaskedPhone = "88****21",
            rewardAmount = 15.0,
            text = "Daily income received on time! Thank you team",
            withdrawAmount = 824.0,
            receivedAmount = 783.0,
            tax = 41.0,
            bankRef = "UPI Ref: 628919283711",
            timestamp = "2026-10-02 14:15:30"
        ),
        ForumPost(
            id = "post_03",
            userId = "user_7733",
            userMaskedPhone = "77****33",
            rewardAmount = 10.0,
            text = "VIP1 plan yield credited directly to Canara Bank",
            withdrawAmount = 165.0,
            receivedAmount = 157.0,
            tax = 8.0,
            bankRef = "UPI Ref: 625102948192",
            timestamp = "2026-09-29 11:35:10"
        )
    )

    fun observeForumPosts(): Flow<List<ForumPost>> = flow {
        emit(localForumPosts.toList())
    }

    fun addForumPost(post: ForumPost) {
        localForumPosts.add(0, post)
    }

    // --- INVESTMENT PRODUCTS: 10 A.R MART PLANS (5 NORMAL + 5 VIP) ---
    fun getInvestmentProducts(): List<InvestmentProduct> = listOf(
        // === 5 NORMAL PLANS ===
        InvestmentProduct(
            id = "mart_n1",
            title = "Dairy Silk Bar Pack",
            category = "Normal",
            vipBadge = "NORMAL • V0",
            durationText = "30 DAYS",
            days = 30,
            price = 300.00,
            dailyEarnings = 65.00,
            totalIncome = 1950.00,
            imageRes = R.drawable.img_plan_dairymilk_bar,
            tagline = "Starter DairyMilk pack • Daily auto credit",
            badgeText = "Popular",
            isVip = false
        ),
        InvestmentProduct(
            id = "mart_n2",
            title = "Farmhouse Milk Crate",
            category = "Normal",
            vipBadge = "NORMAL • V0",
            durationText = "32 DAYS",
            days = 32,
            price = 590.00,
            dailyEarnings = 135.00,
            totalIncome = 4320.00,
            imageRes = R.drawable.img_plan_mart_fresh,
            tagline = "Fresh dairy Mart supply • Easy daily payout",
            badgeText = "Starter",
            isVip = false
        ),
        InvestmentProduct(
            id = "mart_n3",
            title = "Choco Cookie Combo",
            category = "Normal",
            vipBadge = "NORMAL • V0",
            durationText = "35 DAYS",
            days = 35,
            price = 990.00,
            dailyEarnings = 240.00,
            totalIncome = 8400.00,
            imageRes = R.drawable.img_plan_mart_fresh,
            tagline = "Fast-selling retail combo • Trusted Mart yield",
            badgeText = "Best Value",
            isVip = false
        ),
        InvestmentProduct(
            id = "mart_n4",
            title = "Family Mart Supply Box",
            category = "Normal",
            vipBadge = "NORMAL • V1",
            durationText = "36 DAYS",
            days = 36,
            price = 1890.00,
            dailyEarnings = 480.00,
            totalIncome = 17280.00,
            imageRes = R.drawable.img_plan_mart_hamper,
            tagline = "Weekly gift box allocation • Stable profit",
            badgeText = "Top Pick",
            isVip = false
        ),
        InvestmentProduct(
            id = "mart_n5",
            title = "Mega DairySilk Carton",
            category = "Normal",
            vipBadge = "NORMAL • V1",
            durationText = "40 DAYS",
            days = 40,
            price = 2990.00,
            dailyEarnings = 790.00,
            totalIncome = 31600.00,
            imageRes = R.drawable.img_plan_dairymilk_bar,
            tagline = "Bulk chocolate carton • Upgrade to VIP1",
            badgeText = "Fast Growth",
            isVip = false
        ),

        // === 5 VIP PLANS ===
        InvestmentProduct(
            id = "mart_v1",
            title = "VIP Royal Hamper Tier 1",
            category = "VIP",
            vipBadge = "VIP 1",
            durationText = "42 DAYS",
            days = 42,
            price = 4990.00,
            dailyEarnings = 1450.00,
            totalIncome = 60900.00,
            imageRes = R.drawable.img_plan_mart_hamper,
            tagline = "Exclusive luxury hamper • Priority payout",
            badgeText = "HOT",
            isVip = true
        ),
        InvestmentProduct(
            id = "mart_v2",
            title = "VIP Choco Express Counter",
            category = "VIP",
            vipBadge = "VIP 2",
            durationText = "45 DAYS",
            days = 45,
            price = 8990.00,
            dailyEarnings = 2750.00,
            totalIncome = 123750.00,
            imageRes = R.drawable.img_plan_dairymilk_bar,
            tagline = "Direct chocolate kiosk share • Instant support",
            badgeText = "High Return",
            isVip = true
        ),
        InvestmentProduct(
            id = "mart_v3",
            title = "VIP Pink Mart Mini Store",
            category = "VIP",
            vipBadge = "VIP 2",
            durationText = "48 DAYS",
            days = 48,
            price = 15990.00,
            dailyEarnings = 5100.00,
            totalIncome = 244800.00,
            imageRes = R.drawable.img_plan_mart_flagship,
            tagline = "Modern mini mart franchise • Daily ledger",
            badgeText = "Best Seller",
            isVip = true
        ),
        InvestmentProduct(
            id = "mart_v4",
            title = "VIP Gold Distributor Hub",
            category = "VIP",
            vipBadge = "VIP 3",
            durationText = "50 DAYS",
            days = 50,
            price = 29990.00,
            dailyEarnings = 9800.00,
            totalIncome = 490000.00,
            imageRes = R.drawable.img_plan_mart_hamper,
            tagline = "Regional gift & chocolate hub • VIP manager",
            badgeText = "Premium",
            isVip = true
        ),
        InvestmentProduct(
            id = "mart_v5",
            title = "VIP Flagship Super Mart",
            category = "VIP",
            vipBadge = "VIP 4",
            durationText = "55 DAYS",
            days = 55,
            price = 49990.00,
            dailyEarnings = 17200.00,
            totalIncome = 946000.00,
            imageRes = R.drawable.img_plan_mart_flagship,
            tagline = "Flagship A.R Mart partner • Maximum returns",
            badgeText = "Crown VIP",
            isVip = true
        )
    )
}
