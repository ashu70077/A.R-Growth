package com.example.ui.plans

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import com.example.data.model.GrowthPlan
import com.example.data.model.InvestmentProduct
import com.example.data.model.UserWallet
import com.example.data.repository.ARGrowthRepository
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PinkHot
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldDark
import com.example.ui.theme.VipGoldLight
import java.util.Locale

@Composable
fun PlansScreen(
    userId: String,
    wallet: UserWallet?,
    plans: List<GrowthPlan>,
    repository: ARGrowthRepository,
    onNavigateToSupport: () -> Unit = {},
    onNavigateToDeposit: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("Normal", "VIP", "All")
    val selectedCategory = categories[selectedCategoryIndex]

    val allProducts = remember { repository.getInvestmentProducts() }
    val normalCount = remember(allProducts) { allProducts.count { !it.isVip } }
    val vipCount = remember(allProducts) { allProducts.count { it.isVip } }

    val filteredProducts = remember(allProducts, selectedCategory) {
        when (selectedCategory) {
            "Normal" -> allProducts.filter { !it.isVip }
            "VIP" -> allProducts.filter { it.isVip }
            else -> allProducts
        }
    }

    var selectedProductToInvest by remember { mutableStateOf<InvestmentProduct?>(null) }
    var showInsufficientBalanceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF280A20), DarkBackground, DarkBackground)
                )
            )
            .padding(bottom = 72.dp)
    ) {
        // --- TOP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onBack?.invoke() },
                modifier = Modifier.testTag("plans_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "A.R Mart Plans",
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "$normalCount Normal • $vipCount VIP Verified Plans",
                    color = PinkSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(
                onClick = onNavigateToSupport,
                modifier = Modifier.testTag("plans_support_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Headphones,
                    contentDescription = "Support",
                    tint = PinkSoft
                )
            }
        }

        // --- SEPARATED TABS: Normal | VIP | All ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEachIndexed { index, cat ->
                val isSelected = selectedCategoryIndex == index
                val countLabel = when (cat) {
                    "Normal" -> "Normal ($normalCount)"
                    "VIP" -> "VIP ($vipCount)"
                    else -> "All (${allProducts.size})"
                }
                val isVipTab = cat == "VIP"

                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { selectedCategoryIndex = index }
                            .testTag("invest_tab_$cat"),
                        shape = RoundedCornerShape(24.dp),
                        color = when {
                            isSelected && isVipTab -> VipGold
                            isSelected -> PinkPrimary
                            else -> DarkSurfaceElevated
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected && isVipTab -> VipGoldLight
                                isSelected -> PinkSoft
                                isVipTab -> VipGold.copy(alpha = 0.5f)
                                else -> DarkCardBorder
                            }
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            if (isVipTab) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF281800) else VipGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = countLabel,
                                color = when {
                                    isSelected && isVipTab -> Color(0xFF281800)
                                    isSelected -> Color.White
                                    isVipTab -> VipGoldLight
                                    else -> TextSecondary
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (isVipTab) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 0.dp, end = 6.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = PinkHot
                        ) {
                            Text(
                                text = "HOT",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- SECTION HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selectedCategory == "VIP") VipGold else PinkPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (selectedCategory) {
                        "Normal" -> "Normal Starter Plans"
                        "VIP" -> "VIP Luxury Mart Plans"
                        else -> "All Mart Plans"
                    },
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = EmeraldLight,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Trusted Daily Payout",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // --- 10 INVESTMENT CARDS LIST ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredProducts, key = { it.id }) { product ->
                InvestmentProductCard(
                    product = product,
                    onInvestClick = {
                        val available = wallet?.availableBalance ?: 0.0
                        selectedProductToInvest = product
                        showInsufficientBalanceDialog = available < product.price
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    // Insufficient Balance Dialog
    if (showInsufficientBalanceDialog && selectedProductToInvest != null) {
        val prod = selectedProductToInvest!!
        AlertDialog(
            onDismissRequest = { showInsufficientBalanceDialog = false },
            title = { Text("Recharge Required", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "To activate ${prod.title}, you need ₹${String.format(Locale.US, "%,.2f", prod.price)}.",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Available balance: ₹${String.format(Locale.US, "%,.2f", wallet?.availableBalance ?: 0.0)}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showInsufficientBalanceDialog = false
                        onNavigateToDeposit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Recharge Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInsufficientBalanceDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }

    // Confirm Investment Dialog
    if (selectedProductToInvest != null && !showInsufficientBalanceDialog) {
        val prod = selectedProductToInvest!!
        AlertDialog(
            onDismissRequest = { selectedProductToInvest = null },
            title = { Text("Confirm Plan Activation", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Plan: ${prod.title}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Price: ₹${String.format(Locale.US, "%,.2f", prod.price)}", color = VipGoldLight, fontWeight = FontWeight.Bold)
                    Text("Daily Income: ₹${String.format(Locale.US, "%,.2f", prod.dailyEarnings)}", color = PinkSoft, fontWeight = FontWeight.Bold)
                    Text("Total Income: ₹${String.format(Locale.US, "%,.2f", prod.totalIncome)}", color = EmeraldLight, fontWeight = FontWeight.Bold)
                    Text("Duration: ${prod.durationText}", color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val plan = GrowthPlan(
                            id = prod.id,
                            title = prod.title,
                            category = prod.category,
                            minAmount = prod.price,
                            durationDays = prod.days,
                            expectedReturnRate = (prod.totalIncome / prod.price) * 100
                        )
                        repository.investInPlan(userId, plan, prod.price) { success, msg ->
                            if (success) {
                                repository.investInProduct(userId, prod) { _, _ -> }
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            selectedProductToInvest = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (prod.isVip) VipGold else PinkPrimary
                    )
                ) {
                    Text(
                        "Confirm & Invest",
                        color = if (prod.isVip) Color(0xFF281800) else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProductToInvest = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun InvestmentProductCard(
    product: InvestmentProduct,
    onInvestClick: () -> Unit
) {
    val borderColor = if (product.isVip) VipGold.copy(alpha = 0.65f) else DarkCardBorder
    val accentBrush = if (product.isVip) {
        Brush.horizontalGradient(listOf(VipGoldDark, VipGold, VipGoldLight))
    } else {
        Brush.horizontalGradient(listOf(EmeraldDark, PinkPrimary, EmeraldLight))
    }
    val roiMultiple = if (product.price > 0) product.totalIncome / product.price else 0.0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_card_${product.id}"),
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column {
            // Product Banner Photo with Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (product.imageRes != 0) product.imageRes else R.drawable.img_plan_dairymilk_bar
                    ),
                    contentDescription = product.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Soft bottom berry scrim for clean contrast
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, DarkSurface)
                            )
                        )
                )

                // Top-left Badge Row: VIP/NORMAL badge + optional tag
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (product.isVip) VipGold else PinkPrimary
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            if (product.isVip) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFF281800),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = product.vipBadge,
                                color = if (product.isVip) Color(0xFF281800) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (product.badgeText.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (product.isVip) PinkHot else Color(0xFF3A152E)
                        ) {
                            Text(
                                text = product.badgeText,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Top-right Duration Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = product.durationText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Bottom-left mini brand tag
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (product.isVip) VipGoldContainerColor else EmeraldContainer,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = if (product.isVip) VipGoldLight else PinkSoft,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "A.R Mart Verified",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Card Body
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.title,
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (product.tagline.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = product.tagline,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (product.isVip) VipGoldContainerColor else EmeraldContainer
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1fx", roiMultiple),
                            color = if (product.isVip) VipGoldLight else PinkSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sleek 2x2 Metrics Panel
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("PRICE", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹" + String.format(Locale.US, "%,.0f", product.price),
                                    color = VipGoldLight,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("DAILY INCOME", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "+₹" + String.format(Locale.US, "%,.0f", product.dailyEarnings),
                                    color = if (product.isVip) VipGold else PinkSoft,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("CYCLE", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${product.days} Days",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("TOTAL RETURN", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹" + String.format(Locale.US, "%,.0f", product.totalIncome),
                                    color = EmeraldLight,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Gradient Invest Button (Pink for Normal, Gold for VIP)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(accentBrush)
                        .clickable { onInvestClick() }
                        .testTag("invest_now_button_${product.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (product.isVip) "Activate VIP Plan" else "Invest Now",
                        color = if (product.isVip) Color(0xFF281800) else Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private val VipGoldContainerColor = Color(0xFF3D2508)
