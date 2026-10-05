package com.example.data.model

import com.google.firebase.Timestamp

enum class KycStatus {
    NOT_SUBMITTED,
    PENDING,
    APPROVED,
    REJECTED
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED
}

enum class UserRole {
    USER,
    ADMIN
}

data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val referralCode: String = "",
    val referredBy: String = "",
    val vipLevel: Int = 0,
    val kycStatus: String = KycStatus.NOT_SUBMITTED.name,
    val status: String = AccountStatus.ACTIVE.name,
    val role: String = UserRole.USER.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class UserWallet(
    val userId: String = "",
    val availableBalance: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val totalDeposited: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val updatedAt: Timestamp? = null
)

enum class TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    PLAN_INVEST,
    REWARD,
    COMMISSION
}

enum class TransactionStatus {
    PENDING,
    SUCCESS,
    FAILED,
    PROCESSING,
    REJECTED
}

data class TransactionRecord(
    val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.DEPOSIT.name,
    val amount: Double = 0.0,
    val status: String = TransactionStatus.PENDING.name,
    val description: String = "",
    val referenceId: String = "",
    val createdAt: Timestamp? = null
)

enum class DocumentType {
    AADHAAR,
    PAN,
    PASSPORT
}

data class KycRecord(
    val userId: String = "",
    val fullName: String = "",
    val documentType: String = DocumentType.PAN.name,
    val documentNumber: String = "",
    val address: String = "",
    val status: String = KycStatus.PENDING.name,
    val rejectionReason: String = "",
    val submittedAt: Timestamp? = null,
    val reviewedAt: Timestamp? = null
)

data class GrowthPlan(
    val id: String = "",
    val title: String = "",
    val category: String = "Steady", // Steady, Benefits, Event
    val minAmount: Double = 500.0,
    val durationDays: Int = 30,
    val expectedReturnRate: Double = 12.5, // Percentage return
    val riskLevel: String = "Moderate",
    val active: Boolean = true,
    val terms: String = "Principal and statutory yield calculated on maturity. Regulated fund allocations."
)

enum class WithdrawalStatus {
    PENDING,
    REVIEW,
    PROCESSING,
    COMPLETED,
    REJECTED
}

data class WithdrawalRecord(
    val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val payoutMethod: String = "UPI", // BANK_TRANSFER or UPI
    val payoutDetails: String = "",
    val status: String = WithdrawalStatus.PENDING.name,
    val rejectionReason: String = "",
    val createdAt: Timestamp? = null
)

data class SupportTicket(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val category: String = "Wallet",
    val subject: String = "",
    val status: String = "OPEN", // OPEN, IN_PROGRESS, RESOLVED, CLOSED
    val lastMessage: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class TicketMessage(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val isAdmin: Boolean = false,
    val message: String = "",
    val timestamp: Timestamp? = null
)

enum class NotificationCategory {
    ACCOUNT,
    PAYMENT,
    WITHDRAWAL,
    SECURITY,
    ANNOUNCEMENT
}

data class AppNotification(
    val id: String = "",
    val userId: String = "", // empty for broadcast announcements
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.ANNOUNCEMENT.name,
    val isRead: Boolean = false,
    val createdAt: Timestamp? = null
)

data class AuditLogEntry(
    val id: String = "",
    val adminId: String = "",
    val action: String = "",
    val targetUserId: String = "",
    val details: String = "",
    val timestamp: Timestamp? = null
)
