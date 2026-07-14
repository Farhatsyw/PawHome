package com.example.pawhome.ui.screen.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pawhome.R
import com.example.pawhome.ui.theme.*

@Composable
fun SplashScreen(
    onNavigateToWelcome: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    viewModel: SplashViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Background color animation: AccentRed -> CreamBase
    var targetBgColor by remember { mutableStateOf(AccentRed) }
    val bgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(1500, easing = LinearOutSlowInEasing),
        label = "bgColorAnim"
    )

    // Logo scale animation: 0f -> 1.0f (bouncy spring)
    var targetLogoScale by remember { mutableStateOf(0f) }
    val logoScaleAnim by animateFloatAsState(
        targetValue = targetLogoScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScaleAnim"
    )

    // Text Alpha animation
    var textAlpha by remember { mutableStateOf(0f) }
    val textAlphaAnim by animateFloatAsState(
        targetValue = textAlpha,
        animationSpec = tween(1000, delayMillis = 500),
        label = "textAlphaAnim"
    )

    LaunchedEffect(Unit) {
        targetBgColor = CreamBase
        targetLogoScale = 1.0f
        textAlpha = 1.0f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ripple")

    val ring1Scale by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2200, easing = EaseOutSine), RepeatMode.Restart),
        label = "r1s"
    )
    val ring1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2200, easing = EaseOutSine), RepeatMode.Restart),
        label = "r1a"
    )
    val ring2Scale by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2200, delayMillis = 700, easing = EaseOutSine), RepeatMode.Restart),
        label = "r2s"
    )
    val ring2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2200, delayMillis = 700, easing = EaseOutSine), RepeatMode.Restart),
        label = "r2a"
    )

    LaunchedEffect(uiState.destination) {
        when (uiState.destination) {
            "home"    -> onNavigateToHome()
            "admin"   -> onNavigateToAdmin()
            "welcome" -> onNavigateToWelcome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(logoScaleAnim)
        ) {
            // Circle ripple + gambar
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ring ripple 1
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .scale(ring1Scale)
                        .alpha(ring1Alpha)
                        .background(PeachSurface.copy(alpha = 0.6f), CircleShape)
                )
                // Ring ripple 2
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .scale(ring2Scale)
                        .alpha(ring2Alpha)
                        .background(PeachSurface.copy(alpha = 0.4f), CircleShape)
                )

                // Lingkaran solid neumorphic di tengah
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(R.drawable.login)
                            .crossfade(true)
                            .build(),
                        contentDescription = "PawHome splash illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(textAlphaAnim)
            ) {
                Text(
                    text = "PawHome",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Find your perfect companion",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 15.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
