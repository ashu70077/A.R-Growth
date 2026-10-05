package com.example.ui.plans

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GrowthPlan
import com.example.data.model.UserWallet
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
import java.util.Locale

@Composable
fun PlansScreen(
    userId: String,
    wallet: UserWallet?,
    plans: List<GrowthPlan>,
    repository: ARGrowthRepository,
    onBack: (() -> Unit)? = null
) {
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("Steady", "Benefits", "Event")
    val selectedCategory = categories[selectedCategoryIndex]

    val filteredPlans = plans.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        .ifEmpty { plans }

    var selectedPlanToInvest by remember { mutableStateOf<GrowthPlan?>(null) }
    var isInvesting by remember { mutableStateOf(false) }
    var investResult by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "Growth Portfolios", onBack = onBack)

        ScrollableTabRow(
            selectedTabIndex = selectedCategoryIndex,
            containerColor = DarkBackground,
            contentColor = EmeraldPrimary,
            edgePadding = 20.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                    color = EmeraldPrimary
                )
            },
            divider = {}
        ) {
            categories.forEachIndexed { index, cat ->
                Tab(
                    selected = selectedCategoryIndex == index,
                    onClick = { selectedCategoryIndex = index },
                    text = {
                        Text(
                            text = cat,
                            color = if (selectedCategoryIndex == index) EmeraldPrimary else TextSecondary,
                            fontWeight = if (selectedCategoryIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                // Statutory Risk Disclosure Notice
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = DarkCardBorder
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = VipGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Statutory Financial Disclosure: Financial instruments and growth portfolios carry market considerations. Historical yield performance does not imply guarantee.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(filteredPlans, key = { it.id }) { plan ->
                FintechCard(
                    modifier = Modifier.padding(bottom = 16.dp),
                    backgroundColor = DarkSurface,
                    borderColor = DarkCardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = "${plan.durationDays} DAYS TENURE",
                                color = EmeraldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VipGoldContainer
                        ) {
                            Text(
                                text = "Risk: ${plan.riskLevel}",
                                color = VipGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = plan.title,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = plan.terms,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = DarkCardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Minimum Entry", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = "₹" + String.format(Locale.US, "%,.2f", plan.minAmount),
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Expected Yield Target", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = "${plan.expectedReturnRate}% Statutory",
                                color = EmeraldPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ARGrowthGradientButton(
                        text = "Subscribe to Plan",
                        onClick = { selectedPlanToInvest = plan },
                        testTag = "invest_button_${plan.id}"
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    if (selectedPlanToInvest != null) {
        val plan = selectedPlanToInvest!!
        val available = wallet?.availableBalance ?: 0.0
        val canAfford = available >= plan.minAmount

        AlertDialog(
            onDismissRequest = { selectedPlanToInvest = null },
            title = {
                Text("Confirm Subscription", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "You are subscribing to ${plan.title} for a duration of ${plan.durationDays} days.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Amount: ₹${String.format(Locale.US, "%,.2f", plan.minAmount)}",
                        color = EmeraldPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your Available Balance: ₹${String.format(Locale.US, "%,.2f", available)}",
                        color = if (canAfford) TextSecondary else Color(0xFFF87171),
                        fontSize = 12.sp
                    )
                    if (!canAfford) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Insufficient funds in available wallet. Please deposit first.",
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isInvesting = true
                        repository.investInPlan(
                            userId = userId,
                            plan = plan,
                            amount = plan.minAmount
                        ) { success, msg ->
                            isInvesting = false
                            selectedPlanToInvest = null
                            investResult = msg
                        }
                    },
                    enabled = canAfford && !isInvesting
                ) {
                    if (isInvesting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = EmeraldPrimary)
                    } else {
                        Text("Confirm", color = if (canAfford) EmeraldPrimary else TextSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlanToInvest = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    if (investResult != null) {
        AlertDialog(
            onDismissRequest = { investResult = null },
            title = { Text("Portfolio Subscription", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(investResult!!, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { investResult = null }) {
                    Text("OK", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}
