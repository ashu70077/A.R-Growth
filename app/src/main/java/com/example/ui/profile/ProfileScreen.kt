package com.example.ui.profile

import android.content.Context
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.repository.ARGrowthRepository
import com.example.ui.common.ARGrowthTopBar
import com.example.ui.common.FintechCard
import com.example.ui.common.FintechTextField
import com.example.ui.common.StatusChip
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    repository: ARGrowthRepository,
    onNavigateToKyc: () -> Unit,
    onNavigateToVip: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "Account & Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // User Identity Header Card
            FintechCard(
                backgroundColor = DarkSurfaceElevated,
                borderColor = DarkCardBorder,
                modifier = Modifier.testTag("profile_header_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_argrowth_logo_1791180217825),
                            contentDescription = "Avatar",
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile.fullName.ifEmpty { "A.R Investor" },
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userProfile.mobile.ifEmpty { userProfile.email },
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VipGoldContainer
                            ) {
                                Text(
                                    text = "VIP ${userProfile.vipLevel}",
                                    color = VipGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            StatusChip(status = userProfile.kycStatus)
                        }
                    }

                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = EmeraldPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Account & Services", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            ProfileMenuItem(
                title = "KYC Verification",
                subtitle = "Status: ${userProfile.kycStatus}",
                icon = Icons.Default.Security,
                iconColor = EmeraldLight,
                onClick = onNavigateToKyc,
                testTag = "menu_kyc"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                title = "VIP Tier Privileges",
                subtitle = "Manage membership benefits",
                icon = Icons.Default.Diamond,
                iconColor = VipGold,
                onClick = onNavigateToVip,
                testTag = "menu_vip"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                title = "Notifications & Notices",
                subtitle = "Announcements and updates",
                icon = Icons.Default.Notifications,
                iconColor = Color(0xFF38BDF8),
                onClick = onNavigateToNotifications,
                testTag = "menu_notifications"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                title = "Help & Support Tickets",
                subtitle = "FAQs and Customer Service",
                icon = Icons.Default.Headphones,
                iconColor = Color(0xFFF472B6),
                onClick = onNavigateToHelp,
                testTag = "menu_help"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Compliance & Legal", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            ProfileMenuItem(
                title = "Terms & Conditions",
                subtitle = "Statutory financial service terms",
                icon = Icons.Default.Info,
                iconColor = TextSecondary,
                onClick = { showTermsDialog = true },
                testTag = "menu_terms"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                title = "Privacy Policy",
                subtitle = "Data encryption and protection",
                icon = Icons.Default.PrivacyTip,
                iconColor = TextSecondary,
                onClick = { showPrivacyDialog = true },
                testTag = "menu_privacy"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                title = "About A.R Growth Pvt. Ltd.",
                subtitle = "Corporate registration and details",
                icon = Icons.Default.VerifiedUser,
                iconColor = EmeraldPrimary,
                onClick = { showAboutDialog = true },
                testTag = "menu_about"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Switch to Admin Console if authorized
            if (userProfile.role == "ADMIN" || userProfile.email == "a7007718522@gmail.com") {
                ProfileMenuItem(
                    title = "A.R Growth Admin Console",
                    subtitle = "Administrative oversight & audit controls",
                    icon = Icons.Default.AdminPanelSettings,
                    iconColor = VipGold,
                    onClick = onNavigateToAdmin,
                    testTag = "menu_admin_portal"
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Logout Option
            ProfileMenuItem(
                title = "Log Out",
                subtitle = "End secure session",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                iconColor = ErrorRed,
                onClick = {
                    Firebase.auth.signOut()
                    coroutineScope.launch {
                        try {
                            credentialManager.clearCredentialState(ClearCredentialStateRequest())
                        } catch (e: Exception) {}
                        onLogout()
                    }
                },
                testTag = "menu_logout"
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showEditProfileDialog) {
        var editName by remember { mutableStateOf(userProfile.fullName) }
        var editMobile by remember { mutableStateOf(userProfile.mobile) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile Info", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    FintechTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = "Full Name"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FintechTextField(
                        value = editMobile,
                        onValueChange = { editMobile = it },
                        label = "Mobile Number"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = userProfile.copy(fullName = editName, mobile = editMobile)
                        repository.createOrUpdateProfile(updated) { _, _ -> }
                        showEditProfileDialog = false
                    }
                ) {
                    Text("Save", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms & Conditions", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "A.R Growth Pvt. Ltd. operates compliant financial services and portfolio growth plans. All transactions are logged in an immutable ledger. Yield estimations are governed by statutory market disclosures. Self-referrals and duplicate accounts violate terms and result in account suspension.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Understood", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your sensitive KYC documents and banking details are encrypted and securely maintained in compliance with Information Technology (Reasonable Security Practices) Rules. We never share customer financial data with unauthorized third parties.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Understood", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About A.R Growth Pvt. Ltd.", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("A.R Growth Pvt. Ltd.", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Corporate Fintech & Wealth Management Platform", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Version: 1.0.0 (Production Build)", color = TextSecondary, fontSize = 12.sp)
                    Text("Support: support@argrowth.in", color = TextSecondary, fontSize = 12.sp)
                    Text("Authorized Financial Compliance & Security Guaranteed", color = EmeraldLight, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun ProfileMenuItem(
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
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = TextSecondary, fontSize = 12.sp)
                }
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
