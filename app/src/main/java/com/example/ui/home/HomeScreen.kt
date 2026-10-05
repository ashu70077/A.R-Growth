package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.model.UserWallet
import com.example.ui.common.FintechCard
import com.example.ui.common.StatusChip
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldContainer
import java.util.Locale

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    wallet: UserWallet?,
    transactions: List<TransactionRecord>,
    notifications: List<AppNotification>,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToPlans: () -> Unit,
    onNavigateToVip: () -> Unit,
    onNavigateToTeam: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val unreadNotifsCount = notifications.count { !it.isRead }
    val available = wallet?.availableBalance ?: 0.0
    val pending = wallet?.pendingBalance ?: 0.0
    val total = available + pending

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        // --- TOP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigateToProfile() }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_argrowth_logo_1791180217825),
                        contentDescription = "Avatar",
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Hi, ${userProfile.fullName.ifEmpty { "A.R Investor" }}",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ID: ${userProfile.referralCode.ifEmpty { userProfile.userId.take(8) }}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Admin quick button if user has admin role or test mode
                if (userProfile.role == "ADMIN" || userProfile.email == "a7007718522@gmail.com") {
                    IconButton(
                        onClick = onNavigateToAdmin,
                        modifier = Modifier.testTag("admin_shortcut_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = VipGold
                        )
                    }
                }

                // Notification Bell
                IconButton(
                    onClick = onNavigateToNotifications,
                    modifier = Modifier.testTag("notifications_bell_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifsCount > 0) {
                                Badge(containerColor = EmeraldPrimary, contentColor = Color.Black) {
                                    Text(unreadNotifsCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        // --- HERO BANNER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurfaceElevated)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_banner_argrowth_1791180241424),
                contentDescription = "A.R Growth Wealth Platform",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                DarkBackground.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterStart)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldContainer
                ) {
                    Text(
                        text = "A.R GROWTH PVT. LTD.",
                        color = EmeraldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Financial Growth &\nWealth Portfolio",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigateToTeam() }
                ) {
                    Text(
                        text = "Invite Friends & Earn",
                        color = EmeraldPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- MAIN BALANCE CARD ---
        FintechCard(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .testTag("home_balance_card"),
            backgroundColor = DarkSurfaceElevated,
            borderColor = DarkCardBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Assets Balance", color = TextSecondary, fontSize = 12.sp)
                    Text(
                        text = "₹" + String.format(Locale.US, "%,.2f", total),
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VipGoldContainer,
                    border = BorderStroke(1.dp, VipGold.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable { onNavigateToVip() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = null,
                            tint = VipGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "VIP ${userProfile.vipLevel}",
                            color = VipGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = DarkCardBorder)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Available Balance", color = TextSecondary, fontSize = 12.sp)
                    Text(
                        text = "₹" + String.format(Locale.US, "%,.2f", available),
                        color = EmeraldPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Pending Balance", color = TextSecondary, fontSize = 12.sp)
                    Text(
                        text = "₹" + String.format(Locale.US, "%,.2f", pending),
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- 4 MAIN ACTION BUTTONS (Deposit, Withdraw, Plans, VIP) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MainActionButton(
                label = "Deposit",
                icon = Icons.Default.CurrencyRupee,
                iconTint = EmeraldPrimary,
                containerColor = EmeraldContainer,
                onClick = onNavigateToDeposit,
                testTag = "home_deposit_action"
            )
            MainActionButton(
                label = "Withdraw",
                icon = Icons.Default.AccountBalanceWallet,
                iconTint = Color(0xFF60A5FA),
                containerColor = Color(0xFF1E293B),
                onClick = onNavigateToWithdraw,
                testTag = "home_withdraw_action"
            )
            MainActionButton(
                label = "Plans",
                icon = Icons.Default.TrendingUp,
                iconTint = VipGold,
                containerColor = VipGoldContainer,
                onClick = onNavigateToPlans,
                testTag = "home_plans_action"
            )
            MainActionButton(
                label = "VIP Tier",
                icon = Icons.Default.Diamond,
                iconTint = Color(0xFFA78BFA),
                containerColor = Color(0xFF2E1065),
                onClick = onNavigateToVip,
                testTag = "home_vip_action"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- VIP PROGRESS BAR CARD ---
        FintechCard(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clickable { onNavigateToVip() },
            backgroundColor = DarkSurface,
            borderColor = DarkCardBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = null,
                        tint = VipGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VIP Level ${userProfile.vipLevel}",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Upgrade >",
                    color = EmeraldPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            val progress = ((total / 10000.0).coerceIn(0.0, 1.0)).toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = EmeraldPrimary,
                trackColor = DarkSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Deposit ₹${String.format(Locale.US, "%,.2f", (10000.0 - total).coerceAtLeast(0.0))} more to reach VIP ${userProfile.vipLevel + 1}",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- QUICK ACTIVITY CENTER ---
        Text(
            text = "Activity Center",
            color = TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            ActivityRowItem(
                title = "Lucky Wheel & Rewards",
                subtitle = "Spin daily for instant cash prizes",
                icon = Icons.Default.CardGiftcard,
                iconColor = VipGold,
                onClick = onNavigateToRewards,
                testTag = "activity_rewards_item"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActivityRowItem(
                title = "Team & Referrals",
                subtitle = "Share invite link & earn team commission",
                icon = Icons.Default.Groups,
                iconColor = EmeraldLight,
                onClick = onNavigateToTeam,
                testTag = "activity_team_item"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActivityRowItem(
                title = "Wallet & Ledger",
                subtitle = "View balances, deposits, and statements",
                icon = Icons.Default.AccountBalanceWallet,
                iconColor = Color(0xFF38BDF8),
                onClick = onNavigateToWallet,
                testTag = "activity_wallet_item"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActivityRowItem(
                title = "Help & Support Center",
                subtitle = "FAQs, customer service & tickets",
                icon = Icons.Default.Headphones,
                iconColor = Color(0xFFF472B6),
                onClick = onNavigateToSupport,
                testTag = "activity_support_item"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- RECENT TRANSACTIONS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Transactions",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View All",
                color = EmeraldPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onNavigateToWallet() }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (transactions.isEmpty()) {
            FintechCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                backgroundColor = DarkSurfaceElevated
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No transactions yet", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                transactions.take(3).forEach { tx ->
                    FintechCard(
                        modifier = Modifier.padding(bottom = 8.dp),
                        backgroundColor = DarkSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = tx.description.ifEmpty { tx.type },
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = tx.id,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val prefix = if (tx.type == "WITHDRAWAL" || tx.type == "PLAN_INVEST") "-₹" else "+₹"
                                val color = if (tx.type == "WITHDRAWAL" || tx.type == "PLAN_INVEST") Color(0xFFF87171) else EmeraldPrimary
                                Text(
                                    text = "$prefix${String.format(Locale.US, "%,.2f", tx.amount)}",
                                    color = color,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusChip(status = tx.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainActionButton(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ActivityRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
