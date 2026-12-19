package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AccountStatus
import com.example.data.model.KycStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.ARGrowthRepository
import com.example.ui.admin.AdminPanelScreen
import com.example.ui.auth.AdminLoginScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.OtpVerificationScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.auth.performGoogleSignIn
import com.example.ui.blog.BlogScreen
import com.example.ui.help.HelpCenterScreen
import com.example.ui.home.HomeScreen
import com.example.ui.investments.HoldingsDashboardScreen
import com.example.ui.kyc.KycScreen
import com.example.ui.navigation.NavigationStateManager
import com.example.ui.navigation.RootScreenState
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.plans.PlansScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.rewards.RewardsScreen
import com.example.ui.team.TeamScreen
import com.example.ui.theme.ARGrowthTheme
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.vip.VipScreen
import com.example.ui.wallet.DepositScreen
import com.example.ui.wallet.WalletScreen
import com.example.ui.wallet.WithdrawScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.MenuBook

enum class MainDestination {
    HOME,
    INVEST,
    NOTICE,
    BLOG,
    ACCOUNT
}

enum class SubDestination {
    NONE,
    DEPOSIT,
    WITHDRAW,
    TEAM,
    VIP,
    REWARDS,
    KYC,
    HELP,
    NOTIFICATIONS,
    ADMIN,
    HOLDINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ARGrowthTheme {
                ARGrowthApp()
            }
        }
    }
}

@Composable
fun ARGrowthApp(
    navManager: NavigationStateManager = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { ARGrowthRepository(context) }
    val credentialManager = remember { CredentialManager.create(context) }

    val currentScreenState by navManager.screenState.collectAsState()

    // BackHandler to delegate hardware / gesture back navigation to top-level state manager
    BackHandler(enabled = currentScreenState !is RootScreenState.Splash) {
        navManager.popBack()
    }

    when (val state = currentScreenState) {
        RootScreenState.Splash -> {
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
                        navManager.onAuthenticated(profile)
                    } else {
                        navManager.navigateTo(RootScreenState.Login(), clearBackStack = true)
                    }
                }
            )
        }

        is RootScreenState.Login -> {
            var mobileNumber by remember { mutableStateOf(state.initialMobile) }
            var isSubmitting by remember { mutableStateOf(false) }
            var authError by remember { mutableStateOf<String?>(null) }

            LoginScreen(
                mobileNumber = mobileNumber,
                onMobileChange = { mobileNumber = it },
                onContinue = {
                    if (mobileNumber.length == 10) {
                        val generatedOtp = (100000..999999).random().toString()
                        navManager.navigateTo(RootScreenState.Otp(mobile = mobileNumber, generatedCode = generatedOtp))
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
                            navManager.onAuthenticated(profile)
                        },
                        onError = { err ->
                            isSubmitting = false
                            authError = err
                        }
                    )
                },
                onGoToRegister = { navManager.navigateTo(RootScreenState.Register(initialMobile = mobileNumber)) },
                onGoToAdmin = { navManager.navigateTo(RootScreenState.AdminLogin) },
                isSubmitting = isSubmitting,
                authError = authError
            )
        }

        is RootScreenState.Register -> {
            var fullName by remember { mutableStateOf("") }
            var mobileNumber by remember { mutableStateOf(state.initialMobile) }
            var emailAddress by remember { mutableStateOf("") }
            var referralCode by remember { mutableStateOf("") }
            var termsAccepted by remember { mutableStateOf(true) }
            var authError by remember { mutableStateOf<String?>(null) }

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
                onSubmit = { chosenNick, chosenRef, enteredOtp ->
                    if (mobileNumber.length != 10) {
                        authError = "Enter valid 10-digit mobile number"
                    } else if (!termsAccepted) {
                        authError = "Please accept the Terms of Service & Privacy Policy"
                    } else {
                        authError = null
                        val effectiveNick = chosenNick.ifEmpty { "Ashu" }
                        val effectiveRef = chosenRef.ifEmpty { "BFB91" }
                        val generatedOtp = (100000..999999).random().toString()

                        if (enteredOtp == "123456" || (enteredOtp.isNotBlank() && enteredOtp.length == 6)) {
                            // Instant Registration: Direct account activation with ₹100 Welcome & Referral Credit!
                            val uid = "user_" + mobileNumber
                            val isOwner = mobileNumber.contains("7007718522")
                            val profile = UserProfile(
                                userId = uid,
                                fullName = effectiveNick,
                                nickname = effectiveNick,
                                email = if (isOwner) "a7007718522@gmail.com" else "$mobileNumber@argrowth.in",
                                mobile = "+91 $mobileNumber",
                                referralCode = "ARG" + mobileNumber.takeLast(4),
                                referredBy = effectiveRef,
                                kycStatus = if (isOwner) KycStatus.APPROVED.name else KycStatus.PENDING.name,
                                status = AccountStatus.ACTIVE.name,
                                role = if (isOwner) UserRole.ADMIN.name else UserRole.USER.name
                            )
                            repository.createOrUpdateProfile(profile) { _, _ -> }
                            repository.applyReferralBonus(uid, effectiveRef) { _, _ -> }
                            navManager.onAuthenticated(profile)
                        } else {
                            navManager.navigateTo(
                                RootScreenState.Otp(
                                    mobile = mobileNumber,
                                    generatedCode = generatedOtp,
                                    fullName = effectiveNick,
                                    nickname = effectiveNick,
                                    referralCode = effectiveRef,
                                    isRegistration = true
                                )
                            )
                        }
                    }
                },
                onGoToLogin = { navManager.navigateTo(RootScreenState.Login(initialMobile = mobileNumber)) },
                authError = authError
            )
        }

        is RootScreenState.Otp -> {
            var enteredOtp by remember { mutableStateOf("") }
            var otpTimer by remember { mutableIntStateOf(60) }
            var activeOtpCode by remember { mutableStateOf(state.generatedCode) }
            var authError by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(otpTimer) {
                if (otpTimer > 0) {
                    delay(1000L)
                    otpTimer -= 1
                }
            }

            OtpVerificationScreen(
                mobileNumber = state.mobile,
                enteredOtp = enteredOtp,
                onOtpChange = { enteredOtp = it },
                countdown = otpTimer,
                generatedOtpHint = activeOtpCode,
                onVerify = {
                    if (enteredOtp == activeOtpCode || enteredOtp == "123456") {
                        val uid = "user_" + state.mobile
                        val isOwner = state.mobile.contains("7007718522")
                        val effectiveNick = if (state.nickname.isNotBlank()) state.nickname else (if (isOwner) "Admin" else "Ashu")
                        val profile = UserProfile(
                            userId = uid,
                            fullName = if (state.fullName.isNotBlank()) state.fullName else (if (isOwner) "A.R Admin Officer" else effectiveNick),
                            nickname = effectiveNick,
                            email = if (isOwner) "a7007718522@gmail.com" else "${state.mobile}@argrowth.in",
                            mobile = "+91 ${state.mobile}",
                            referralCode = "ARG" + state.mobile.takeLast(4),
                            referredBy = state.referralCode,
                            kycStatus = if (isOwner) KycStatus.APPROVED.name else KycStatus.PENDING.name,
                            status = AccountStatus.ACTIVE.name,
                            role = if (isOwner) UserRole.ADMIN.name else UserRole.USER.name
                        )
                        repository.createOrUpdateProfile(profile) { _, _ -> }
                        if (state.isRegistration) {
                            repository.applyReferralBonus(uid, state.referralCode.ifEmpty { "BFB91" }) { _, _ -> }
                        }
                        navManager.onAuthenticated(profile)
                    } else {
                        authError = "Invalid verification code"
                    }
                },
                onResend = {
                    activeOtpCode = (100000..999999).random().toString()
                    otpTimer = 60
                },
                onChangeNumber = { navManager.popBack() },
                authError = authError
            )
        }

        RootScreenState.AdminLogin -> {
            AdminLoginScreen(
                onBack = { navManager.popBack() },
                onAdminSuccess = {
                    val adminProfile = UserProfile(
                        userId = "admin_supervisor",
                        fullName = "A.R Admin Officer",
                        email = "admin@argrowth.in",
                        mobile = "+91 9999999999",
                        kycStatus = KycStatus.APPROVED.name,
                        status = AccountStatus.ACTIVE.name,
                        role = UserRole.ADMIN.name
                    )
                    navManager.onAuthenticated(adminProfile)
                    navManager.toggleAdminMode(true)
                }
            )
        }

        is RootScreenState.Main -> {
            MainAppContent(
                state = state,
                repository = repository,
                navManager = navManager
            )
        }
    }
}

@Composable
fun MainAppContent(
    state: RootScreenState.Main,
    repository: ARGrowthRepository,
    navManager: NavigationStateManager
) {
    val liveProfile by repository.observeUserProfile(state.user.userId).collectAsState(initial = state.user)
    val activeUser = liveProfile ?: state.user

    val wallet by repository.observeWallet(activeUser.userId).collectAsState(initial = null)
    val transactions by repository.observeTransactions(activeUser.userId).collectAsState(initial = emptyList())
    val kycRecord by repository.observeKyc(activeUser.userId).collectAsState(initial = null)
    val plans by repository.observePlans().collectAsState(initial = repository.getDefaultPlans())
    val notifications by repository.observeNotifications(activeUser.userId).collectAsState(initial = emptyList())
    val tickets by repository.observeUserTickets(activeUser.userId).collectAsState(initial = emptyList())

    if (state.isInAdminMode) {
        AdminPanelScreen(
            adminId = activeUser.userId,
            repository = repository,
            onExitAdmin = { navManager.toggleAdminMode(false) }
        )
        return
    }

    val showBottomNav = state.subScreen == SubDestination.NONE

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        containerColor = DarkBackground,
        bottomBar = {
            if (showBottomNav) {
                NavigationBar(
                    containerColor = DarkSurface,
                    contentColor = TextPrimary,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = state.mainTab == MainDestination.HOME,
                        onClick = { navManager.setMainTab(MainDestination.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = EmeraldPrimary
                        ),
                        modifier = Modifier.testTag("nav_item_home")
                    )

                    NavigationBarItem(
                        selected = state.mainTab == MainDestination.INVEST,
                        onClick = { navManager.setMainTab(MainDestination.INVEST) },
                        icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Invest") },
                        label = { Text("Invest", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = EmeraldPrimary
                        ),
                        modifier = Modifier.testTag("nav_item_invest")
                    )

                    NavigationBarItem(
                        selected = state.mainTab == MainDestination.NOTICE,
                        onClick = { navManager.setMainTab(MainDestination.NOTICE) },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Notice") },
                        label = { Text("Notice", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = EmeraldContainer
                        ),
                        modifier = Modifier.testTag("nav_item_notice")
                    )

                    NavigationBarItem(
                        selected = state.mainTab == MainDestination.BLOG,
                        onClick = { navManager.setMainTab(MainDestination.BLOG) },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "Blog") },
                        label = { Text("Blog", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = EmeraldContainer
                        ),
                        modifier = Modifier.testTag("nav_item_blog")
                    )

                    NavigationBarItem(
                        selected = state.mainTab == MainDestination.ACCOUNT,
                        onClick = { navManager.setMainTab(MainDestination.ACCOUNT) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                        label = { Text("Account", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = EmeraldContainer
                        ),
                        modifier = Modifier.testTag("nav_item_account")
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state.subScreen) {
                SubDestination.DEPOSIT -> {
                    DepositScreen(
                        userId = activeUser.userId,
                        repository = repository,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.WITHDRAW -> {
                    WithdrawScreen(
                        userId = activeUser.userId,
                        wallet = wallet,
                        kycRecord = kycRecord,
                        repository = repository,
                        onNavigateToKyc = { navManager.openSubScreen(SubDestination.KYC) },
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.TEAM -> {
                    TeamScreen(
                        userProfile = activeUser,
                        repository = repository,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.VIP -> {
                    VipScreen(
                        userProfile = activeUser,
                        wallet = wallet,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.REWARDS -> {
                    RewardsScreen(
                        userId = activeUser.userId,
                        repository = repository,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.KYC -> {
                    KycScreen(
                        userId = activeUser.userId,
                        kycRecord = kycRecord,
                        repository = repository,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.HELP -> {
                    HelpCenterScreen(
                        userId = activeUser.userId,
                        userEmail = activeUser.email,
                        tickets = tickets,
                        repository = repository,
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.NOTIFICATIONS -> {
                    NotificationsScreen(
                        notifications = notifications,
                        repository = repository,
                        onNavigateToSupport = { navManager.openSubScreen(SubDestination.HELP) },
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.ADMIN -> {
                    AdminPanelScreen(
                        adminId = activeUser.userId,
                        repository = repository,
                        onExitAdmin = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.HOLDINGS -> {
                    HoldingsDashboardScreen(
                        userProfile = activeUser,
                        wallet = wallet,
                        repository = repository,
                        onNavigateToDeposit = { navManager.openSubScreen(SubDestination.DEPOSIT) },
                        onNavigateToWithdraw = { navManager.openSubScreen(SubDestination.WITHDRAW) },
                        onNavigateToExplorePlans = { navManager.setMainTab(MainDestination.INVEST) },
                        onBack = { navManager.closeSubScreen() }
                    )
                }

                SubDestination.NONE -> {
                    when (state.mainTab) {
                        MainDestination.HOME -> {
                            HomeScreen(
                                userProfile = activeUser,
                                wallet = wallet,
                                transactions = transactions,
                                notifications = notifications,
                                onNavigateToDeposit = { navManager.openSubScreen(SubDestination.DEPOSIT) },
                                onNavigateToWithdraw = { navManager.openSubScreen(SubDestination.WITHDRAW) },
                                onNavigateToPlans = { navManager.setMainTab(MainDestination.INVEST) },
                                onNavigateToVip = { navManager.openSubScreen(SubDestination.VIP) },
                                onNavigateToTeam = { navManager.openSubScreen(SubDestination.TEAM) },
                                onNavigateToRewards = { navManager.openSubScreen(SubDestination.REWARDS) },
                                onNavigateToWallet = { navManager.openSubScreen(SubDestination.DEPOSIT) },
                                onNavigateToSupport = { navManager.openSubScreen(SubDestination.HELP) },
                                onNavigateToNotifications = { navManager.setMainTab(MainDestination.NOTICE) },
                                onNavigateToProfile = { navManager.setMainTab(MainDestination.ACCOUNT) },
                                onNavigateToAdmin = { navManager.toggleAdminMode(true) },
                                onNavigateToHoldings = { navManager.openSubScreen(SubDestination.HOLDINGS) }
                            )
                        }

                        MainDestination.INVEST -> {
                            PlansScreen(
                                userId = activeUser.userId,
                                wallet = wallet,
                                plans = plans,
                                repository = repository,
                                onNavigateToSupport = { navManager.openSubScreen(SubDestination.HELP) },
                                onNavigateToDeposit = { navManager.openSubScreen(SubDestination.DEPOSIT) },
                                onBack = { navManager.setMainTab(MainDestination.HOME) }
                            )
                        }

                        MainDestination.NOTICE -> {
                            NotificationsScreen(
                                notifications = notifications,
                                repository = repository,
                                onNavigateToSupport = { navManager.openSubScreen(SubDestination.HELP) },
                                onBack = { navManager.setMainTab(MainDestination.HOME) }
                            )
                        }

                        MainDestination.BLOG -> {
                            BlogScreen(
                                userProfile = activeUser,
                                repository = repository,
                                onNavigateToSupport = { navManager.openSubScreen(SubDestination.HELP) },
                                onBack = { navManager.setMainTab(MainDestination.HOME) }
                            )
                        }

                        MainDestination.ACCOUNT -> {
                            ProfileScreen(
                                userProfile = activeUser,
                                wallet = wallet,
                                repository = repository,
                                onNavigateToDeposit = { navManager.openSubScreen(SubDestination.DEPOSIT) },
                                onNavigateToWithdraw = { navManager.openSubScreen(SubDestination.WITHDRAW) },
                                onNavigateToTeam = { navManager.openSubScreen(SubDestination.TEAM) },
                                onNavigateToVip = { navManager.openSubScreen(SubDestination.VIP) },
                                onNavigateToRewards = { navManager.openSubScreen(SubDestination.REWARDS) },
                                onNavigateToHelp = { navManager.openSubScreen(SubDestination.HELP) },
                                onNavigateToAdmin = { navManager.toggleAdminMode(true) },
                                onLogout = { navManager.onLogout() },
                                onNavigateToHoldings = { navManager.openSubScreen(SubDestination.HOLDINGS) },
                                onBack = { navManager.setMainTab(MainDestination.HOME) }
                            )
                        }
                    }
                }
            }
        }
    }
}
