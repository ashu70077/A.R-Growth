package com.example.ui.vip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.model.UserWallet
import com.example.ui.common.ARGrowthTopBar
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
import java.util.Locale

data class VipTierConfig(
    val level: Int,
    val title: String,
    val minDeposit: Double,
    val benefits: List<String>
)

@Composable
fun VipScreen(
    userProfile: UserProfile,
    wallet: UserWallet?,
    onBack: (() -> Unit)? = null
) {
    val totalAssets = (wallet?.availableBalance ?: 0.0) + (wallet?.pendingBalance ?: 0.0)
    val currentLevel = userProfile.vipLevel

    val vipTiers = listOf(
        VipTierConfig(
            level = 0,
            title = "VIP 0 - Member",
            minDeposit = 0.0,
            benefits = listOf("Standard market trade quotes", "Standard customer support", "1x daily sign-in reward")
        ),
        VipTierConfig(
            level = 1,
            title = "VIP 1 - Bronze Elite",
            minDeposit = 1000.0,
            benefits = listOf("0.5% reduced withdrawal processing fee", "1.5x daily sign-in reward", "Priority support queue")
        ),
        VipTierConfig(
            level = 2,
            title = "VIP 2 - Silver Prime",
            minDeposit = 5000.0,
            benefits = listOf("Exclusive Benefits-tier growth plans", "2x daily sign-in bonus", "Accelerated payout audit")
        ),
        VipTierConfig(
            level = 3,
            title = "VIP 3 - Gold Prestige",
            minDeposit = 20000.0,
            benefits = listOf("Dedicated relationship manager", "3x daily sign-in rewards", "Zero platform processing fee")
        ),
        VipTierConfig(
            level = 4,
            title = "VIP 4 - Platinum Sovereign",
            minDeposit = 50000.0,
            benefits = listOf("Custom institutional allocation", "VIP lounge offline events", "Max daily wheel spin quota")
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "VIP Privileges", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))

                // VIP Status Card
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = VipGold.copy(alpha = 0.5f),
                    modifier = Modifier.testTag("vip_header_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Membership", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = "VIP LEVEL $currentLevel",
                                color = VipGold,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(VipGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Diamond,
                                contentDescription = null,
                                tint = VipGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val nextTier = vipTiers.firstOrNull { it.level > currentLevel }
                    if (nextTier != null) {
                        val needed = (nextTier.minDeposit - totalAssets).coerceAtLeast(0.0)
                        val progress = (totalAssets / nextTier.minDeposit).coerceIn(0.0, 1.0).toFloat()
                        Text(
                            text = "Upgrade to VIP ${nextTier.level} needs ₹${String.format(Locale.US, "%,.2f", needed)} more assets",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = VipGold,
                            trackColor = DarkSurfaceVariant
                        )
                    } else {
                        Text("Highest VIP Level Reached", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text("Tier Privileges & Requirements", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(vipTiers, key = { it.level }) { tier ->
                val isCurrent = tier.level == currentLevel
                FintechCard(
                    modifier = Modifier.padding(bottom = 12.dp),
                    backgroundColor = if (isCurrent) DarkSurfaceElevated else DarkSurface,
                    borderColor = if (isCurrent) VipGold else DarkCardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tier.title,
                            color = if (isCurrent) VipGold else TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VipGoldContainer
                            ) {
                                Text(
                                    text = "ACTIVE TIER",
                                    color = VipGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Entry: ₹" + String.format(Locale.US, "%,.0f", tier.minDeposit),
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    tier.benefits.forEach { benefit ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isCurrent) EmeraldPrimary else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = benefit,
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
