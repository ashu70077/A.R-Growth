package com.example.ui.wallet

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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.ScrollableTabRow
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
import com.example.data.model.KycRecord
import com.example.data.model.KycStatus
import com.example.data.model.TransactionRecord
import com.example.data.model.UserWallet
import com.example.data.repository.ARGrowthRepository
import com.example.ui.common.ARGrowthGradientButton
import com.example.ui.common.ARGrowthTopBar
import com.example.ui.common.FintechCard
import com.example.ui.common.FintechTextField
import com.example.ui.common.StatusChip
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import java.util.Locale

@Composable
fun WalletScreen(
    wallet: UserWallet?,
    transactions: List<TransactionRecord>,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var selectedFilterIndex by remember { mutableIntStateOf(0) }
    val filterTabs = listOf("All", "Deposits", "Withdrawals", "Rewards")

    val filteredTransactions = when (selectedFilterIndex) {
        1 -> transactions.filter { it.type == "DEPOSIT" }
        2 -> transactions.filter { it.type == "WITHDRAWAL" }
        3 -> transactions.filter { it.type == "REWARD" || it.type == "COMMISSION" }
        else -> transactions
    }

    val available = wallet?.availableBalance ?: 0.0
    val pending = wallet?.pendingBalance ?: 0.0
    val total = available + pending

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "My Wallet Ledger", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Wallet Balance Summary Card
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = DarkCardBorder,
                    modifier = Modifier.testTag("wallet_balance_card")
                ) {
                    Text("Total Net Balance", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹" + String.format(Locale.US, "%,.2f", total),
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = DarkCardBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Available for Withdrawal", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = "₹" + String.format(Locale.US, "%,.2f", available),
                                color = EmeraldPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Pending Audit / Clearing", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = "₹" + String.format(Locale.US, "%,.2f", pending),
                                color = TextSecondary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ARGrowthGradientButton(
                            text = "Deposit Funds",
                            onClick = onDepositClick,
                            modifier = Modifier.weight(1f),
                            testTag = "wallet_deposit_button"
                        )
                        OutlinedButton(
                            onClick = onWithdrawClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("wallet_withdraw_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent)
                        ) {
                            Text("Withdraw", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Transaction Statements",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Tabs for filtering
                ScrollableTabRow(
                    selectedTabIndex = selectedFilterIndex,
                    containerColor = DarkBackground,
                    contentColor = EmeraldPrimary,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedFilterIndex]),
                            color = EmeraldPrimary
                        )
                    },
                    divider = {}
                ) {
                    filterTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedFilterIndex == index,
                            onClick = { selectedFilterIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    color = if (selectedFilterIndex == index) EmeraldPrimary else TextSecondary,
                                    fontWeight = if (selectedFilterIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    FintechCard(
                        backgroundColor = DarkSurface,
                        modifier = Modifier.padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No statement records found", color = TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    FintechCard(
                        modifier = Modifier.padding(bottom = 10.dp),
                        backgroundColor = DarkSurface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(DarkSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (tx.type) {
                                            "DEPOSIT" -> Icons.Default.CurrencyRupee
                                            "WITHDRAWAL" -> Icons.Default.AccountBalance
                                            else -> Icons.Default.SwapHoriz
                                        },
                                        contentDescription = null,
                                        tint = if (tx.type == "DEPOSIT") EmeraldPrimary else Color(0xFF60A5FA),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = tx.description.ifEmpty { tx.type },
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Ref: ${tx.id}",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val isCredit = tx.type == "DEPOSIT" || tx.type == "REWARD" || tx.type == "COMMISSION"
                                Text(
                                    text = (if (isCredit) "+₹" else "-₹") + String.format(Locale.US, "%,.2f", tx.amount),
                                    color = if (isCredit) EmeraldPrimary else Color(0xFFF87171),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                StatusChip(status = tx.status)
                            }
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

@Composable
fun DepositScreen(
    userId: String,
    repository: ARGrowthRepository,
    onBack: () -> Unit
) {
    var amountText by remember { mutableStateOf("1000") }
    var selectedMethod by remember { mutableStateOf("UPI Gateway") }
    var transactionRef by remember { mutableStateOf("") }
    var isCreatingOrder by remember { mutableStateOf(false) }
    var orderSubmittedTxId by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val presetAmounts = listOf(500, 1000, 2000, 5000, 10000)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "Deposit Funds", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            FintechCard(backgroundColor = DarkSurfaceElevated) {
                Text("Enter Deposit Amount (INR)", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                FintechTextField(
                    value = amountText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) amountText = it },
                    label = "Amount",
                    leadingIcon = { Text("₹", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                    testTag = "deposit_amount_field"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { preset ->
                        OutlinedButton(
                            onClick = { amountText = preset.toString() },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (amountText == preset.toString()) EmeraldPrimary else DarkCardBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (amountText == preset.toString()) EmeraldContainer else DarkSurface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "₹$preset",
                                color = if (amountText == preset.toString()) EmeraldLight else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Select Payment Gateway", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            listOf("UPI Gateway (GPay, PhonePe, Paytm)", "IMPS / NEFT Bank Transfer", "Corporate NetBanking").forEach { method ->
                FintechCard(
                    backgroundColor = if (selectedMethod == method) DarkSurfaceElevated else DarkSurface,
                    borderColor = if (selectedMethod == method) EmeraldPrimary else DarkCardBorder,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clickable { selectedMethod = method }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (method.startsWith("UPI")) Icons.Default.QrCode2 else Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(method, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                        RadioButton(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("UTR Reference / Transaction ID", color = TextSecondary, fontSize = 12.sp)
                Text(
                    text = "Generate Random UTR",
                    color = EmeraldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        transactionRef = "UPI" + (100000000000L..999999999999L).random().toString()
                    }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))

            FintechTextField(
                value = transactionRef,
                onValueChange = { transactionRef = it },
                label = "Payment UTR / Gateway Reference ID",
                placeholder = "e.g. UPI839102938102",
                testTag = "deposit_reference_input"
            )

            if (errorMessage != null) {
                Text(errorMessage!!, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Two Deposit Methods: Instant Credit vs Admin Audit
            ARGrowthGradientButton(
                text = "Instant Deposit & Credit (Direct)",
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val ref = transactionRef.ifEmpty { "UPI" + (100000000000L..999999999999L).random().toString() }
                    transactionRef = ref

                    if (amount < 100.0) {
                        errorMessage = "Minimum deposit amount is ₹100"
                    } else {
                        errorMessage = null
                        isCreatingOrder = true
                        repository.processDepositInstant(
                            userId = userId,
                            amount = amount,
                            paymentMethod = selectedMethod,
                            reference = ref
                        ) { success, result ->
                            isCreatingOrder = false
                            if (success) {
                                orderSubmittedTxId = result
                            } else {
                                errorMessage = result
                            }
                        }
                    }
                },
                isLoading = isCreatingOrder,
                testTag = "submit_deposit_instant_button"
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val ref = transactionRef.ifEmpty { "UTR" + (100000000000L..999999999999L).random().toString() }
                    transactionRef = ref

                    if (amount < 100.0) {
                        errorMessage = "Minimum deposit amount is ₹100"
                    } else {
                        errorMessage = null
                        isCreatingOrder = true
                        repository.createDepositOrder(
                            userId = userId,
                            amount = amount,
                            paymentMethod = selectedMethod,
                            reference = ref
                        ) { success, result ->
                            isCreatingOrder = false
                            if (success) {
                                orderSubmittedTxId = "Order $result created. Pending Admin Audit."
                            } else {
                                errorMessage = result
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DarkCardBorder)
            ) {
                Text("Submit for Admin Verification", color = TextSecondary, fontSize = 14.sp)
            }
        }
    }

    if (orderSubmittedTxId != null) {
        AlertDialog(
            onDismissRequest = {
                orderSubmittedTxId = null
                onBack()
            },
            title = { Text("Deposit Order Created", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Your deposit order $orderSubmittedTxId for ₹$amountText has been created and logged in the ledger.",
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Status: PENDING AUDIT. The funds will be credited to Available Balance upon gateway clearance.",
                        color = EmeraldPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        orderSubmittedTxId = null
                        onBack()
                    }
                ) {
                    Text("OK", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun WithdrawScreen(
    userId: String,
    wallet: UserWallet?,
    kycRecord: KycRecord?,
    repository: ARGrowthRepository,
    onNavigateToKyc: () -> Unit,
    onBack: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("UPI") }
    var payoutDetails by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var confirmationId by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val available = wallet?.availableBalance ?: 0.0
    val isKycApproved = kycRecord?.status == KycStatus.APPROVED.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "Withdrawal Request", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // KYC Gate Warning
            if (!isKycApproved) {
                FintechCard(
                    backgroundColor = DarkSurfaceElevated,
                    borderColor = VipGold
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = VipGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("KYC Verification Required", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "As per statutory compliance, approved identity verification is required before initiating payouts.",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Complete KYC Verification >",
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onNavigateToKyc() }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            FintechCard(backgroundColor = DarkSurfaceElevated) {
                Text("Available for Withdrawal", color = TextSecondary, fontSize = 12.sp)
                Text(
                    text = "₹" + String.format(Locale.US, "%,.2f", available),
                    color = EmeraldPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                FintechTextField(
                    value = amountText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) amountText = it },
                    label = "Withdrawal Amount",
                    placeholder = "Min ₹100",
                    leadingIcon = { Text("₹", color = EmeraldPrimary, fontWeight = FontWeight.Bold) },
                    testTag = "withdraw_amount_input"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text("Select Payout Destination", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FintechCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedMethod = "UPI" },
                    backgroundColor = if (selectedMethod == "UPI") DarkSurfaceElevated else DarkSurface,
                    borderColor = if (selectedMethod == "UPI") EmeraldPrimary else DarkCardBorder
                ) {
                    Text("UPI VPA ID", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Direct to VPA handle", color = TextSecondary, fontSize = 11.sp)
                }

                FintechCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedMethod = "BANK_TRANSFER" },
                    backgroundColor = if (selectedMethod == "BANK_TRANSFER") DarkSurfaceElevated else DarkSurface,
                    borderColor = if (selectedMethod == "BANK_TRANSFER") EmeraldPrimary else DarkCardBorder
                ) {
                    Text("Bank Account", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("NEFT/IMPS payout", color = TextSecondary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FintechTextField(
                value = payoutDetails,
                onValueChange = { payoutDetails = it },
                label = if (selectedMethod == "UPI") "UPI ID (e.g. mobile@upi)" else "Bank Name, A/C No, IFSC Code",
                placeholder = if (selectedMethod == "UPI") "investor@okhdfcbank" else "HDFC Bank, 5010029..., HDFC000123",
                testTag = "withdraw_payout_details_input"
            )

            Text(
                text = "Statutory TDS and banking processing guidelines apply. Withdrawals undergo compliance review.",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (errorMessage != null) {
                Text(errorMessage!!, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            ARGrowthGradientButton(
                text = "Submit Withdrawal Request",
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount < 100.0) {
                        errorMessage = "Minimum withdrawal is ₹100"
                    } else if (amount > available) {
                        errorMessage = "Withdrawal amount exceeds available balance"
                    } else if (payoutDetails.isEmpty()) {
                        errorMessage = "Please enter verified payout details"
                    } else {
                        errorMessage = null
                        isSubmitting = true
                        repository.submitWithdrawal(
                            userId = userId,
                            amount = amount,
                            method = selectedMethod,
                            details = payoutDetails
                        ) { success, result ->
                            isSubmitting = false
                            if (success) {
                                confirmationId = result
                            } else {
                                errorMessage = result
                            }
                        }
                    }
                },
                isLoading = isSubmitting,
                enabled = isKycApproved && available >= 100,
                testTag = "submit_withdrawal_button"
            )
        }
    }

    if (confirmationId != null) {
        AlertDialog(
            onDismissRequest = {
                confirmationId = null
                onBack()
            },
            title = { Text("Request Under Review", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Withdrawal request $confirmationId for ₹$amountText has been placed. Our compliance team will audit and execute the payout.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmationId = null
                        onBack()
                    }
                ) {
                    Text("Done", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}
