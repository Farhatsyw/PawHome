package com.example.pawhome.ui.screen.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*

@OptIn(UnstableApi::class)
@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // playerKey bertambah setiap kali app kembali dari background -> player & view dibuat ulang
    var playerKey by remember { mutableIntStateOf(0) }

    val exoPlayer = remember(playerKey) {
        ExoPlayer.Builder(context).build().also { player ->
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                false
            )
            player.volume = 0f
            val videoUri = "android.resource://${context.packageName}/raw/loginscreen".toUri()
            player.setMediaItem(MediaItem.fromUri(videoUri))
            player.repeatMode = Player.REPEAT_MODE_OFF
            player.playWhenReady = true
            player.prepare()
        }
    }

    DisposableEffect(playerKey) {
        onDispose { exoPlayer.release() }
    }

    var isFirstResume by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (isFirstResume) {
                        isFirstResume = false
                    } else {
                        // Kembali dari background → restart video dari awal dengan player baru
                        playerKey++
                    }
                }
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // ── Animations ────────────────────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "welcome")

    val floatY by infiniteTransition.animateFloat(
        initialValue = -10f, targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2500, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "float"
    )
    val cloudX1 by infiniteTransition.animateFloat(
        initialValue = -20f, targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "cloud1"
    )
    val cloudX2 by infiniteTransition.animateFloat(
        initialValue = 15f, targetValue = -15f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "cloud2"
    )
    val cloudY2 by infiniteTransition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(6000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "cloud2y"
    )

    val buttonAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800, delayMillis = 600, easing = FastOutSlowInEasing),
        label = "btnAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBase)
    ) {
        Box(modifier = Modifier.size(300.dp).offset(x = (-60 + cloudX1).dp, y = (-40).dp).background(PeachSurface.copy(alpha = 0.35f), CircleShape))
        Box(modifier = Modifier.size(220.dp).align(Alignment.TopEnd).offset(x = (50 + cloudX2).dp, y = (80 + cloudY2).dp).background(AccentRedSoft.copy(alpha = 0.40f), CircleShape))
        Box(modifier = Modifier.size(160.dp).align(Alignment.CenterStart).offset(x = (-80 + cloudX1 * 0.5f).dp, y = (40).dp).background(PeachSurface.copy(alpha = 0.30f), CircleShape))
        Box(modifier = Modifier.size(120.dp).align(Alignment.BottomEnd).offset(x = (30 + cloudX2 * 0.7f).dp, y = (-60 + cloudY2).dp).background(AccentRedSoft.copy(alpha = 0.25f), CircleShape))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(72.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("🐾", fontSize = 30.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .offset(y = floatY.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    AccentRedSoft.copy(alpha = 0.40f),
                                    CreamBase.copy(alpha = 0.1f)
                                )
                            ),
                            CircleShape
                        )
                )

                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 20.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 10.dp)
                        .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                )

                key(playerKey) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                setKeepContentOnPlayerReset(true)
                                setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                                layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        modifier = Modifier
                            .size(220.dp)
                            .clip(CircleShape)
                            .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 6.dp)
                    )
                }

                Box(modifier = Modifier.size(12.dp).align(Alignment.TopStart).offset(x = 36.dp, y = 18.dp).background(AccentRed, CircleShape))
                Box(modifier = Modifier.size(8.dp).align(Alignment.TopEnd).offset(x = (-36).dp, y = 28.dp).background(ShadowDark, CircleShape))
                Box(modifier = Modifier.size(10.dp).align(Alignment.BottomStart).offset(x = 28.dp, y = (-16).dp).background(AccentRedSoft, CircleShape))
                Box(modifier = Modifier.size(7.dp).align(Alignment.BottomEnd).offset(x = (-28).dp, y = (-20).dp).background(PeachSurface, CircleShape))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Find a New ",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.5).sp
                )
                Row {
                    Text(
                        text = "Pet For",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        color = AccentRed,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = " You",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Discover a warm environment with wonderful companions waiting for a home.",
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(width = 24.dp, height = 8.dp).background(AccentRed, CircleShape))
                Box(modifier = Modifier.size(8.dp).background(ShadowDark, CircleShape))
                Box(modifier = Modifier.size(8.dp).background(ShadowDark, CircleShape))
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth().alpha(buttonAlpha),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NeuSecondaryButton(
                    text = "Sign Up",
                    onClick = onNavigateToRegister,
                    modifier = Modifier.weight(1f).height(54.dp)
                )

                NeuPrimaryButton(
                    text = "Login",
                    onClick = onNavigateToLogin,
                    modifier = Modifier.weight(1f).height(54.dp)
                )
            }
        }
    }
}