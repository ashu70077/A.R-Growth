package com.example.ui.admin

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountStatus
import com.example.data.model.AuditLogEntry
import com.example.data.model.GrowthPlan
import com.example.data.model.KycRecord
import com.example.data.model.KycStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalRecord
import com.example.data.model.WithdrawalStatus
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
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldContainer
import com.example.ui.theme.WarningOrange
import java.util.Locale

@Composable
fun AdminPanelScreen(
    adminId: String,
    repository: ARGrowthRepository,
    onExitAdmin: () -> Unit
) {
    val context = LocalContext.current
    var selectedAdminTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Dashboard",
        "Users",
        "KYC Review",
        "Deposits",
        "Withdrawals",
        "Plans",
        "Tickets",
        "Announce",
        "Audit Log"
    )

    val allUsers by repository.observeAllUsers().collectAsState(initial = emptyList())
    val allKyc by repository.observeAllKyc().collectAsState(initial = emptyList())
    val allWithdrawals by repository.observeAllWithdrawals().collectAsState(initial = emptyList())
    val allTransactions by repository.observeAllTransactionsAdmin().collectAsState(initial = emptyList())
    val allTickets by repository.observeAllTicketsAdmin().collectAsState(initial = emptyList())
    val allPlans by repository.observePlans().collectAsState(initial = repository.getDefaultPlans())
    val auditLogs by repository.observeAuditLogs().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Admin Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExitAdmin) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Admin", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = VipGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("A.R Growth Admin Console", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Secure Compliance & Audit Portal", color = VipGold, fontSize = 11.sp)
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DarkSurfaceElevated,
                modifier = Modifier.clickable { onExitAdmin() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("User View", color = EmeraldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Horizontal tabs
        ScrollableTabRow(
            selectedTabIndex = selectedAdminTab,
            containerColor = DarkBackground,
            contentColor = VipGold,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedAdminTab]),
                    color = VipGold
                )
            },
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedAdminTab == index,
                    onClick = { selectedAdminTab = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedAdminTab == index) VipGold else TextSecondary,
                            fontWeight = if (selectedAdminTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedAdminTab) {
            0 -> AdminDashboardTab(
                users = allUsers,
                kyc = allKyc,
                withdrawals = allWithdrawals,
                transactions = allTransactions,
                tickets = allTickets
            )
            1 -> AdminUsersTab(
                users = allUsers,
                adminId = adminId,
                repository = repository
            )
            2 -> AdminKycTab(
                kycList = allKyc,
                adminId = adminId,
                repository = repository
            )
            3 -> AdminDepositsTab(
                transactions = allTransactions.filter { it.type == "DEPOSIT" },
                adminId = adminId,
                repository = repository
            )
            4 -> AdminWithdrawalsTab(
                withdrawals = allWithdrawals,
                adminId = adminId,
                repository = repository
            )
            5 -> AdminPlansTab(
                plans = allPlans,
                adminId = adminId,
                repository = repository
            )
            6 -> AdminTicketsTab(
                tickets = allTickets,
                adminId = adminId,
                repository = repository
            )
            7 -> AdminAnnouncementsTab(
                adminId = adminId,
                repository = repository
            )
            8 -> AdminAuditLogsTab(
                logs = auditLogs
            )
        }
    }
}

@Composable
fun AdminDashboardTab(
    users: List<UserProfile>,
    kyc: List<KycRecord>,
    withdrawals: List<WithdrawalRecord>,
    transactions: List<TransactionRecord>,
    tickets: List<SupportTicket>
) {
    val pendingKyc = kyc.count { it.status == KycStatus.PENDING.name }
    val pendingWithdrawals = withdrawals.count { it.status == WithdrawalStatus.PENDING.name }
    val pendingDeposits = transactions.count { it.type == "DEPOSIT" && it.status == "PENDING" }
    val openTickets = tickets.count { it.status == "OPEN" || it.status == "IN_PROGRESS" }
    val totalVolume = transactions.filter { it.status == "SUCCESS" }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))

            // Metric Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Total Users",
                    value = users.size.coerceAtLeast(1).toString(),
                    color = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Pending KYC",
                    value = pendingKyc.toString(),
                    color = if (pendingKyc > 0) WarningOrange else TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Pending Deposits",
                    value = pendingDeposits.toString(),
                    color = if (pendingDeposits > 0) EmeraldLight else TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Pending Payouts",
                    value = pendingWithdrawals.toString(),
                    color = if (pendingWithdrawals > 0) ErrorRed else TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Settled Volume",
                    value = "₹" + String.format(Locale.US, "%,.0f", totalVolume),
                    color = VipGold,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Open Tickets",
                    value = openTickets.toString(),
                    color = if (openTickets > 0) Color(0xFF38BDF8) else TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // System Health / Statutory Compliance Card
            FintechCard(backgroundColor = DarkSurfaceElevated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Operational Audit & Security Active", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Firestore rules enforced • No client-side balance modifications allowed", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun AdminMetricCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier,
        backgroundColor = DarkSurfaceElevated,
        borderColor = DarkCardBorder
    ) {
        Text(title, color = TextSecondary, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun AdminUsersTab(
    users: List<UserProfile>,
    adminId: String,
    repository: ARGrowthRepository
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = users.filter {
        it.fullName.contains(searchQuery, ignoreCase = true) ||
        it.mobile.contains(searchQuery) ||
        it.email.contains(searchQuery, ignoreCase = true) ||
        it.userId.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            FintechTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search by Name, Mobile, Email, UID",
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                testTag = "admin_search_users_input"
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (filtered.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No users matched query", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(filtered, key = { it.userId }) { user ->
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
                            Text(user.fullName.ifEmpty { "A.R User" }, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Mobile: ${user.mobile} • Role: ${user.role}", color = TextSecondary, fontSize = 12.sp)
                            Text("ID: ${user.userId}", color = TextSecondary, fontSize = 11.sp)
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusChip(status = user.kycStatus)
                                StatusChip(status = user.status)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                repository.toggleUserSuspension(user.userId, user.status, adminId) {}
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (user.status == "ACTIVE") ErrorRed else SuccessGreen),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent)
                        ) {
                            Text(
                                text = if (user.status == "ACTIVE") "Suspend" else "Activate",
                                color = if (user.status == "ACTIVE") ErrorRed else SuccessGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun AdminKycTab(
    kycList: List<KycRecord>,
    adminId: String,
    repository: ARGrowthRepository
) {
    var rejectReasonUserId by remember { mutableStateOf<String?>(null) }
    var reasonInput by remember { mutableStateOf("Document unclear or information mismatch") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        if (kycList.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No KYC submissions currently in the queue.", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(kycList, key = { it.userId }) { kyc ->
                FintechCard(
                    modifier = Modifier.padding(bottom = 12.dp),
                    backgroundColor = DarkSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(kyc.fullName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        StatusChip(status = kyc.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Document: ${kyc.documentType} • Number: ${kyc.documentNumber}", color = EmeraldLight, fontSize = 13.sp)
                    Text("Address: ${kyc.address}", color = TextSecondary, fontSize = 12.sp)
                    Text("User ID: ${kyc.userId}", color = TextSecondary, fontSize = 11.sp)

                    if (kyc.status == KycStatus.PENDING.name) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    repository.updateKycStatus(kyc.userId, KycStatus.APPROVED.name, "Identity documents verified", adminId) {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SuccessGreen)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { rejectReasonUserId = kyc.userId },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ErrorRed)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reject", color = ErrorRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (rejectReasonUserId != null) {
        AlertDialog(
            onDismissRequest = { rejectReasonUserId = null },
            title = { Text("Reject KYC Reason", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                FintechTextField(
                    value = reasonInput,
                    onValueChange = { reasonInput = it },
                    label = "Rejection Reason"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uid = rejectReasonUserId!!
                        rejectReasonUserId = null
                        repository.updateKycStatus(uid, KycStatus.REJECTED.name, reasonInput, adminId) {}
                    }
                ) {
                    Text("Confirm Reject", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectReasonUserId = null }) { Text("Cancel", color = TextSecondary) }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun AdminDepositsTab(
    transactions: List<TransactionRecord>,
    adminId: String,
    repository: ARGrowthRepository
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        if (transactions.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No deposit records found", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                FintechCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    backgroundColor = DarkSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "₹" + String.format(Locale.US, "%,.2f", tx.amount),
                                color = EmeraldPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Tx: ${tx.id}", color = TextSecondary, fontSize = 11.sp)
                            Text(tx.description, color = TextPrimary, fontSize = 12.sp)
                            Text("User: ${tx.userId}", color = TextSecondary, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusChip(status = tx.status)
                            if (tx.status == "PENDING") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        repository.verifyDepositAdmin(tx.id, tx.userId, tx.amount, adminId) {}
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, EmeraldPrimary)
                                ) {
                                    Text("Verify & Credit", color = EmeraldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun AdminWithdrawalsTab(
    withdrawals: List<WithdrawalRecord>,
    adminId: String,
    repository: ARGrowthRepository
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        if (withdrawals.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No withdrawal requests in queue", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(withdrawals, key = { it.id }) { wth ->
                FintechCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    backgroundColor = DarkSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "₹" + String.format(Locale.US, "%,.2f", wth.amount),
                                color = Color(0xFFF87171),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("ID: ${wth.id} • ${wth.payoutMethod}", color = TextSecondary, fontSize = 12.sp)
                            Text("Destination: ${wth.payoutDetails}", color = TextPrimary, fontSize = 12.sp)
                            Text("User: ${wth.userId}", color = TextSecondary, fontSize = 11.sp)
                        }
                        StatusChip(status = wth.status)
                    }

                    if (wth.status == WithdrawalStatus.PENDING.name || wth.status == WithdrawalStatus.REVIEW.name) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    repository.updateWithdrawalAdmin(
                                        wth.id,
                                        wth.userId,
                                        wth.amount,
                                        WithdrawalStatus.COMPLETED.name,
                                        "Bank payout verified",
                                        adminId
                                    ) {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SuccessGreen)
                            ) {
                                Text("Complete Payout", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    repository.updateWithdrawalAdmin(
                                        wth.id,
                                        wth.userId,
                                        wth.amount,
                                        WithdrawalStatus.REJECTED.name,
                                        "Bank account verification mismatch",
                                        adminId
                                    ) {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ErrorRed)
                            ) {
                                Text("Reject & Refund", color = ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun AdminPlansTab(
    plans: List<GrowthPlan>,
    adminId: String,
    repository: ARGrowthRepository
) {
    var showAddPlanDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            ARGrowthGradientButton(
                text = "+ Add New Growth Portfolio",
                onClick = { showAddPlanDialog = true },
                testTag = "admin_add_plan_button"
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        items(plans, key = { it.id }) { plan ->
            FintechCard(
                modifier = Modifier.padding(bottom = 10.dp),
                backgroundColor = DarkSurface
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(plan.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Min: ₹${plan.minAmount} • ${plan.durationDays} Days • Yield: ${plan.expectedReturnRate}%", color = EmeraldLight, fontSize = 12.sp)
                        Text("Category: ${plan.category} • Risk: ${plan.riskLevel}", color = TextSecondary, fontSize = 11.sp)
                    }
                    StatusChip(status = if (plan.active) "ACTIVE" else "INACTIVE")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (showAddPlanDialog) {
        var title by remember { mutableStateOf("") }
        var minAmountText by remember { mutableStateOf("1000") }
        var durationText by remember { mutableStateOf("30") }
        var returnRateText by remember { mutableStateOf("12.0") }
        var category by remember { mutableStateOf("Steady") }

        AlertDialog(
            onDismissRequest = { showAddPlanDialog = false },
            title = { Text("Configure New Plan", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    FintechTextField(value = title, onValueChange = { title = it }, label = "Plan Title")
                    Spacer(modifier = Modifier.height(8.dp))
                    FintechTextField(value = minAmountText, onValueChange = { minAmountText = it }, label = "Min Amount (INR)")
                    Spacer(modifier = Modifier.height(8.dp))
                    FintechTextField(value = durationText, onValueChange = { durationText = it }, label = "Tenure Duration (Days)")
                    Spacer(modifier = Modifier.height(8.dp))
                    FintechTextField(value = returnRateText, onValueChange = { returnRateText = it }, label = "Statutory Return Rate (%)")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newPlan = GrowthPlan(
                            id = "plan-" + System.currentTimeMillis().toString().takeLast(6),
                            title = title.ifEmpty { "A.R Growth Alpha" },
                            category = category,
                            minAmount = minAmountText.toDoubleOrNull() ?: 1000.0,
                            durationDays = durationText.toIntOrNull() ?: 30,
                            expectedReturnRate = returnRateText.toDoubleOrNull() ?: 10.0,
                            riskLevel = "Regulated",
                            active = true
                        )
                        repository.createGrowthPlanAdmin(newPlan, adminId) {}
                        showAddPlanDialog = false
                    }
                ) {
                    Text("Save Plan", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPlanDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun AdminTicketsTab(
    tickets: List<SupportTicket>,
    adminId: String,
    repository: ARGrowthRepository
) {
    var selectedTicket by remember { mutableStateOf<SupportTicket?>(null) }
    var replyInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        if (tickets.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No customer support tickets", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(tickets, key = { it.id }) { t ->
                FintechCard(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .clickable { selectedTicket = t },
                    backgroundColor = DarkSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.subject, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("User: ${t.userId} • Cat: ${t.category}", color = TextSecondary, fontSize = 11.sp)
                            Text(t.lastMessage, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
                        }
                        StatusChip(status = t.status)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (selectedTicket != null) {
        val t = selectedTicket!!
        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            title = { Text("Reply to Ticket: ${t.subject}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column {
                    Text("User message: ${t.lastMessage}", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    FintechTextField(
                        value = replyInput,
                        onValueChange = { replyInput = it },
                        label = "Admin Response"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (replyInput.isNotEmpty()) {
                            repository.sendTicketMessage(t.id, adminId, "Support Specialist", true, replyInput)
                            replyInput = ""
                            selectedTicket = null
                        }
                    }
                ) {
                    Text("Send & Close", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTicket = null }) { Text("Cancel", color = TextSecondary) }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}

@Composable
fun AdminAnnouncementsTab(
    adminId: String,
    repository: ARGrowthRepository
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ANNOUNCEMENT") }
    var resultMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Broadcast System Notice", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Sends a broadcast notification to all registered client wallets", color = TextSecondary, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        FintechTextField(
            value = title,
            onValueChange = { title = it },
            label = "Announcement Title",
            placeholder = "e.g. Scheduled Maintenance or New Portfolio"
        )

        Spacer(modifier = Modifier.height(12.dp))

        FintechTextField(
            value = body,
            onValueChange = { body = it },
            label = "Announcement Details",
            placeholder = "Enter full notice message..."
        )

        Spacer(modifier = Modifier.height(20.dp))

        ARGrowthGradientButton(
            text = "Publish Announcement",
            onClick = {
                if (title.isNotEmpty() && body.isNotEmpty()) {
                    repository.broadcastAnnouncementAdmin(title, body, category, adminId) {
                        resultMsg = "Notice successfully broadcasted to all users!"
                        title = ""
                        body = ""
                    }
                }
            },
            testTag = "admin_broadcast_button"
        )

        if (resultMsg != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(resultMsg!!, color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun AdminAuditLogsTab(logs: List<AuditLogEntry>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            Text("Immutable Security Audit Trail", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Logs all administrative approvals, modifications, and financial verifications.", color = TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (logs.isEmpty()) {
            item {
                FintechCard(backgroundColor = DarkSurface) {
                    Text("No security audit logs yet.", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                FintechCard(
                    modifier = Modifier.padding(bottom = 8.dp),
                    backgroundColor = DarkSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.action, color = EmeraldLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(log.adminId, color = VipGold, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(log.details, color = TextPrimary, fontSize = 12.sp)
                    if (log.targetUserId.isNotEmpty()) {
                        Text("Target: ${log.targetUserId}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}
