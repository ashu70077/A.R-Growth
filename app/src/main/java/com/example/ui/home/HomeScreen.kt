package com.example.ui.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
    onNavigateToAdmin: () -> Unit,
    onNavigateToHoldings: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val unreadNotifsCount = notifications.count { !it.isRead }
    val referralCode = userProfile.referralCode.ifEmpty { "ARG" + userProfile.userId.take(6).uppercase() }
    val inviteUrl = "https://argrowth.in/register?ref=$referralCode"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            // --- TOP HEADER (Matching Screenshot 2 & 3) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigateToProfile() }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_armart_logo),
                        contentDescription = "A.R Mart Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Hi, ${userProfile.nickname.ifEmpty { userProfile.fullName.ifEmpty { "Ashu" } }}",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Welcome to A.R Mart",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Owner-Only Secret Admin Shield (Strictly hidden from others)
                    val isOwner = userProfile.role == "ADMIN" ||
                            userProfile.email.equals("a7007718522@gmail.com", ignoreCase = true) ||
                            userProfile.mobile.contains("7007718522")
                    if (isOwner) {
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

                    // Support Pill Button (Matching Screenshot 3 top right)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF3A152E),
                        border = BorderStroke(1.dp, Color(0xFF6B2652)),
                        modifier = Modifier.clickable { onNavigateToSupport() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = "Support",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Support",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // --- HERO BANNER: "Invite Friends Earn Rewards" (Matching Screenshot 2 & 3) ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp)),
                color = Color(0xFF4A1233)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFBE185D), Color(0xFF4A1233))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "Invite Friends\nEarn Rewards",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 30.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            modifier = Modifier.clickable { onNavigateToTeam() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Invite now",
                                    color = Color(0xFF9D174D),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF9D174D),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- PRODUCT SHOWCASE BANNER: "Chosen Worldwide Trusted Worldwide" ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = DarkSurfaceElevated,
                border = BorderStroke(1.dp, DarkCardBorder)
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_plan_dairymilk_bar),
                        contentDescription = "A.R Mart Premium Collection",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp),
                        contentScale = ContentScale.Crop
                    )
                    // Text Overlay on top-right (Matching Screenshot 2 & 3)
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 18.dp, end = 18.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Chosen Worldwide",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Trusted Worldwide",
                            color = Color(0xFFE2E8F0),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 4 MAIN QUICK ACTIONS (Recharge, Withdraw, Team, VIP) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickCircleAction(
                    label = "Recharge",
                    icon = Icons.Default.CurrencyRupee,
                    gradientColors = listOf(Color(0xFFEC4899), Color(0xFFBE185D)),
                    onClick = onNavigateToDeposit,
                    testTag = "home_quick_recharge"
                )
                QuickCircleAction(
                    label = "Withdraw",
                    icon = Icons.Default.AccountBalanceWallet,
                    gradientColors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
                    onClick = onNavigateToWithdraw,
                    testTag = "home_quick_withdraw"
                )
                QuickCircleAction(
                    label = "Team",
                    icon = Icons.Default.Groups,
                    gradientColors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB)),
                    onClick = onNavigateToTeam,
                    testTag = "home_quick_team"
                )
                QuickCircleAction(
                    label = "VIP",
                    icon = Icons.Default.Diamond,
                    gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
                    onClick = onNavigateToVip,
                    testTag = "home_quick_vip"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECTION TITLE: Green Bar + "Activity Center" ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(EmeraldPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Activity Center",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- ACTIVITY CENTER CARDS (Matching Screenshot 2) ---
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Invite link (Activation reward ₹100 + COPY button)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF4A1233)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Invite link",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Activation reward ₹100",
                                    color = EmeraldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Invite Link", inviteUrl)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Invitation link copied! Friends get ₹100 activation reward.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A1233)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF9D174D)),
                            modifier = Modifier.testTag("copy_invite_link_button")
                        ) {
                            Text(
                                text = "COPY",
                                color = EmeraldPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 2. Lucky wheel (Win rate 100%)
                ActivityNavCard(
                    title = "Lucky wheel",
                    subtitle = "Win rate 100%",
                    icon = Icons.Default.CardGiftcard,
                    iconContainerColor = Color(0xFF7C2D12),
                    iconTint = Color(0xFFF97316),
                    onClick = onNavigateToRewards,
                    testTag = "activity_lucky_wheel"
                )

                // 3. Task rewards (Earn extra every day)
                ActivityNavCard(
                    title = "Task rewards",
                    subtitle = "Earn extra every day",
                    icon = Icons.Default.Task,
                    iconContainerColor = Color(0xFF1E3A5F),
                    iconTint = Color(0xFF38BDF8),
                    onClick = onNavigateToRewards,
                    testTag = "activity_task_rewards"
                )

                // 4. Daily sign in (Check in wins rewards)
                ActivityNavCard(
                    title = "Daily sign in",
                    subtitle = "Check in wins rewards",
                    icon = Icons.Default.CalendarToday,
                    iconContainerColor = Color(0xFF581C87),
                    iconTint = Color(0xFFA855F7),
                    onClick = onNavigateToRewards,
                    testTag = "activity_daily_signin"
                )

                // 5. Investment Portfolio (Holdings & Returns)
                ActivityNavCard(
                    title = "Investment Portfolio",
                    subtitle = "Holdings & transaction history",
                    icon = Icons.Default.TrendingUp,
                    iconContainerColor = Color(0xFF4A1233),
                    iconTint = EmeraldPrimary,
                    onClick = { onNavigateToHoldings?.invoke() ?: onNavigateToPlans() },
                    testTag = "activity_holdings_dashboard"
                )
            }
        }

        // --- FLOATING SUPPORT ACTION BUTTON (Matching Screenshot 2 bottom right) ---
        FloatingActionButton(
            onClick = onNavigateToSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 80.dp)
                .size(54.dp)
                .testTag("home_floating_support_fab"),
            containerColor = Color.White,
            contentColor = EmeraldPrimary,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.HeadsetMic,
                contentDescription = "Customer Support",
                tint = EmeraldPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun QuickCircleAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .width(80.dp)
            .height(96.dp)
            .clickable { onClick() }
            .testTag(testTag),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ActivityNavCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
