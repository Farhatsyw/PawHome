package com.example.pawhome.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pawhome.R
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onBack: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var googleError by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            if (uiState.isAdmin) onNavigateToAdmin() else onNavigateToHome()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CreamBase)) {
        // Neumorphic convex header shape
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .neumorphic(shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp), style = NeuStyle.CONVEX, elevation = 12.dp)
        )

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // Back button
            Row(modifier = Modifier.fillMaxWidth().padding(top = 48.dp, start = 8.dp).zIndex(1f)) {
                NeuIconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Gambar + Card dalam satu Box, gambar overlap di atas card ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Card login — neumorphic convex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp)
                        .zIndex(0f)
                        .neumorphic(shape = RoundedCornerShape(28.dp), style = NeuStyle.CONVEX, elevation = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(modifier = Modifier.padding(28.dp)) {

                        // Ruang kosong untuk gambar yang overlap
                        Spacer(modifier = Modifier.height(80.dp))

                        Text(
                            "Welcome Back!",
                            fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp, color = TextPrimary, letterSpacing = (-0.5).sp
                        )
                        Text(
                            "Sign in to your PawHome account",
                            fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        NeuTextField(
                            value = uiState.email,
                            onValueChange = viewModel::onEmailChange,
                            label = "Email",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        NeuTextField(
                            value = uiState.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = "Password",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSecondary) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        null, tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                        )

                        uiState.error?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(it, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = AccentRed)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        NeuPrimaryButton(
                            text = "Login",
                            onClick = { viewModel.login() },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = ShadowDark)
                            Text("  atau  ", fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = TextSecondary)
                            HorizontalDivider(modifier = Modifier.weight(1f), color = ShadowDark)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        NeuSecondaryButton(
                            text = "Masuk dengan Google",
                            onClick = {
                                coroutineScope.launch {
                                    isGoogleLoading = true
                                    googleError = null
                                    val credential = getGoogleAuthCredential(context)
                                    if (credential != null) {
                                        viewModel.loginWithGoogle(credential)
                                    } else {
                                        googleError = "Login dengan Google dibatalkan atau gagal"
                                    }
                                    isGoogleLoading = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            enabled = !isGoogleLoading && !uiState.isLoading
                        )

                        googleError?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(it, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = AccentRed)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text("Don't have an account? ", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextSecondary)
                            Text(
                                "Sign Up",
                                fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp, color = AccentRed,
                                modifier = Modifier.clickable { onNavigateToRegister() }
                            )
                        }
                    }
                }

                // ── Gambar nempel di atas card, selebar card, diam ────────
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(R.drawable.login)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Pet illustration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .zIndex(1f)
                        .align(Alignment.TopCenter)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
