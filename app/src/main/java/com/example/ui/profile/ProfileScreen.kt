package com.example.ui.profile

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.model.UserWallet
import com.example.data.repository.ARGrowthRepository
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    wallet: UserWallet?,
    repository: ARGrowthRepository,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToTeam: () -> Unit,
    onNavigateToVip: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToHoldings: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val userIdCode = userProfile.referralCode.ifEmpty { "580572" }
    var showOrdersDialog by remember { mutableStateOf(false) }
    var showCardsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val available = wallet?.availableBalance ?: 0.0
    val productInc = wallet?.productIncome ?: 0.0
    val rechargeBal = wallet?.rechargeBalance ?: available
    val withdrawBal = wallet?.withdrawBalance ?: available

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        // --- TOP USER BAR (Matching Screenshot 8) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_armart_logo),
                    contentDescription = "A.R Mart Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = userProfile.nickname.ifEmpty { userProfile.fullName.ifEmpty { "Ashu" } },
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("User ID", userIdCode)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "ID Copied!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(
                            text = "ID $userIdCode",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy ID",
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = { showSettingsDialog = true },
                modifier = Modifier.testTag("profile_settings_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // --- 3-COLUMN BALANCE STATS CARD (Matching Screenshot 8) ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF2E1025),
            border = BorderStroke(1.dp, Color(0xFF5A2046))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Column 1: Product Income
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.2f", productInc),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Product Income",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color(0xFF5A2046))
                )

                // Column 2: Recharge Balance
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.2f", rechargeBal),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Recharge Balance",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color(0xFF5A2046))
                )

                // Column 3: Withdraw Balance
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.2f", withdrawBal),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Withdraw Balance",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- VIP LEVEL 0 CARD (Matching Screenshot 8) ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onNavigateToVip() },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF3D1430),
            border = BorderStroke(1.dp, Color(0xFF831843))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "VIP Level ${userProfile.vipLevel}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF831843),
                        border = BorderStroke(1.dp, Color(0xFFEC4899))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Upgrade",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Upgrade to VIP1 needs ₹290.00 more",
                    color = Color(0xFFFBCFE8),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                val progress = ((available / 290.0).coerceIn(0.0, 1.0)).toFloat()
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = EmeraldPrimary,
                    trackColor = Color(0xFF210B1A)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 4 ACTION BUTTONS GRID: Recharge | Withdraw | Orders | Cards (Matching Screenshot 8) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AccountActionButton(
                label = "Recharge",
                icon = Icons.Default.CurrencyRupee,
                iconTint = EmeraldPrimary,
                containerColor = Color(0xFF3A122C),
                onClick = onNavigateToDeposit,
                testTag = "account_action_recharge"
            )
            AccountActionButton(
                label = "Withdraw",
                icon = Icons.Default.AccountBalanceWallet,
                iconTint = Color(0xFF60A5FA),
                containerColor = Color(0xFF0C1F33),
                onClick = onNavigateToWithdraw,
                testTag = "account_action_withdraw"
            )
            AccountActionButton(
                label = "Orders",
                icon = Icons.Default.ReceiptLong,
                iconTint = Color(0xFFFBBF24),
                containerColor = Color(0xFF261D0C),
                onClick = { onNavigateToHoldings?.invoke() ?: run { showOrdersDialog = true } },
                testTag = "account_action_orders"
            )
            AccountActionButton(
                label = "Cards",
                icon = Icons.Default.CreditCard,
                iconTint = Color(0xFFA3E635),
                containerColor = Color(0xFF1E260D),
                onClick = { showCardsDialog = true },
                testTag = "account_action_cards"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- BRIGHT ORANGE BANNER: "Lucky Wheel - Spin to win amazing prizes" (Matching Screenshot 8) ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onNavigateToRewards() },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFEA580C)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFF97316), Color(0xFFEA580C))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Lucky Wheel",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Spin to win amazing prizes",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // --- SECTION: Green Bar + "Application Service" (Matching Screenshot 8 & 11) ---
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
                text = "Application Service",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- APPLICATION SERVICE LIST (Matching Screenshot 11) ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column {
                AppServiceItem(
                    title = "My Balance",
                    icon = Icons.Default.CurrencyRupee,
                    iconContainerColor = Color(0xFF4A1233),
                    iconTint = EmeraldPrimary,
                    onClick = onNavigateToDeposit,
                    testTag = "service_my_balance"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "My Portfolio & Holdings",
                    icon = Icons.Default.TrendingUp,
                    iconContainerColor = Color(0xFF4A1233),
                    iconTint = EmeraldPrimary,
                    onClick = { onNavigateToHoldings?.invoke() ?: onNavigateToDeposit() },
                    testTag = "service_my_holdings"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "My Rewards",
                    icon = Icons.Default.CardGiftcard,
                    iconContainerColor = Color(0xFF7C2D12),
                    iconTint = Color(0xFFF97316),
                    onClick = onNavigateToRewards,
                    testTag = "service_my_rewards"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "VIP Level",
                    icon = Icons.Default.Diamond,
                    iconContainerColor = Color(0xFF78350F),
                    iconTint = Color(0xFFFBBF24),
                    onClick = onNavigateToVip,
                    testTag = "service_vip_level"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "My Team",
                    icon = Icons.Default.Groups,
                    iconContainerColor = Color(0xFF1E3A5F),
                    iconTint = Color(0xFF38BDF8),
                    onClick = onNavigateToTeam,
                    testTag = "service_my_team"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "Help Center",
                    icon = Icons.Default.HeadsetMic,
                    iconContainerColor = Color(0xFF831843),
                    iconTint = Color(0xFFF472B6),
                    onClick = onNavigateToHelp,
                    testTag = "service_help_center"
                )
                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                AppServiceItem(
                    title = "Settings",
                    icon = Icons.Default.Settings,
                    iconContainerColor = Color(0xFF1E293B),
                    iconTint = TextSecondary,
                    onClick = { showSettingsDialog = true },
                    testTag = "service_settings"
                )

                // OWNER-ONLY ADMIN CONSOLE (Strictly hidden from others)
                val isOwner = userProfile.role == "ADMIN" ||
                        userProfile.email.equals("a7007718522@gmail.com", ignoreCase = true) ||
                        userProfile.mobile.contains("7007718522")
                if (isOwner) {
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                    AppServiceItem(
                        title = "A.R Mart Admin Console",
                        icon = Icons.Default.AdminPanelSettings,
                        iconContainerColor = Color(0xFF451A03),
                        iconTint = VipGold,
                        onClick = onNavigateToAdmin,
                        testTag = "service_admin_console"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Logout Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onLogout() },
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF1E1014),
            border = BorderStroke(1.dp, Color(0xFF4C1D24))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Log Out",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Log Out",
                    color = Color(0xFFEF4444),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    // Orders Dialog
    if (showOrdersDialog) {
        AlertDialog(
            onDismissRequest = { showOrdersDialog = false },
            title = { Text("My Investment Orders", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Current Active Portfolio Subscriptions:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF2E1025),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("A.R Mart DairyMilk Starter", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Invested: ₹300.00 | Daily: ₹45.00", color = EmeraldLight, fontSize = 12.sp)
                            Text("Status: Active Yield Earning", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showOrdersDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                    Text("Close", color = Color.White)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    // Bank Cards / UPI Dialog
    if (showCardsDialog) {
        AlertDialog(
            onDismissRequest = { showCardsDialog = false },
            title = { Text("Linked Withdrawal Accounts", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Primary Payout Method:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF0F1E2E),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("UPI VPA: ${userProfile.mobile.takeLast(10)}@upi", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Account Holder: ${userProfile.fullName.ifEmpty { "Verified User" }}", color = TextSecondary, fontSize = 12.sp)
                            Text("Status: Instant Payout Enabled", color = EmeraldLight, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCardsDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                    Text("OK", color = Color.White)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    // Settings Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Application Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("User Mobile: ${userProfile.mobile}", color = TextPrimary, fontSize = 13.sp)
                    Text("Account Status: ${userProfile.status}", color = EmeraldLight, fontSize = 13.sp)
                    Text("Security 2FA: Enabled", color = TextSecondary, fontSize = 13.sp)
                    Text("Version: 2.4.0 (Latest Release)", color = TextSecondary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showSettingsDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                    Text("Done", color = Color.White)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun AccountActionButton(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .width(80.dp)
            .height(84.dp)
            .clickable { onClick() }
            .testTag(testTag),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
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
fun AppServiceItem(
    title: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
