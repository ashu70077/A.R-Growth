package com.example.ui.rewards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ARGrowthRepository
import com.example.ui.common.ARGrowthGradientButton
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
import kotlinx.coroutines.launch

@Composable
fun RewardsScreen(
    userId: String,
    repository: ARGrowthRepository,
    onBack: (() -> Unit)? = null
) {
    var isClaimingCheckin by remember { mutableStateOf(false) }
    var hasClaimedCheckinToday by remember { mutableStateOf(false) }
    var showLuckyWheelModal by remember { mutableStateOf(false) }
    var rewardAlertMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "Rewards & Activity", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))

                // Daily Check-in Card
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = DarkCardBorder,
                    modifier = Modifier.testTag("daily_checkin_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Daily Sign-In Bonus", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Check in every 24h to claim ₹25", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ARGrowthGradientButton(
                        text = if (hasClaimedCheckinToday) "Claimed for Today" else "Claim ₹25.00 Daily Reward",
                        onClick = {
                            isClaimingCheckin = true
                            repository.claimDailyCheckin(userId) { success, msg, _ ->
                                isClaimingCheckin = false
                                if (success) {
                                    hasClaimedCheckinToday = true
                                    rewardAlertMsg = msg
                                } else {
                                    rewardAlertMsg = msg
                                }
                            }
                        },
                        isLoading = isClaimingCheckin,
                        enabled = !hasClaimedCheckinToday,
                        testTag = "claim_daily_checkin_button"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Lucky Wheel Card
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = VipGold.copy(alpha = 0.4f),
                    modifier = Modifier
                        .clickable { showLuckyWheelModal = true }
                        .testTag("lucky_wheel_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(VipGoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = VipGold, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Lucky Wheel Spin", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("100% win rate! Prizes up to ₹100", color = VipGold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VipGoldContainer
                        ) {
                            Text("SPIN NOW", color = VipGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Activity Milestone Tasks", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                listOf(
                    Pair("Submit KYC Identity Verification", "Bonus: ₹50 upon compliance approval"),
                    Pair("First Portfolio Plan Subscription", "Bonus: ₹100 Welcome cashback"),
                    Pair("Direct Referral First Allocation", "Bonus: ₹100 Activation voucher")
                ).forEach { (task, reward) ->
                    FintechCard(
                        modifier = Modifier.padding(bottom = 10.dp),
                        backgroundColor = DarkSurface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(reward, color = EmeraldLight, fontSize = 12.sp)
                            }
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Lucky Wheel Dialog
    if (showLuckyWheelModal) {
        LuckyWheelDialog(
            userId = userId,
            repository = repository,
            onDismiss = { showLuckyWheelModal = false },
            onWin = { prize ->
                rewardAlertMsg = "Congratulations! ₹$prize credited to your wallet available balance."
            }
        )
    }

    if (rewardAlertMsg != null) {
        AlertDialog(
            onDismissRequest = { rewardAlertMsg = null },
            title = { Text("Reward Claimed!", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(rewardAlertMsg!!, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { rewardAlertMsg = null }) {
                    Text("Awesome", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun LuckyWheelDialog(
    userId: String,
    repository: ARGrowthRepository,
    onDismiss: () -> Unit,
    onWin: (Double) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        title = {
            Text("A.R Growth Lucky Wheel", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Spin the wheel for guaranteed wallet bonuses", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                        .rotate(rotation.value),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sliceColors = listOf(EmeraldPrimary, VipGold, EmeraldLight, Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFA78BFA))
                        val sweep = 360f / sliceColors.size
                        sliceColors.forEachIndexed { i, color ->
                            drawArc(
                                color = color.copy(alpha = 0.8f),
                                startAngle = i * sweep,
                                sweepAngle = sweep,
                                useCenter = true
                            )
                        }
                        drawCircle(
                            color = DarkBackground,
                            radius = size.minDimension / 6
                        )
                    }
                    Text("SPIN", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                ARGrowthGradientButton(
                    text = if (isSpinning) "Spinning..." else "Spin Wheel",
                    onClick = {
                        isSpinning = true
                        coroutineScope.launch {
                            val targetRotation = rotation.value + 1440f + (60..300).random().toFloat()
                            rotation.animateTo(
                                targetValue = targetRotation,
                                animationSpec = tween(durationMillis = 2500)
                            )
                            repository.spinLuckyWheel(userId) { success, _, prize ->
                                isSpinning = false
                                onDismiss()
                                if (success) onWin(prize)
                            }
                        }
                    },
                    isLoading = isSpinning,
                    enabled = !isSpinning,
                    testTag = "spin_lucky_wheel_button"
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            if (!isSpinning) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextSecondary)
                }
            }
        },
        containerColor = DarkSurfaceElevated
    )
}
