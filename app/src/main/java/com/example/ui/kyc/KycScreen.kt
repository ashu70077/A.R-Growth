package com.example.ui.kyc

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.DocumentType
import com.example.data.model.KycRecord
import com.example.data.model.KycStatus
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningOrange

@Composable
fun KycScreen(
    userId: String,
    kycRecord: KycRecord?,
    repository: ARGrowthRepository,
    onBack: (() -> Unit)? = null
) {
    var fullName by remember { mutableStateOf(kycRecord?.fullName ?: "") }
    var selectedDocType by remember { mutableStateOf(kycRecord?.documentType ?: DocumentType.PAN.name) }
    var documentNumber by remember { mutableStateOf(kycRecord?.documentNumber ?: "") }
    var address by remember { mutableStateOf(kycRecord?.address ?: "") }
    var isSubmitting by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf<String?>(null) }
    var isDocumentUploaded by remember { mutableStateOf(kycRecord != null) }

    val currentStatus = kycRecord?.status ?: KycStatus.NOT_SUBMITTED.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ARGrowthTopBar(title = "KYC Verification", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Status Card
            FintechCard(
                backgroundColor = DarkSurfaceElevated,
                borderColor = when (currentStatus) {
                    KycStatus.APPROVED.name -> SuccessGreen
                    KycStatus.PENDING.name -> WarningOrange
                    KycStatus.REJECTED.name -> ErrorRed
                    else -> DarkCardBorder
                },
                modifier = Modifier.testTag("kyc_status_card")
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
                                .background(
                                    when (currentStatus) {
                                        KycStatus.APPROVED.name -> SuccessGreen.copy(alpha = 0.2f)
                                        KycStatus.PENDING.name -> WarningOrange.copy(alpha = 0.2f)
                                        KycStatus.REJECTED.name -> ErrorRed.copy(alpha = 0.2f)
                                        else -> DarkSurfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (currentStatus) {
                                    KycStatus.APPROVED.name -> Icons.Default.CheckCircle
                                    KycStatus.PENDING.name -> Icons.Default.HourglassTop
                                    KycStatus.REJECTED.name -> Icons.Default.Error
                                    else -> Icons.Default.Security
                                },
                                contentDescription = null,
                                tint = when (currentStatus) {
                                    KycStatus.APPROVED.name -> SuccessGreen
                                    KycStatus.PENDING.name -> WarningOrange
                                    KycStatus.REJECTED.name -> ErrorRed
                                    else -> TextSecondary
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("KYC Verification Status", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = when (currentStatus) {
                                    KycStatus.APPROVED.name -> "Verified & Approved"
                                    KycStatus.PENDING.name -> "Under Compliance Review"
                                    KycStatus.REJECTED.name -> "Rejected"
                                    else -> "Not Submitted"
                                },
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    StatusChip(status = currentStatus)
                }

                if (currentStatus == KycStatus.REJECTED.name && kycRecord?.rejectionReason?.isNotEmpty() == true) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Reason: ${kycRecord.rejectionReason}",
                        color = ErrorRed,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (currentStatus != KycStatus.APPROVED.name) {
                Text("Identity Details", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                FintechTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Full Name as per Official ID",
                    placeholder = "e.g. Rahul Sharma",
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldPrimary) },
                    testTag = "kyc_fullname_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Select Document Type", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(DocumentType.PAN.name, DocumentType.AADHAAR.name, DocumentType.PASSPORT.name).forEach { doc ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedDocType = doc },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedDocType == doc) EmeraldContainer else DarkSurface,
                            border = BorderStroke(1.dp, if (selectedDocType == doc) EmeraldPrimary else DarkCardBorder)
                        ) {
                            Text(
                                text = doc,
                                color = if (selectedDocType == doc) EmeraldLight else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FintechTextField(
                    value = documentNumber,
                    onValueChange = { documentNumber = it.uppercase() },
                    label = "$selectedDocType Identification Number",
                    placeholder = if (selectedDocType == "PAN") "ABCDE1234F" else "12-digit UID",
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = EmeraldPrimary) },
                    testTag = "kyc_docnumber_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                FintechTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Residential Address",
                    placeholder = "Flat/Street, City, State, PIN",
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldPrimary) },
                    testTag = "kyc_address_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Simulated Document Capture / Upload
                FintechCard(
                    backgroundColor = DarkSurface,
                    modifier = Modifier
                        .clickable { isDocumentUploaded = true }
                        .testTag("upload_document_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDocumentUploaded) Icons.Default.CheckCircle else Icons.Default.UploadFile,
                                contentDescription = null,
                                tint = if (isDocumentUploaded) EmeraldPrimary else TextSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isDocumentUploaded) "$selectedDocType Front & Back Uploaded" else "Upload $selectedDocType Scan / Photo",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("Clear color photo / PDF (Max 5MB)", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        Text(
                            text = if (isDocumentUploaded) "Attached" else "Attach",
                            color = EmeraldPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                ARGrowthGradientButton(
                    text = if (currentStatus == KycStatus.PENDING.name) "Update Verification Info" else "Submit For Compliance Review",
                    onClick = {
                        if (fullName.isEmpty() || documentNumber.isEmpty() || address.isEmpty()) {
                            dialogMessage = "Please complete all identity and address fields."
                        } else {
                            isSubmitting = true
                            val record = KycRecord(
                                userId = userId,
                                fullName = fullName,
                                documentType = selectedDocType,
                                documentNumber = documentNumber,
                                address = address,
                                status = KycStatus.PENDING.name
                            )
                            repository.submitKyc(record) { success, msg ->
                                isSubmitting = false
                                dialogMessage = msg
                            }
                        }
                    },
                    isLoading = isSubmitting,
                    testTag = "submit_kyc_button"
                )
            } else {
                FintechCard(backgroundColor = DarkSurfaceElevated) {
                    Text("Verified Compliance Record", color = EmeraldPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Legal Name: ${kycRecord?.fullName ?: ""}", color = TextPrimary, fontSize = 13.sp)
                    Text("Document Type: ${kycRecord?.documentType ?: ""}", color = TextSecondary, fontSize = 13.sp)
                    Text("Document Number: ****${kycRecord?.documentNumber?.takeLast(4) ?: ""}", color = TextSecondary, fontSize = 13.sp)
                    Text("Address: ${kycRecord?.address ?: ""}", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your account has unrestricted deposit and withdrawal privileges.", color = EmeraldLight, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (dialogMessage != null) {
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text("KYC Compliance", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(dialogMessage!!, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) {
                    Text("OK", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurfaceElevated
        )
    }
}
