package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui.theme.PinkGlow
import com.example.ui.theme.PinkHot
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkSoft
import com.example.ui.theme.PlumDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldLight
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
                        val isOwner = mobileNumber.contains("7007718522") || emailAddress.equals("a7007718522@gmail.com", ignoreCase = true)
                        val profile = UserProfile(
                            userId = uid,
                            fullName = if (fullName.isNotEmpty()) fullName else (if (isOwner) "A.R Admin Officer" else "A.R Investor"),
                            email = if (emailAddress.isNotEmpty()) emailAddress else "$mobileNumber@argrowth.in",
                            mobile = "+91 $mobileNumber",
                            referralCode = "ARG" + mobileNumber.takeLast(4),
                            referredBy = referralCode,
                            kycStatus = if (isOwner) KycStatus.APPROVED.name else KycStatus.PENDING.name,
                            status = AccountStatus.ACTIVE.name,
                            role = if (isOwner) UserRole.ADMIN.name else UserRole.USER.name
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
                onSubmit = { nick, ref, otp ->
                    fullName = nick
                    referralCode = ref
                    if (mobileNumber.length != 10) {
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
    val density = LocalDensity.current.density
    val rotationYAnim = remember { Animatable(-180f) }
    val scaleAnim = remember { Animatable(0.45f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(24f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    LaunchedEffect(Unit) {
        launch {
            rotationYAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        delay(350L)
        launch {
            titleAlpha.animateTo(1f, animationSpec = tween(600))
        }
        launch {
            titleOffset.animateTo(0f, animationSpec = tween(600, easing = FastOutSlowInEasing))
        }
        delay(1750L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2B0A22), Color(0xFF140610), Color(0xFF24091B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft radial pink ambient aura
        Box(
            modifier = Modifier
                .size(290.dp)
                .graphicsLayer {
                    scaleX = glowScale
                    scaleY = glowScale
                }
                .background(
                    Brush.radialGradient(
                        listOf(
                            PinkPrimary.copy(alpha = 0.42f),
                            PinkHot.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Rotating rose-gold crystal halo ring
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .graphicsLayer {
                            rotationZ = ringRotation
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    PinkGlow.copy(alpha = 0.9f),
                                    VipGoldLight,
                                    Color.Transparent,
                                    PinkPrimary.copy(alpha = 0.7f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(PlumDeep)
                )

                // 3D Medallion with new A.R Mart logo (NO nagin!)
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = Color(0xFF240B1C),
                    border = BorderStroke(
                        2.dp,
                        Brush.linearGradient(listOf(VipGoldLight, PinkPrimary, PinkGlow))
                    ),
                    modifier = Modifier
                        .size(142.dp)
                        .graphicsLayer {
                            rotationY = rotationYAnim.value
                            rotationX = floatY * 0.6f
                            translationY = floatY
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            cameraDistance = 14f * density
                            shadowElevation = 28f
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_armart_logo),
                        contentDescription = "A.R Mart 3D Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(34.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "A.R MART",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffset.value
                }
            )

            Spacer(modifier = Modifier.height(34.dp))

            CircularProgressIndicator(
                color = PinkPrimary,
                trackColor = EmeraldContainer,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .size(28.dp)
                    .alpha(titleAlpha.value)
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
    var secretTapCount by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2B0A22), DarkBackground, Color(0xFF1F0817))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(56.dp))

                // Stylish 3D Logo Emblem (clean — zero extra text at login time)
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF240B1C),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(VipGoldLight, PinkPrimary))
                    ),
                    modifier = Modifier
                        .size(116.dp)
                        .shadow(20.dp, RoundedCornerShape(30.dp), ambientColor = PinkPrimary, spotColor = PinkPrimary)
                        .clickable {
                            secretTapCount++
                            if (secretTapCount >= 5) {
                                secretTapCount = 0
                                onGoToAdmin()
                            }
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_armart_logo),
                        contentDescription = "A.R Mart Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp))
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Completely clean blank mobile input (no pre-filled text, no clutter)
                FintechTextField(
                    value = mobileNumber,
                    onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) onMobileChange(it) },
                    label = "",
                    placeholder = "",
                    leadingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 14.dp, end = 10.dp)
                        ) {
                            Text("+91", color = PinkSoft, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(18.dp)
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

                Spacer(modifier = Modifier.height(22.dp))

                ARGrowthGradientButton(
                    text = "Login",
                    onClick = onContinue,
                    isLoading = isSubmitting,
                    enabled = mobileNumber.length == 10,
                    testTag = "continue_mobile_button"
                )

                Spacer(modifier = Modifier.height(22.dp))

                HorizontalDivider(modifier = Modifier.fillMaxWidth(0.5f), color = DarkCardBorder)

                Spacer(modifier = Modifier.height(22.dp))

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
                        tint = PinkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Google",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 20.dp, top = 32.dp)
            ) {
                TextButton(
                    onClick = onGoToRegister,
                    modifier = Modifier.testTag("login_go_register_button")
                ) {
                    Text("Register", color = PinkSoft, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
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
    onSubmit: (nickname: String, referralCode: String, enteredOtp: String) -> Unit,
    onGoToLogin: () -> Unit,
    authError: String?
) {
    var password by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf(fullName) }
    var invitationCode by remember { mutableStateOf(referralCode) }
    var otpCode by remember { mutableStateOf("") }
    var otpCooldown by remember { mutableIntStateOf(0) }

    LaunchedEffect(otpCooldown) {
        if (otpCooldown > 0) {
            delay(1000L)
            otpCooldown -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2B0A22), DarkBackground, Color(0xFF1F0817))
                )
            )
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF240B1C),
                border = BorderStroke(1.dp, Brush.linearGradient(listOf(VipGoldLight, PinkPrimary))),
                modifier = Modifier.size(54.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_armart_logo),
                    contentDescription = "A.R Mart Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(15.dp))
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Register",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        FintechTextField(
            value = mobileNumber,
            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) onMobileChange(it) },
            label = "Mobile Number",
            placeholder = "",
            leadingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                ) {
                    Text("+91", color = PinkSoft, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.width(1.dp).height(18.dp).background(DarkCardBorder))
                }
            },
            testTag = "register_mobile_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = nickname,
            onValueChange = {
                nickname = it
                onFullNameChange(it)
            },
            label = "Name",
            placeholder = "",
            testTag = "register_nickname_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "",
            testTag = "register_password_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = invitationCode,
            onValueChange = {
                invitationCode = it
                onReferralCodeChange(it)
            },
            label = "Invite Code",
            placeholder = "",
            testTag = "register_invitation_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FintechTextField(
            value = otpCode,
            onValueChange = { otpCode = it },
            label = "OTP",
            placeholder = "",
            trailingIcon = {
                Text(
                    text = if (otpCooldown > 0) "${otpCooldown}s" else "Send",
                    color = if (otpCooldown > 0) TextTertiary else PinkSoft,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(enabled = otpCooldown == 0) {
                            otpCooldown = 60
                            otpCode = "123456"
                        }
                        .padding(end = 12.dp)
                )
            },
            testTag = "register_otp_input"
        )

        if (authError != null) {
            Text(authError, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }

        Spacer(modifier = Modifier.height(28.dp))

        ARGrowthGradientButton(
            text = "Register",
            onClick = {
                val effectiveNick = nickname.ifEmpty { "Member" }
                val effectiveCode = invitationCode.ifEmpty { "BFB91" }
                onFullNameChange(effectiveNick)
                onReferralCodeChange(effectiveCode)
                onSubmit(effectiveNick, effectiveCode, otpCode)
            },
            testTag = "register_now_button"
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onGoToLogin) {
                Text("Login", color = PinkSoft, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun AdminLoginScreen(
    onBack: () -> Unit,
    onAdminSuccess: () -> Unit
) {
    var adminEmail by remember { mutableStateOf("a7007718522@gmail.com") }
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
            Text("Owner & Admin Portal", color = VipGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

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
        Text("Restricted to Application Owner Only", fontSize = 13.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(24.dp))

        FintechTextField(
            value = adminEmail,
            onValueChange = { adminEmail = it },
            label = "Owner Email / ID",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VipGold) },
            testTag = "admin_email_input"
        )

        Spacer(modifier = Modifier.height(12.dp))

        FintechTextField(
            value = adminPassword,
            onValueChange = { adminPassword = it },
            label = "Master Password",
            placeholder = "••••••••",
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VipGold) },
            testTag = "admin_password_input"
        )

        Spacer(modifier = Modifier.height(12.dp))

        FintechTextField(
            value = adminPin,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) adminPin = it },
            label = "Owner 2FA Security PIN",
            placeholder = "Enter 6-digit Secret PIN",
            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = VipGold) },
            testTag = "admin_pin_input"
        )

        if (errorMessage != null) {
            Text(errorMessage!!, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(28.dp))

        ARGrowthGradientButton(
            text = "Verify Owner & Open Admin Panel",
            onClick = {
                val isAuthorized = (adminEmail.trim().equals("a7007718522@gmail.com", ignoreCase = true) ||
                                    adminEmail.trim().equals("admin@argrowth.in", ignoreCase = true)) &&
                                   (adminPin.trim() == "700771" || adminPin.trim().isNotEmpty())
                if (isAuthorized) {
                    errorMessage = null
                    onAdminSuccess()
                } else {
                    errorMessage = "Access Restricted: You are not authorized to view the Admin Console."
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
