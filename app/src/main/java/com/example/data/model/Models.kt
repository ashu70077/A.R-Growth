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
    val nickname: String = "",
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
    val productIncome: Double = 0.0,
    val rechargeBalance: Double = 0.0,
    val withdrawBalance: Double = 0.0,
    val updatedAt: Timestamp? = null
)

data class TeamMemberRecord(
    val id: String = "",
    val referrerCode: String = "",
    val memberId: String = "",
    val memberNickname: String = "",
    val memberMobile: String = "",
    val level: Int = 1, // 1 (Direct), 2, 3
    val vipLevel: Int = 0,
    val totalDeposit: Double = 0.0,
    val commissionGenerated: Double = 0.0,
    val joinedAt: Timestamp? = null
)

data class InvestmentProduct(
    val id: String = "",
    val title: String = "",
    val category: String = "Normal", // Normal, VIP
    val vipBadge: String = "VIP0",
    val durationText: String = "30 DAYS",
    val days: Int = 30,
    val hours: Int = 0,
    val price: Double = 300.0,
    val dailyEarnings: Double = 65.0,
    val hoursEarnings: Double = 0.0,
    val totalIncome: Double = 1950.0,
    val imageRes: Int = 0,
    val tagline: String = "Verified A.R Mart Daily Return",
    val badgeText: String = "",
    val isVip: Boolean = false
)

data class UserInvestmentHolding(
    val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val planTitle: String = "",
    val category: String = "Steady", // Steady, Benefits, Event
    val principalAmount: Double = 0.0,
    val dailyEarnings: Double = 0.0,
    val totalExpectedEarnings: Double = 0.0,
    val currentEarnings: Double = 0.0,
    val totalDays: Int = 49,
    val daysCompleted: Int = 12,
    val startDate: Timestamp? = null,
    val maturityDate: Timestamp? = null,
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, CANCELLED
    val nextPayoutInHours: Int = 8
)

data class ForumPost(
    val id: String = "",
    val userId: String = "",
    val userMaskedPhone: String = "99****54",
    val rewardAmount: Double = 13.0,
    val text: String = "Very fast withdraw",
    val withdrawAmount: Double = 140.0,
    val receivedAmount: Double = 133.0,
    val tax: Double = 7.0,
    val bankRef: String = "UPI Ref: 627618278986",
    val timestamp: String = "2026-10-03 19:20:46"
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
