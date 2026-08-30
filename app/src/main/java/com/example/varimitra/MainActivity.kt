package com.example.varimitra

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.varimitra.ui.components.EmergencySosIcon
import com.example.varimitra.ui.components.FoodCutleryIcon
import com.example.varimitra.ui.components.HomeNavIcon
import com.example.varimitra.ui.components.InfoNavIcon
import com.example.varimitra.ui.components.MedicineIcon
import com.example.varimitra.ui.components.MicrophoneIcon
import com.example.varimitra.ui.components.RoutesNavIcon
import com.example.varimitra.ui.components.StayNearbyIcon
import com.example.varimitra.ui.components.WaterBottleIcon
import com.example.varimitra.ui.components.WomenSafetyIcon

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                VariMitraApp()
            }
        }
    }
}

enum class NavTab {
    HOME,
    ROUTES,
    INFO,
    PROFILE
}

enum class UserRole {
    VOLUNTEER,
    FAMILY_USER,
    GUEST
}

enum class OnboardingState {
    LANGUAGE_SELECTION,
    ROLE_SELECTION,
    AUTH,
    MAIN_APP
}

@Composable
fun VariMitraApp() {
    val context = LocalContext.current
    val voiceViewModel: VoiceViewModel = viewModel()

    val savedLang = remember { LanguageManager.getSavedLanguage(context) }
    var currentLanguage by remember { mutableStateOf(savedLang ?: "en") }
    val isOnboardingCompleted = remember { LanguageManager.isOnboardingCompleted(context) }

    var onboardingState by remember {
        mutableStateOf(
            if (!isOnboardingCompleted) OnboardingState.LANGUAGE_SELECTION else OnboardingState.MAIN_APP
        )
    }

    var selectedAuthRole by remember { mutableStateOf<UserRole?>(null) }
    var currentRole by remember {
        mutableStateOf(
            when (LanguageManager.getSavedRole(context)) {
                "VOLUNTEER" -> UserRole.VOLUNTEER
                "FAMILY_USER" -> UserRole.FAMILY_USER
                else -> UserRole.GUEST
            }
        )
    }
    var isLoggedIn by remember { mutableStateOf(LanguageManager.isLoggedIn(context)) }

    var selectedFacility by remember { mutableStateOf<FacilityType?>(null) }
    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    var showVoiceOverlay by remember { mutableStateOf(false) }

    val voiceState by voiceViewModel.voiceState
    val recognizedSentence by voiceViewModel.recognizedText

    // Collect Qwen LLM actions dispatched from VoiceViewModel
    LaunchedEffect(Unit) {
        voiceViewModel.actionFlow.collect { action ->
            showVoiceOverlay = false
            when (action) {
                is AppAction.WaterNearby -> selectedFacility = FacilityType.WATER
                is AppAction.FoodNearby -> selectedFacility = FacilityType.FOOD
                is AppAction.MedicineNearby -> selectedFacility = FacilityType.MEDICINE
                is AppAction.WomenSafetyNearby -> selectedFacility = FacilityType.WOMEN_SAFETY
                is AppAction.StayNearby -> selectedFacility = FacilityType.STAY_NEARBY
                is AppAction.EmergencyHelp -> selectedFacility = FacilityType.EMERGENCY_SOS
                is AppAction.Routes -> currentTab = NavTab.ROUTES
                is AppAction.Info, is AppAction.Help -> currentTab = NavTab.INFO
                is AppAction.Unknown -> {
                    Toast.makeText(context, "Voice query: ${action.rawText}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Handle system back button
    BackHandler(enabled = selectedFacility != null || currentTab != NavTab.HOME || showVoiceOverlay || onboardingState != OnboardingState.MAIN_APP) {
        when {
            showVoiceOverlay -> {
                showVoiceOverlay = false
                voiceViewModel.stopListening()
            }
            selectedFacility != null -> selectedFacility = null
            currentTab != NavTab.HOME -> currentTab = NavTab.HOME
            onboardingState == OnboardingState.AUTH -> onboardingState = OnboardingState.ROLE_SELECTION
            onboardingState == OnboardingState.ROLE_SELECTION -> onboardingState = OnboardingState.LANGUAGE_SELECTION
        }
    }

    // ONBOARDING & MAIN FLOW SWITCHING
    when (onboardingState) {
        OnboardingState.LANGUAGE_SELECTION -> {
            LanguageSelectionScreen(
                onLanguageSelected = { lang ->
                    currentLanguage = lang
                    LanguageManager.saveLanguage(context, lang)
                    onboardingState = OnboardingState.ROLE_SELECTION
                }
            )
        }

        OnboardingState.ROLE_SELECTION -> {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    selectedAuthRole = role
                    onboardingState = OnboardingState.AUTH
                },
                onGuestSelected = {
                    currentRole = UserRole.GUEST
                    isLoggedIn = false
                    LanguageManager.saveRole(context, "GUEST")
                    LanguageManager.setOnboardingCompleted(context, true)
                    onboardingState = OnboardingState.MAIN_APP
                }
            )
        }

        OnboardingState.AUTH -> {
            AuthScreen(
                role = selectedAuthRole ?: UserRole.FAMILY_USER,
                onBack = { onboardingState = OnboardingState.ROLE_SELECTION },
                onLoginSuccess = {
                    currentRole = selectedAuthRole ?: UserRole.FAMILY_USER
                    isLoggedIn = true
                    LanguageManager.saveRole(context, currentRole.name)
                    LanguageManager.setLoggedIn(context, true)
                    LanguageManager.setOnboardingCompleted(context, true)
                    onboardingState = OnboardingState.MAIN_APP
                }
            )
        }

        OnboardingState.MAIN_APP -> {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF1F5F9))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when {
                            selectedFacility != null -> {
                                NearbyFacilitiesScreen(
                                    type = selectedFacility!!,
                                    onBack = { selectedFacility = null }
                                )
                            }

                            currentTab == NavTab.ROUTES -> {
                                RoutesScreen(
                                    onRouteSelected = { route ->
                                        selectedFacility = FacilityType.WATER
                                    }
                                )
                            }

                            currentTab == NavTab.INFO -> {
                                InfoScreen()
                            }

                            currentTab == NavTab.PROFILE -> {
                                ProfileScreen(
                                    currentRole = currentRole,
                                    isLoggedIn = isLoggedIn,
                                    currentLanguage = currentLanguage,
                                    onOpenLanguageSelection = {
                                        onboardingState = OnboardingState.LANGUAGE_SELECTION
                                    },
                                    onOpenAuth = { role ->
                                        selectedAuthRole = role
                                        onboardingState = OnboardingState.AUTH
                                    },
                                    onLogout = {
                                        isLoggedIn = false
                                        currentRole = UserRole.GUEST
                                        LanguageManager.setLoggedIn(context, false)
                                        LanguageManager.saveRole(context, "GUEST")
                                        LanguageManager.setOnboardingCompleted(context, false)
                                        onboardingState = OnboardingState.LANGUAGE_SELECTION
                                    }
                                )
                            }

                            else -> {
                                SeniorAidHomeScreen(
                                    voiceState = voiceState,
                                    recognizedSentence = recognizedSentence,
                                    onMicClick = {
                                        showVoiceOverlay = true
                                    },
                                    onFacilityClick = { facility -> selectedFacility = facility }
                                )
                            }
                        }
                    }

                    // Bottom Navigation Bar
                    SeniorAidBottomBar(
                        currentTab = currentTab,
                        onTabSelected = { tab ->
                            selectedFacility = null
                            currentTab = tab
                        }
                    )
                }

                // Voice Listening Overlay Modal
                if (showVoiceOverlay) {
                    VoiceListeningOverlay(
                        language = currentLanguage,
                        voiceViewModel = voiceViewModel,
                        onDismiss = {
                            showVoiceOverlay = false
                            voiceViewModel.stopListening()
                        },
                        onActionDispatched = { action ->
                            showVoiceOverlay = false
                        }
                    )
                }
            }
        }
    }
}

// ============================================================
// SENIOR AID HOME SCREEN
// ============================================================

@Composable
fun SeniorAidHomeScreen(
    voiceState: VoiceState,
    recognizedSentence: String?,
    onMicClick: () -> Unit,
    onFacilityClick: (FacilityType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 1. "SENIOR AID" title at top
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.senior_aid),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF0F172A),
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. LARGE circular microphone button
        GlowMicrophoneButton(
            isListening = voiceState == VoiceState.LISTENING,
            onClick = onMicClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Text below microphone
        Text(
            text = when (voiceState) {
                VoiceState.LISTENING -> stringResource(R.string.listening)
                VoiceState.PROCESSING -> "Processing Qwen LLM..."
                VoiceState.RESULT -> recognizedSentence ?: stringResource(R.string.tap_and_speak)
                else -> stringResource(R.string.tap_and_speak)
            },
            fontSize = 19.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF0F172A),
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.tap_and_speak_sub),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0056C6),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Six facility cards arranged EXACTLY as: 2 COLUMNS × 3 ROWS

        // ROW 1: 1 WOMEN SAFETY | 2 WATER AVAILABILITY
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCard(
                number = "1",
                title = stringResource(R.string.women_safety),
                subtitle = stringResource(R.string.women_safety_mr),
                backgroundColor = Color(0xFFF052B5),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.WOMEN_SAFETY) },
                icon = { WomenSafetyIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )

            ActionCard(
                number = "2",
                title = stringResource(R.string.water_availability),
                subtitle = stringResource(R.string.water_availability_mr),
                backgroundColor = Color(0xFF38A0FE),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.WATER) },
                icon = { WaterBottleIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ROW 2: 3 FOOD | 5 MEDICINE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCard(
                number = "3",
                title = stringResource(R.string.food),
                subtitle = stringResource(R.string.food_mr),
                backgroundColor = Color(0xFFFF9600),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.FOOD) },
                icon = { FoodCutleryIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )

            ActionCard(
                number = "5",
                title = stringResource(R.string.medicine),
                subtitle = stringResource(R.string.medicine_mr),
                backgroundColor = Color(0xFF28C7A6),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.MEDICINE) },
                icon = { MedicineIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ROW 3: 6 EMERGENCY SOS | 7 STAY NEARBY
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCard(
                number = "6",
                title = stringResource(R.string.emergency_sos),
                subtitle = stringResource(R.string.emergency_sos_mr),
                backgroundColor = Color(0xFFFF3B30),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.EMERGENCY_SOS) },
                icon = { EmergencySosIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )

            ActionCard(
                number = "7",
                title = stringResource(R.string.stay_nearby),
                subtitle = stringResource(R.string.stay_nearby_mr),
                backgroundColor = Color(0xFFFFBF00),
                modifier = Modifier.weight(1f),
                onClick = { onFacilityClick(FacilityType.STAY_NEARBY) },
                icon = { StayNearbyIcon(modifier = Modifier.size(44.dp), color = Color.Black) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ============================================================
// GLOW MICROPHONE BUTTON
// ============================================================

@Composable
fun GlowMicrophoneButton(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "GlowAnimation")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size(136.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = (size.width / 2f) * pulseScale

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00C8FF).copy(alpha = if (isListening) 0.65f else 0.45f),
                        Color(0xFF0072FF).copy(alpha = 0.2f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerRadius
                ),
                radius = outerRadius
            )

            drawCircle(
                color = Color(0xFF00C8FF),
                radius = size.width * 0.42f,
                style = Stroke(width = 3.5.dp.toPx())
            )

            drawCircle(
                color = Color(0xFF0056C6),
                radius = size.width * 0.38f,
                style = Stroke(width = 4.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.5.dp, Color(0xFFE2E8F0), CircleShape)
                .shadow(elevation = 4.dp, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            MicrophoneIcon(
                modifier = Modifier.size(48.dp),
                color = Color(0xFF0056C6),
                strokeWidth = 3.dp
            )
        }
    }
}

// ============================================================
// ACTION CARD COMPONENT (2 Columns Layout)
// ============================================================

@Composable
fun ActionCard(
    number: String,
    title: String,
    subtitle: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .height(138.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {

            // Number in top-left
            Text(
                text = number,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color.Black,
                modifier = Modifier.align(Alignment.TopStart)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )

                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}

// ============================================================
// SENIOR AID BOTTOM NAVIGATION BAR
// ============================================================

@Composable
fun SeniorAidBottomBar(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 1.dp, color = Color(0xFFE2E8F0))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        BottomNavItem(
            label = stringResource(R.string.nav_home),
            isSelected = currentTab == NavTab.HOME,
            onClick = { onTabSelected(NavTab.HOME) },
            icon = { color -> HomeNavIcon(modifier = Modifier.size(24.dp), color = color) }
        )

        BottomNavItem(
            label = stringResource(R.string.nav_routes),
            isSelected = currentTab == NavTab.ROUTES,
            onClick = { onTabSelected(NavTab.ROUTES) },
            icon = { color -> RoutesNavIcon(modifier = Modifier.size(24.dp), color = color) }
        )

        BottomNavItem(
            label = stringResource(R.string.nav_info),
            isSelected = currentTab == NavTab.INFO,
            onClick = { onTabSelected(NavTab.INFO) },
            icon = { color -> InfoNavIcon(modifier = Modifier.size(24.dp), color = color) }
        )

        BottomNavItem(
            label = stringResource(R.string.nav_profile),
            isSelected = currentTab == NavTab.PROFILE,
            onClick = { onTabSelected(NavTab.PROFILE) },
            icon = { color -> Text(text = "👤", fontSize = 20.sp) }
        )
    }
}

@Composable
fun BottomNavItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val activeColor = Color(0xFF0056C6)
    val inactiveColor = Color(0xFF64748B)
    val currentColor = if (isSelected) activeColor else inactiveColor

    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .background(
                    if (isSelected) activeColor else Color.Transparent,
                    RoundedCornerShape(2.dp)
                )
        )

        Spacer(modifier = Modifier.height(4.dp))

        icon(currentColor)

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            color = currentColor
        )
    }
}
