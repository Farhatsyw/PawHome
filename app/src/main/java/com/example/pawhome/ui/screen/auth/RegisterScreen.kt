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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var googleError by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onNavigateToHome()
    }

    Box(modifier = Modifier.fillMaxSize().background(CreamBase)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .neumorphic(shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp), style = NeuStyle.CONVEX, elevation = 12.dp)
        )

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp, start = 8.dp).zIndex(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeuIconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Buat Akun",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    .neumorphic(shape = RoundedCornerShape(28.dp), style = NeuStyle.CONVEX, elevation = 10.dp)
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    Text("Daftar ke PawHome", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextPrimary, letterSpacing = (-0.5).sp)
                    Text("Isi data berikut untuk membuat akun", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextSecondary)

                    Spacer(Modifier.height(20.dp))

                    NeuTextField(
                        value = uiState.name, onValueChange = viewModel::onNameChange,
                        label = "Nama Lengkap",
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSecondary) }
                    )
                    Spacer(Modifier.height(12.dp))

                    NeuTextField(
                        value = uiState.email, onValueChange = viewModel::onEmailChange,
                        label = "Email",
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Spacer(Modifier.height(12.dp))

                    NeuTextField(
                        value = uiState.password, onValueChange = viewModel::onPasswordChange,
                        label = "Password",
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = TextSecondary)
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    )
                    Spacer(Modifier.height(12.dp))

                    NeuTextField(
                        value = uiState.confirmPassword, onValueChange = viewModel::onConfirmPasswordChange,
                        label = "Konfirmasi Password",
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { showConfirm = !showConfirm }) {
                                Icon(if (showConfirm) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = TextSecondary)
                            }
                        },
                        visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    uiState.error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = AccentRed)
                    }

                    Spacer(Modifier.height(24.dp))

                    NeuPrimaryButton(
                        text = "Daftar",
                        onClick = { viewModel.register() },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        enabled = !uiState.isLoading
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ShadowDark)
                        Text("  atau  ", fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = TextSecondary)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ShadowDark)
                    }

                    Spacer(Modifier.height(16.dp))

                    NeuSecondaryButton(
                        text = "Daftar dengan Google",
                        onClick = {
                            coroutineScope.launch {
                                isGoogleLoading = true
                                googleError = null
                                val credential = getGoogleAuthCredential(context)
                                if (credential != null) {
                                    viewModel.registerWithGoogle(credential)
                                } else {
                                    googleError = "Daftar dengan Google dibatalkan atau gagal"
                                }
                                isGoogleLoading = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        enabled = !isGoogleLoading && !uiState.isLoading
                    )

                    googleError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = AccentRed)
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text("Sudah punya akun? ", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextSecondary)
                        Text("Masuk", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                            color = AccentRed, modifier = Modifier.clickable { onNavigateToLogin() })
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
