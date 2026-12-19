package com.example.ui.notifications

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppNotification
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

data class NoticeItem(
    val id: String,
    val title: String,
    val date: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val description: String
)

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    repository: ARGrowthRepository,
    onNavigateToSupport: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    var selectedNotice by remember { mutableStateOf<NoticeItem?>(null) }

    val notices = listOf(
        NoticeItem(
            id = "notif_01",
            title = "Cumulative Rewards",
            date = "2026-09-02 08:18:56",
            icon = Icons.Default.CardGiftcard,
            iconBgColor = Color(0xFFDC2626),
            description = "Special cumulative investment and holding rewards are now live for all verified active investors! Maintain portfolio allocations to unlock recurring yield bonuses."
        ),
        NoticeItem(
            id = "notif_02",
            title = "Referral Rewards",
            date = "2026-09-02 08:18:30",
            icon = Icons.Default.Groups,
            iconBgColor = Color(0xFFEA580C),
            description = "Earn instant ₹100 activation reward for every invited partner plus up to 10% direct tier commission on every portfolio deposit!"
        ),
        NoticeItem(
            id = "notif_03",
            title = "Daily Bonuses",
            date = "2026-09-02 08:18:04",
            icon = Icons.Default.MonetizationOn,
            iconBgColor = Color(0xFFEAB308),
            description = "Check-in daily in the Activity Center to claim immediate free wallet bonuses directly withdrawable to your bank account."
        ),
        NoticeItem(
            id = "notif_04",
            title = "Lucky Draw",
            date = "2026-09-02 08:17:27",
            icon = Icons.Default.Casino,
            iconBgColor = Color(0xFFE11D48),
            description = "Spin the Lucky Wheel for 100% win rate cash prizes ranging from ₹10.00 up to ₹100.00 instantly credited to your wallet balance."
        ),
        NoticeItem(
            id = "notif_05",
            title = "Official Channel",
            date = "2026-09-02 08:16:29",
            icon = Icons.AutoMirrored.Filled.Send,
            iconBgColor = Color(0xFF0284C7),
            description = "Join our verified Telegram official channel for real-time announcements, daily promo redemption codes, and dedicated support hotline."
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 72.dp)
        ) {
            // Header (Matching Screenshot 6)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onBack?.invoke() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Text(
                    text = "Notice",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onNavigateToSupport) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Support",
                        tint = EmeraldLight
                    )
                }
            }

            // Green Banner (Matching Screenshot 6)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF4A1233)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(Color(0xFFBE185D), Color(0xFF4A1233))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Announcements",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Stay up to date with the latest",
                        color = Color(0xFFFBCFE8),
                        fontSize = 13.sp
                    )
                }
            }

            // Notices List (Matching Screenshot 6)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                items(notices, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { selectedNotice = item }
                            .testTag("notice_item_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(item.iconBgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = EmeraldLight,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.date,
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }

        // Floating Support FAB
        FloatingActionButton(
            onClick = onNavigateToSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 80.dp)
                .size(52.dp)
                .testTag("notice_floating_support_fab"),
            containerColor = Color.White,
            contentColor = EmeraldPrimary,
            shape = CircleShape
        ) {
            Icon(Icons.Default.HeadsetMic, contentDescription = "Support", tint = EmeraldPrimary, modifier = Modifier.size(26.dp))
        }

        // Notice Details Dialog
        if (selectedNotice != null) {
            val item = selectedNotice!!
            AlertDialog(
                onDismissRequest = { selectedNotice = null },
                title = { Text(item.title, color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(item.date, color = EmeraldLight, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(item.description, color = TextSecondary, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { selectedNotice = null },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Understood", color = Color.White)
                    }
                },
                containerColor = DarkSurfaceElevated
            )
        }
    }
}
