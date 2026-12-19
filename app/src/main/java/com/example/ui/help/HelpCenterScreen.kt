package com.example.ui.help

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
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
import com.example.ui.theme.VipGoldContainer

@Composable
fun HelpCenterScreen(
    userId: String,
    userEmail: String,
    tickets: List<SupportTicket>,
    repository: ARGrowthRepository,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var expandedFaqIndex by remember { mutableIntStateOf(-1) }
    var showCreateTicketDialog by remember { mutableStateOf(false) }
    var selectedTicketForChat by remember { mutableStateOf<SupportTicket?>(null) }

    val faqs = listOf(
        Pair("How soon is my deposit processed?", "UPI and NetBanking deposits are verified against gateway settlements. Typically cleared within 5 to 30 minutes after submitting the reference ID."),
        Pair("What are the withdrawal timings and minimums?", "Withdrawal requests can be submitted 24/7. Payout processing operates on banking days with a minimum payout threshold of ₹100."),
        Pair("Why is KYC identity verification mandatory?", "In accordance with RBI statutory guidelines and Prevention of Money Laundering compliance, identity verification protects client capital."),
        Pair("How are portfolio returns calculated?", "Returns are derived strictly from underlying fund yield strategies and statutory tenures as detailed in each Growth Plan sheet.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header (Matching Screenshot 10)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onBack?.invoke() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Help Center", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        // Green Banner (Matching Screenshot 10)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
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
                    text = "Service center",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We're here for you whenever you need help",
                    color = Color(0xFFFBCFE8),
                    fontSize = 13.sp
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))

                // 1. Recharge not received? (Matching Screenshot 10)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCreateTicketDialog = true }
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF4A1233)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Recharge not received?", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "If your deposit has not arrived within 24 hours, submit a ticket and our team will help.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        Icon(Icons.Default.ExpandMore, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }

                // 2. Online customer service (Matching Screenshot 10)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCreateTicketDialog = true }
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF7C2D12)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Online customer service", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Available 08:00:00 — 17:30:00. Tap here to chat with us.",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Icon(Icons.Default.ExpandMore, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }

                // 3. Telegram channel (Matching Screenshot 10)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/argrowth_official"))
                            try { context.startActivity(intent) } catch (e: Exception) {}
                        }
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1E3A5F)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("T", color = Color(0xFF38BDF8), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Telegram channel", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Follow for latest news, events and benefits.",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Icon(Icons.Default.ExpandMore, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Your Support Tickets", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (tickets.isEmpty()) {
                item {
                    FintechCard(backgroundColor = DarkSurface) {
                        Text("No support tickets submitted yet. Tap 'Open Ticket' for assistance.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                items(tickets, key = { it.id }) { ticket ->
                    FintechCard(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .clickable { selectedTicketForChat = ticket },
                        backgroundColor = DarkSurface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ticket.subject, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Ref: ${ticket.id} • ${ticket.category}", color = TextSecondary, fontSize = 11.sp)
                                if (ticket.lastMessage.isNotEmpty()) {
                                    Text(ticket.lastMessage, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
                                }
                            }
                            StatusChip(status = ticket.status)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Frequently Asked Questions", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(faqs) { (question, answer) ->
                val index = faqs.indexOfFirst { it.first == question }
                val isExpanded = expandedFaqIndex == index

                FintechCard(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .clickable { expandedFaqIndex = if (isExpanded) -1 else index },
                    backgroundColor = DarkSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = question,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                    }
                    AnimatedVisibility(visible = isExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = DarkCardBorder)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = answer, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    if (showCreateTicketDialog) {
        CreateTicketDialog(
            userId = userId,
            userEmail = userEmail,
            repository = repository,
            onDismiss = { showCreateTicketDialog = false }
        )
    }

    if (selectedTicketForChat != null) {
        TicketChatDialog(
            ticket = selectedTicketForChat!!,
            repository = repository,
            onDismiss = { selectedTicketForChat = null }
        )
    }
}

@Composable
fun CreateTicketDialog(
    userId: String,
    userEmail: String,
    repository: ARGrowthRepository,
    onDismiss: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Recharge / Deposit") }
    var message by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        title = { Text("Submit Support Ticket", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                FintechTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = "Subject",
                    placeholder = "e.g. Deposit not reflected"
                )
                Spacer(modifier = Modifier.height(10.dp))
                FintechTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = "Detailed Message",
                    placeholder = "Describe your issue with reference ID"
                )
                if (err != null) {
                    Text(err!!, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (subject.isEmpty() || message.isEmpty()) {
                        err = "Please fill subject and message"
                    } else {
                        isSending = true
                        repository.createTicket(
                            userId = userId,
                            userEmail = userEmail,
                            category = category,
                            subject = subject,
                            message = message
                        ) { success, _ ->
                            isSending = false
                            onDismiss()
                        }
                    }
                },
                enabled = !isSending
            ) {
                Text("Submit", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
        containerColor = DarkSurfaceElevated
    )
}

@Composable
fun TicketChatDialog(
    ticket: SupportTicket,
    repository: ARGrowthRepository,
    onDismiss: () -> Unit
) {
    var replyText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(ticket.subject, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Status: ${ticket.status}", color = EmeraldPrimary, fontSize = 12.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = DarkSurface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Ticket Description:", color = TextSecondary, fontSize = 11.sp)
                        Text(ticket.lastMessage, color = TextPrimary, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                FintechTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = "Reply to Help Desk",
                    placeholder = "Type message..."
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (replyText.isNotEmpty()) {
                        repository.sendTicketMessage(
                            ticketId = ticket.id,
                            senderId = ticket.userId,
                            senderName = "Client",
                            isAdmin = false,
                            message = replyText
                        )
                        replyText = ""
                        onDismiss()
                    }
                }
            ) {
                Text("Send Reply", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        },
        containerColor = DarkSurfaceElevated
    )
}
