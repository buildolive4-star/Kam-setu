package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.JobSeedData
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.ui.components.KaamSetuTopBar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenContainer
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SurfaceMuted
import com.example.util.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// SCREEN 01 – SPLASH SCREEN
@Composable
fun SplashScreen(
    isDataReady: Boolean,
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        }
        launch {
            alpha.animateTo(targetValue = 1f, animationSpec = tween(550))
        }
    }

    LaunchedEffect(isDataReady) {
        if (isDataReady) {
            delay(1100)
            onSplashFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandBlueDark, BrandBlue, Color(0xFF0E7490))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 12.dp,
                color = PureWhite
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon_kaamsetu),
                    contentDescription = "KaamSetu Logo",
                    modifier = Modifier
                        .size(104.dp)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "KaamSetu",
                style = MaterialTheme.typography.displayLarge,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Verified Local Jobs • Direct HR Calls",
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(36.dp))
            CircularProgressIndicator(
                color = PureWhite,
                trackColor = PureWhite.copy(alpha = 0.25f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = "Made for India's Workforce",
            style = MaterialTheme.typography.labelMedium,
            color = PureWhite.copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}

// SCREEN 02 – ONBOARDING (3 SLIDES)
private data class OnboardingSlide(
    val title: String,
    val description: String,
    val imageRes: Int,
    val badge: String
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Find Jobs Near You",
                description = "Discover 100% verified delivery, warehouse, back-office, sales & IT openings in your city and neighbourhood.",
                imageRes = R.drawable.img_onboarding_nearby,
                badge = "HYPERLOCAL SEARCH"
            ),
            OnboardingSlide(
                title = "Connect Directly With HR",
                description = "Skip long waiting queues. Call or WhatsApp verified company recruiters directly and book walk-in interviews.",
                imageRes = R.drawable.img_onboarding_hr,
                badge = "DIRECT HR ACCESS"
            ),
            OnboardingSlide(
                title = "Apply Easily and Track Applications",
                description = "Build a professional PDF resume in minutes, apply with one tap, and track every interview stage live.",
                imageRes = R.drawable.img_hero_banner,
                badge = "1-TAP APPLY & TRACK"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = PureWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = BrandBlueContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "KaamSetu",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = BrandGreenContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = slide.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftSurface),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        Image(
                            painter = painterResource(id = slide.imageRes),
                            contentDescription = slide.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Page Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(if (isSelected) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) BrandBlue else OutlineSubtle)
                    )
                }
            }

            val isLastPage = pagerState.currentPage == slides.lastIndex
            Button(
                onClick = {
                    if (isLastPage) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(if (isLastPage) "onboarding_get_started" else "onboarding_next"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isLastPage) "Get Started" else "Next",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// SCREEN 03 – LANGUAGE SELECTION
@Composable
fun LanguageSelectionScreen(
    currentLanguage: AppLanguage,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onConfirmLanguage: (AppLanguage) -> Unit
) {
    var selected by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    val strings = AppStrings.forLanguage(selected)

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            if (showBackButton) {
                KaamSetuTopBar(title = strings.chooseLanguageTitle, onBack = onBack)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (!showBackButton) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = BrandBlueContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = BrandBlue
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.chooseLanguageTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = "Select your preferred app language. You can change it anytime in Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(AppLanguage.entries) { lang ->
                    val isSelected = lang == selected
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_option_${lang.code}")
                            .clickable { selected = lang },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) BrandBlueContainer else PureWhite
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) BrandBlue else OutlineSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) BrandBlue else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = BrandBlue
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onConfirmLanguage(selected) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("language_continue_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(strings.continueLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// SCREEN 04 – LOGIN / SIGNUP (+91 + SIMULATED OTP)
@Composable
fun LoginOtpScreen(
    initialMobile: String = "",
    onOtpVerified: (String) -> Unit
) {
    var mobileNumber by remember { mutableStateOf(initialMobile) }
    var otpSent by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var resendSeconds by remember { mutableIntStateOf(30) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(otpSent, resendSeconds) {
        if (otpSent && resendSeconds > 0) {
            delay(1000)
            resendSeconds--
        }
    }

    Scaffold(containerColor = PureWhite) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = BrandBlueContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = BrandBlue
                            )
                        }
                    }
                    Column {
                        Text("KaamSetu", style = MaterialTheme.typography.titleLarge, color = BrandBlue)
                        Text(
                            "100% Free Job Search",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = if (!otpSent) "Login or Create Account" else "Verify Mobile Number",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (!otpSent) {
                        "Enter your 10-digit Indian mobile number to get instant HR callbacks and job alerts."
                    } else {
                        "Enter the 4-digit OTP sent to +91 $mobileNumber"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (!otpSent) {
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(10)
                            mobileNumber = digits
                            errorMsg = null
                        },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("98765 43210") },
                        leadingIcon = {
                            Surface(
                                color = BrandBlueContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    text = "🇮🇳 +91",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = errorMsg != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_mobile_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (errorMsg != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if (mobileNumber.length == 10) {
                                otpSent = true
                                resendSeconds = 30
                                otpInput = "1234"
                                errorMsg = null
                            } else {
                                errorMsg = "Please enter a valid 10-digit mobile number"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("send_otp_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Send OTP", style = MaterialTheme.typography.titleMedium)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            mobileNumber = "9876543210"
                            otpSent = true
                            otpInput = "1234"
                            resendSeconds = 30
                            errorMsg = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Quick Fill Demo Number (+91 9876543210)")
                    }
                } else {
                    Surface(
                        color = BrandGreenContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Simulated OTP Mode: Use 1234 (auto-filled for quick preview)",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { input ->
                            otpInput = input.filter { it.isDigit() }.take(4)
                            errorMsg = null
                        },
                        label = { Text("4-Digit OTP") },
                        placeholder = { Text("1234") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = errorMsg != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (errorMsg != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                otpSent = false
                                otpInput = ""
                                errorMsg = null
                            },
                            modifier = Modifier.testTag("change_mobile_button")
                        ) {
                            Text("Change Mobile Number")
                        }
                        TextButton(
                            enabled = resendSeconds == 0,
                            onClick = {
                                resendSeconds = 30
                                otpInput = "1234"
                            },
                            modifier = Modifier.testTag("resend_otp_button")
                        ) {
                            Text(
                                if (resendSeconds > 0) "Resend in ${resendSeconds}s" else "Resend OTP"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            if (otpInput.length == 4) {
                                onOtpVerified(mobileNumber)
                            } else {
                                errorMsg = "Enter the 4-digit OTP (e.g. 1234)"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("verify_otp_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Verify & Continue", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "By continuing, you agree to KaamSetu's",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = { legalDialogTitle = "Terms & Conditions" }) {
                        Text("Terms of Service", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { legalDialogTitle = "Privacy Policy" }) {
                        Text("Privacy Policy", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (legalDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            title = { Text(legalDialogTitle!!) },
            text = {
                Text(
                    "KaamSetu connects job seekers with verified employers across India. We never charge candidates any registration or placement fees. Your profile details are stored locally on your device in this prototype."
                )
            },
            confirmButton = {
                TextButton(onClick = { legalDialogTitle = null }) { Text("Close") }
            }
        )
    }
}

// SCREEN 05 – PROFILE SETUP (Also used for Edit Profile)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    initialProfile: UserProfile,
    isEditMode: Boolean = false,
    onBack: (() -> Unit)? = null,
    onSaveProfile: (UserProfile) -> Unit
) {
    var fullName by remember(initialProfile) { mutableStateOf(initialProfile.fullName.ifBlank { "Aarav Sharma" }) }
    var mobileNumber by remember(initialProfile) { mutableStateOf(initialProfile.mobileNumber.ifBlank { "9876543210" }) }
    var email by remember(initialProfile) { mutableStateOf(initialProfile.email.ifBlank { "aarav.sharma@example.in" }) }
    var gender by remember(initialProfile) { mutableStateOf(initialProfile.gender) }
    var dob by remember(initialProfile) { mutableStateOf(initialProfile.dateOfBirth.ifBlank { "14 Aug 2001" }) }
    var currentCity by remember(initialProfile) { mutableStateOf(initialProfile.currentCity.ifBlank { "Bengaluru" }) }
    var preferredLocation by remember(initialProfile) { mutableStateOf(initialProfile.preferredJobLocation.ifBlank { "Bengaluru" }) }
    var locality by remember(initialProfile) { mutableStateOf(initialProfile.locality.ifBlank { "Koramangala" }) }
    var qualification by remember(initialProfile) { mutableStateOf(initialProfile.highestQualification) }
    var experience by remember(initialProfile) { mutableStateOf(initialProfile.workExperience) }
    var skills by remember(initialProfile) { mutableStateOf(initialProfile.skills) }
    var customSkill by remember { mutableStateOf("") }
    var preferredCategory by remember(initialProfile) { mutableStateOf(initialProfile.preferredJobCategory) }
    var expectedSalary by remember(initialProfile) { mutableIntStateOf(initialProfile.expectedSalary) }

    var showDatePicker by remember { mutableStateOf(false) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var cityDropdownExpanded by remember { mutableStateOf(false) }

    val draftProfile = UserProfile(
        fullName = fullName,
        mobileNumber = mobileNumber,
        email = email,
        gender = gender,
        dateOfBirth = dob,
        currentCity = currentCity,
        preferredJobLocation = preferredLocation,
        locality = locality,
        highestQualification = qualification,
        workExperience = experience,
        skills = skills,
        preferredJobCategory = preferredCategory,
        expectedSalary = expectedSalary,
        photoUri = initialProfile.photoUri
    )
    val completion = draftProfile.completionPercentage()

    val suggestedSkills = listOf(
        "Communication", "MS Excel", "Customer Support", "Two-Wheeler",
        "Tally Prime", "Hindi & English", "Data Entry", "Field Sales", "Kotlin"
    )

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = if (isEditMode) "Edit Profile" else "Complete Your Profile",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Completion Progress Card
            Surface(
                color = PureWhite,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Profile Completion",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "$completion%",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { completion / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = BrandGreen,
                        trackColor = BrandGreenContainer
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Mobile Number (+91) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Text("Gender", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlueContainer,
                                selectedLabelColor = BrandBlue
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Filled.CalendarToday, contentDescription = "Pick Date")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp)
                )

                // Current City Dropdown
                ExposedDropdownMenuBox(
                    expanded = cityDropdownExpanded,
                    onExpandedChange = { cityDropdownExpanded = !cityDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = currentCity,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Current City") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = cityDropdownExpanded,
                        onDismissRequest = { cityDropdownExpanded = false }
                    ) {
                        JobSeedData.indianCities.filter { it != "All Cities" }.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city) },
                                onClick = {
                                    currentCity = city
                                    preferredLocation = city
                                    locality = JobSeedData.cityLocalities[city]?.firstOrNull() ?: ""
                                    cityDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = preferredLocation,
                        onValueChange = { preferredLocation = it },
                        label = { Text("Preferred Job City") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = locality,
                        onValueChange = { locality = it },
                        label = { Text("Locality") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Text("Highest Qualification", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Below 10th", "10th Pass", "12th Pass", "Diploma", "Graduate", "Post Graduate")
                        .forEach { qual ->
                            FilterChip(
                                selected = qualification == qual,
                                onClick = { qualification = qual },
                                label = { Text(qual) }
                            )
                        }
                }

                Text("Work Experience", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Fresher", "0-1 Year", "1-3 Years", "3-5 Years", "5+ Years")
                        .forEach { exp ->
                            FilterChip(
                                selected = experience == exp,
                                onClick = { experience = exp },
                                label = { Text(exp) }
                            )
                        }
                }

                // Preferred Job Category
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = preferredCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Preferred Job Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        JobSeedData.allCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    preferredCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Skills
                Text("Skills", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customSkill,
                        onValueChange = { customSkill = it },
                        placeholder = { Text("Add a skill (e.g. Tally, Bike)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            val trimmed = customSkill.trim()
                            if (trimmed.isNotEmpty() && !skills.contains(trimmed)) {
                                skills = skills + trimmed
                                customSkill = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add skill")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (suggestedSkills + skills).distinct().forEach { skill ->
                        val active = skills.contains(skill)
                        FilterChip(
                            selected = active,
                            onClick = {
                                skills = if (active) skills - skill else skills + skill
                            },
                            label = { Text(skill) },
                            trailingIcon = if (active) {
                                { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null
                        )
                    }
                }

                // Expected Salary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Expected Monthly Salary", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "₹${expectedSalary}/month",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = expectedSalary.toFloat(),
                    onValueChange = { expectedSalary = ((it / 1000).toInt() * 1000).coerceIn(8000, 60000) },
                    valueRange = 8000f..60000f
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSaveProfile(draftProfile) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_profile_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (isEditMode) "Save Changes" else "Save & Explore Jobs",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                        dob = fmt.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
