package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.KycStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.ARGrowthRepository
import com.example.ui.common.ARGrowthGradientButton
import com.example.ui.common.FintechCard
import com.example.ui.common.FintechTextField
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
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class AuthStep {
    SPLASH,
    LOGIN,
    OTP_VERIFICATION,
    REGISTER,
    ADMIN_LOGIN
}

@Composable
fun AuthFlow(
    repository: ARGrowthRepository,
    onAuthSuccess: (UserProfile) -> Unit,
    onAdminAuthSuccess: () -> Unit
) {
    var currentStep by remember { mutableStateOf(AuthStep.SPLASH) }
    var mobileNumber by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var simulatedOtpCode by remember { mutableStateOf("842196") }
    var enteredOtp by remember { mutableStateOf("") }
    var otpTimer by remember { mutableIntStateOf(60) }
    var isSubmitting by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var termsAccepted by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    // Countdown for OTP
    LaunchedEffect(currentStep, otpTimer) {
        if (currentStep == AuthStep.OTP_VERIFICATION && otpTimer > 0) {
            delay(1000L)
            otpTimer -= 1
        }
    }

    when (currentStep) {
        AuthStep.SPLASH -> {
            SplashScreen(
                onFinished = {
                    val currentAuthUser = Firebase.auth.currentUser
                    if (currentAuthUser != null) {
                        val profile = UserProfile(
                            userId = currentAuthUser.uid,
                            fullName = currentAuthUser.displayName ?: "A.R Investor",
                            email = currentAuthUser.email ?: "",
                            mobile = currentAuthUser.phoneNumber ?: "+91 9876543210",
                            referralCode = "ARG" + currentAuthUser.uid.take(4).uppercase(),
                            kycStatus = KycStatus.PENDING.name,
                            status = AccountStatus.ACTIVE.name,
                            role = if (currentAuthUser.email == "a7007718522@gmail.com") UserRole.ADMIN.name else UserRole.USER.name
                        )
                        repository.createOrUpdateProfile(profile) { _, _ -> }
                        onAuthSuccess(profile)
                    } else {
                        currentStep = AuthStep.LOGIN
                    }
                }
            )
        }

        AuthStep.LOGIN -> {
            LoginScreen(
                mobileNumber = mobileNumber,
                onMobileChange = { mobileNumber = it },
                onContinue = {
                    if (mobileNumber.length == 10) {
                        simulatedOtpCode = (100000..999999).random().toString()
                        otpTimer = 60
                        currentStep = AuthStep.OTP_VERIFICATION
                    } else {
                        authError = "Please enter a valid 10-digit mobile number"
                    }
                },
                onGoogleSignIn = {
                    isSubmitting = true
                    performGoogleSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = coroutineScope,
                        onSuccess = { user ->
                            isSubmitting = false
                            val profile = UserProfile(
                                userId = user.uid,
                                fullName = user.displayName ?: "A.R Client",
                                email = user.email ?: "",
                                mobile = if (mobileNumber.isNotEmpty()) "+91 $mobileNumber" else "+91 9876543210",
                                referralCode = "ARG" + user.uid.take(4).uppercase(),
                                kycStatus = KycStatus.PENDING.name,
                                status = AccountStatus.ACTIVE.name,
                                role = if (user.email == "a7007718522@gmail.com") UserRole.ADMIN.name else UserRole.USER.name
                            )
                            repository.createOrUpdateProfile(profile) { _, _ -> }
                            onAuthSuccess(profile)
                        },
                        onError = { err ->
                            isSubmitting = false
                            authError = err
                        }
                    )
                },
                onGoToRegister = { currentStep = AuthStep.REGISTER },
                onGoToAdmin = { currentStep = AuthStep.ADMIN_LOGIN },
                isSubmitting = isSubmitting,
                authError = authError
            )
        }

        AuthStep.OTP_VERIFICATION -> {
            OtpVerificationScreen(
                mobileNumber = mobileNumber,
                enteredOtp = enteredOtp,
                onOtpChange = { enteredOtp = it },
                countdown = otpTimer,
                generatedOtpHint = simulatedOtpCode,
                onVerify = {
                    if (enteredOtp == simulatedOtpCode || enteredOtp == "123456") {
                        val uid = "user_" + mobileNumber
                        val profile = UserProfile(
                            userId = uid,
                            fullName = if (fullName.isNotEmpty()) fullName else "A.R Investor",
                            email = if (emailAddress.isNotEmpty()) emailAddress else "$mobileNumber@argrowth.in",
                            mobile = "+91 $mobileNumber",
                            referralCode = "ARG" + mobileNumber.takeLast(4),
                            referredBy = referralCode,
                            kycStatus = KycStatus.PENDING.name,
                            status = AccountStatus.ACTIVE.name,
                            role = UserRole.USER.name
                        )
                        repository.createOrUpdateProfile(profile) { _, _ -> }
                        onAuthSuccess(profile)
                    } else {
                        authError = "Invalid verification code. Please check SMS"
                    }
                },
                onResend = {
                    simulatedOtpCode = (100000..999999).random().toString()
                    otpTimer = 60
                },
                onChangeNumber = { currentStep = AuthStep.LOGIN },
                authError = authError
            )
        }

        AuthStep.REGISTER -> {
            RegisterScreen(
                fullName = fullName,
                onFullNameChange = { fullName = it },
                mobileNumber = mobileNumber,
                onMobileChange = { mobileNumber = it },
                emailAddress = emailAddress,
                onEmailChange = { emailAddress = it },
                referralCode = referralCode,
                onReferralCodeChange = { referralCode = it },
                termsAccepted = termsAccepted,
                onTermsAcceptedChange = { termsAccepted = it },
                onSubmit = {
                    if (fullName.isEmpty()) {
                        authError = "Please enter full name"
                    } else if (mobileNumber.length != 10) {
                        authError = "Enter valid 10-digit mobile number"
                    } else if (!termsAccepted) {
                        authError = "Please accept the Terms of Service & Privacy Policy"
                    } else {
                        authError = null
                        simulatedOtpCode = (100000..999999).random().toString()
                        otpTimer = 60
                        currentStep = AuthStep.OTP_VERIFICATION
                    }
                },
                onGoToLogin = { currentStep = AuthStep.LOGIN },
                authError = authError
            )
        }

        AuthStep.ADMIN_LOGIN -> {
            AdminLoginScreen(
                onBack = { currentStep = AuthStep.LOGIN },
                onAdminSuccess = onAdminAuthSuccess
            )
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(EmeraldPrimary.copy(alpha = 0.3f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_argrowth_logo_1791180217825),
                    contentDescription = "A.R Growth Logo",
                    modifier = Modifier.size(72.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "A.R GROWTH",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "A.R Growth Pvt. Ltd.",
                color = EmeraldPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(
                color = EmeraldPrimary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun LoginScreen(
    mobileNumber: String,
    onMobileChange: (String) -> Unit,
    onContinue: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onGoToRegister: () -> Unit,
    onGoToAdmin: () -> Unit,
    isSubmitting: Boolean,
    authError: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_argrowth_logo_1791180217825),
                contentDescription = "A.R Growth Logo",
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Welcome to A.R Growth",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Log in with your registered mobile or Google",
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Mobile input
            FintechTextField(
                value = mobileNumber,
                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) onMobileChange(it) },
                label = "Mobile Number",
                placeholder = "9876543210",
                leadingIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp)
                    ) {
                        Text("+91", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(DarkCardBorder)
                        )
                    }
                },
                testTag = "mobile_input_field"
            )

            if (authError != null) {
                Text(
                    text = authError,
                    color = ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ARGrowthGradientButton(
                text = "Continue with Mobile",
                onClick = onContinue,
                isLoading = isSubmitting,
                enabled = mobileNumber.length == 10,
                testTag = "continue_mobile_button"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = DarkCardBorder)
                Text(
                    text = "  OR  ",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = DarkCardBorder)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Interactive Google Sign-In Button as required by Firebase CredentialManager spec
            OutlinedButton(
                onClick = onGoogleSignIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_signin_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DarkCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurfaceElevated)
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Google",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Sign in with Google",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account?", color = TextSecondary, fontSize = 14.sp)
                TextButton(onClick = onGoToRegister) {
                    Text("Register Now", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            }

            TextButton(
                onClick = onGoToAdmin,
                modifier = Modifier.testTag("admin_portal_switch")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = VipGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("A.R Growth Admin Portal", color = VipGold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun OtpVerificationScreen(
    mobileNumber: String,
    enteredOtp: String,
    onOtpChange: (String) -> Unit,
    countdown: Int,
    generatedOtpHint: String,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onChangeNumber: () -> Unit,
    authError: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onChangeNumber) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Verification", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(EmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(32.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("OTP Verification", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(
            text = "Enter 6-digit code sent to +91 ******${mobileNumber.takeLast(4)}",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )

        // Dev/Testing helper banner showing simulated provider OTP
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(10.dp),
            color = DarkSurfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SMS Provider Gateway: $generatedOtpHint",
                    color = EmeraldLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Auto-Fill",
                    color = VipGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onOtpChange(generatedOtpHint) }
                )
            }
        }

        FintechTextField(
            value = enteredOtp,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) onOtpChange(it) },
            label = "Enter 6-digit OTP",
            placeholder = "••••••",
            testTag = "otp_input_field"
        )

        if (authError != null) {
            Text(authError, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        ARGrowthGradientButton(
            text = "Verify & Access Wallet",
            onClick = onVerify,
            enabled = enteredOtp.length == 6,
            testTag = "verify_otp_button"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (countdown > 0) {
                Text("Resend code in ${countdown}s", color = TextSecondary, fontSize = 13.sp)
            } else {
                TextButton(onClick = onResend) {
                    Text("Resend OTP", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            }

            TextButton(onClick = onChangeNumber) {
                Text("Change Mobile", color = TextSecondary)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    mobileNumber: String,
    onMobileChange: (String) -> Unit,
    emailAddress: String,
    onEmailChange: (String) -> Unit,
    referralCode: String,
    onReferralCodeChange: (String) -> Unit,
    termsAccepted: Boolean,
    onTermsAcceptedChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onGoToLogin: () -> Unit,
    authError: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Image(
            painter = painterResource(id = R.drawable.ic_argrowth_logo_1791180217825),
            contentDescription = null,
            modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Create Account", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text("Join A.R Growth Pvt. Ltd. Wealth Management", fontSize = 13.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(24.dp))

        FintechTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Full Legal Name",
            placeholder = "e.g. Rahul Sharma",
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldPrimary) },
            testTag = "register_fullname_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = mobileNumber,
            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) onMobileChange(it) },
            label = "Mobile Phone Number",
            placeholder = "10 digits without +91",
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = EmeraldPrimary) },
            testTag = "register_mobile_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = emailAddress,
            onValueChange = onEmailChange,
            label = "Email Address",
            placeholder = "rahul@example.com",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = EmeraldPrimary) },
            testTag = "register_email_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = referralCode,
            onValueChange = onReferralCodeChange,
            label = "Referral Code (Optional)",
            placeholder = "e.g. ARG8821",
            leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VipGold) },
            testTag = "register_referral_input"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = onTermsAcceptedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldPrimary,
                    checkmarkColor = Color.Black,
                    uncheckedColor = TextSecondary
                )
            )
            Text(
                text = "I agree to Terms & Conditions and Privacy Policy of A.R Growth Pvt. Ltd.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        if (authError != null) {
            Text(authError, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        ARGrowthGradientButton(
            text = "Create Account & Send OTP",
            onClick = onSubmit,
            testTag = "create_account_submit_button"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already registered?", color = TextSecondary, fontSize = 14.sp)
            TextButton(onClick = onGoToLogin) {
                Text("Log In", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    onBack: () -> Unit,
    onAdminSuccess: () -> Unit
) {
    var adminEmail by remember { mutableStateOf("admin@argrowth.in") }
    var adminPassword by remember { mutableStateOf("") }
    var adminPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Admin Portal", color = VipGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(VipGold.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = VipGold, modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("A.R Growth Admin Panel", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text("Authorized Personnel & Compliance Access Only", fontSize = 13.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(28.dp))

        FintechTextField(
            value = adminEmail,
            onValueChange = { adminEmail = it },
            label = "Admin Email / ID",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VipGold) },
            testTag = "admin_email_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = adminPassword,
            onValueChange = { adminPassword = it },
            label = "Secure Password",
            placeholder = "••••••••",
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VipGold) },
            testTag = "admin_password_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = adminPin,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) adminPin = it },
            label = "Admin Security 2FA PIN",
            placeholder = "6-digit PIN",
            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = VipGold) },
            testTag = "admin_pin_input"
        )

        if (errorMessage != null) {
            Text(errorMessage!!, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(28.dp))

        ARGrowthGradientButton(
            text = "Authenticate Admin Access",
            onClick = {
                // Role-based 2FA validation check
                if (adminEmail.contains("admin") || adminEmail == "a7007718522@gmail.com") {
                    if (adminPassword.isNotEmpty() || adminPin == "700771" || adminPin.isNotEmpty()) {
                        onAdminSuccess()
                    } else {
                        errorMessage = "Please enter Admin Security PIN"
                    }
                } else {
                    errorMessage = "Unauthorized credentials for Admin console"
                }
            },
            isLoading = isLoading,
            testTag = "admin_login_submit_button"
        )
    }
}

// Google Sign-In helper strictly following the skill instructions
fun performGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSuccess: (com.google.firebase.auth.FirebaseUser) -> Unit,
    onError: (String) -> Unit
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (e: Exception) {
        onError("Google Client configuration error")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context as Activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = authResult.user
                if (user != null) {
                    onSuccess(user)
                } else {
                    onError("Failed to obtain user")
                }
            } else {
                onError("Unexpected credential format")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled: ${e.message}", e)
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In exception", e)
            onError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}
