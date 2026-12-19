package com.example.ui.blog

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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ForumPost
import com.example.data.model.UserProfile
import com.example.data.repository.ARGrowthRepository
import com.example.ui.common.ARGrowthGradientButton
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

@Composable
fun BlogScreen(
    userProfile: UserProfile,
    repository: ARGrowthRepository,
    onNavigateToSupport: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val forumPosts by repository.observeForumPosts().collectAsState(initial = emptyList())
    var showPublishDialog by remember { mutableStateOf(false) }
    var newPostText by remember { mutableStateOf("") }
    var newPostAmount by remember { mutableStateOf("150") }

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
            // Top Bar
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
                    text = "Forum",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onNavigateToSupport) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Help",
                        tint = EmeraldLight
                    )
                }
            }

            // User Info & Publish Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                color = Color(0xFF2E1025),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF5A2046))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_armart_logo),
                            contentDescription = "A.R Mart Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = userProfile.mobile.ifEmpty { "8881742716" },
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ID ***",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Button(
                        onClick = { showPublishDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("publish_post_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Publish", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Forum Posts List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(forumPosts, key = { it.id }) { post ->
                    Spacer(modifier = Modifier.height(12.dp))
                    ForumPostCard(post = post)
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }

        // Floating Support Button (matching Screenshot 9 bottom right)
        FloatingActionButton(
            onClick = onNavigateToSupport,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 80.dp)
                .size(52.dp)
                .testTag("floating_support_fab"),
            containerColor = Color.White,
            contentColor = EmeraldPrimary,
            shape = CircleShape
        ) {
            Icon(Icons.Default.HeadsetMic, contentDescription = "Support", tint = EmeraldPrimary, modifier = Modifier.size(26.dp))
        }

        // Publish Dialog
        if (showPublishDialog) {
            AlertDialog(
                onDismissRequest = { showPublishDialog = false },
                title = { Text("Publish Withdrawal Proof", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Share your successful withdrawal experience with other investors.", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newPostAmount,
                            onValueChange = { newPostAmount = it },
                            label = { Text("Amount Received (₹)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = newPostText,
                            onValueChange = { newPostText = it },
                            label = { Text("Review / Feedback") },
                            placeholder = { Text("e.g. Very fast withdraw! Received in 5 mins.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amount = newPostAmount.toDoubleOrNull() ?: 150.0
                            val text = newPostText.ifEmpty { "Very fast withdraw! Great service." }
                            val masked = if (userProfile.mobile.length >= 10) {
                                userProfile.mobile.take(2) + "****" + userProfile.mobile.takeLast(2)
                            } else "99****54"

                            repository.addForumPost(
                                ForumPost(
                                    id = "post_" + System.currentTimeMillis(),
                                    userId = userProfile.userId,
                                    userMaskedPhone = masked,
                                    rewardAmount = 13.0,
                                    text = text,
                                    withdrawAmount = amount + 7.0,
                                    receivedAmount = amount,
                                    tax = 7.0,
                                    bankRef = "UPI Ref: " + (100000000000L..999999999999L).random(),
                                    timestamp = "Just now"
                                )
                            )
                            Toast.makeText(context, "Review Published with ₹13 bonus credited!", Toast.LENGTH_SHORT).show()
                            showPublishDialog = false
                            newPostText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Submit & Earn ₹13", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPublishDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = DarkSurfaceElevated
            )
        }
    }
}

@Composable
fun ForumPostCard(post: ForumPost) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: User Masked Phone + Reward Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = post.userMaskedPhone,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = VipGold,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "₹" + String.format("%.2f", post.rewardAmount),
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Post Text
            Text(
                text = post.text,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dual Proof Cards (Matching Screenshot 9)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Slip 1: Withdrawal Record
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF210B1A),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF4E1F3E))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Surface(
                            color = Color(0xFF4A1233),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Account balance", color = TextSecondary, fontSize = 9.sp)
                                Text("₹5.30", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("₹" + String.format("%.2f", post.withdrawAmount), color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Surface(color = Color(0xFFDB2777), shape = RoundedCornerShape(4.dp)) {
                                Text("SUCCESSFUL", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                            }
                        }
                        Text("Received: ₹" + String.format("%.2f", post.receivedAmount), color = TextSecondary, fontSize = 9.sp)
                        Text("Tax: ₹" + String.format("%.2f", post.tax), color = TextSecondary, fontSize = 9.sp)
                    }
                }

                // Slip 2: Bank Credit SMS / Notification
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF210B1A),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF4E1F3E))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDB2777)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("C", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bank Alert", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Dear Customer, ₹" + String.format("%.2f", post.receivedAmount) + " CREDITED via " + post.bankRef,
                            color = TextSecondary,
                            fontSize = 8.sp,
                            lineHeight = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = post.timestamp,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
