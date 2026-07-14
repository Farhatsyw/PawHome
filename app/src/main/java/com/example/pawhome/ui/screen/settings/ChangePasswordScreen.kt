package com.example.pawhome.ui.screen.settings

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.ui.theme.*
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChangePasswordViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _success = MutableStateFlow(false)
    val success: StateFlow<Boolean> = _success

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val user = auth.currentUser ?: throw Exception("Tidak login")
                val email = user.email ?: throw Exception("Email tidak ditemukan")

                // Re-authenticate first
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                user.reauthenticate(credential).await()

                // Change password
                user.updatePassword(newPassword).await()
                _success.value = true
            } catch (e: Exception) {
                _errorMessage.value = when {
                    e.message?.contains("password is invalid") == true ||
                    e.message?.contains("INVALID_LOGIN_CREDENTIALS") == true ->
                        "Password lama tidak sesuai"
                    e.message?.contains("weak-password") == true ->
                        "Password baru terlalu lemah (min. 6 karakter)"
                    else -> e.message ?: "Gagal mengganti password"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _errorMessage.value = null }
    fun clearSuccess() { _success.value = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    viewModel: ChangePasswordViewModel = viewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.success.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrentPw by remember { mutableStateOf(false) }
    var showNewPw by remember { mutableStateOf(false) }
    var showConfirmPw by remember { mutableStateOf(false) }

    val passwordsMatch = newPassword == confirmPassword || confirmPassword.isEmpty()
    val isFormValid = currentPassword.isNotBlank() && newPassword.length >= 6 &&
            confirmPassword == newPassword

    LaunchedEffect(success) {
        if (success) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ganti Password",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(GradientStart, DeepPurple)),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔒", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Buat password yang kuat untuk keamanan akun",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Password lama
                PasswordField(
                    label = "Password Saat Ini",
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    showPassword = showCurrentPw,
                    onToggleVisibility = { showCurrentPw = !showCurrentPw }
                )

                HorizontalDivider(color = BorderColor)

                // Password baru
                PasswordField(
                    label = "Password Baru",
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    showPassword = showNewPw,
                    onToggleVisibility = { showNewPw = !showNewPw },
                    supportingText = if (newPassword.isNotEmpty() && newPassword.length < 6)
                        "Minimal 6 karakter" else null,
                    isError = newPassword.isNotEmpty() && newPassword.length < 6
                )

                // Konfirmasi
                PasswordField(
                    label = "Konfirmasi Password Baru",
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    showPassword = showConfirmPw,
                    onToggleVisibility = { showConfirmPw = !showConfirmPw },
                    supportingText = if (!passwordsMatch) "Password tidak cocok" else null,
                    isError = !passwordsMatch
                )

                // Tips keamanan
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPurple)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                        Text(
                            "Tips: Gunakan kombinasi huruf besar, kecil, angka, dan simbol agar password lebih aman.",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = PrimaryPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit button
                Button(
                    onClick = { viewModel.changePassword(currentPassword, newPassword) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    enabled = !isLoading && isFormValid
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Lock, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Ganti Password",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.navigationBarsPadding())
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Error dialog
    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = {
                Text("Gagal", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(msg, fontFamily = PoppinsFontFamily, fontSize = 14.sp)
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = PrimaryPurple, fontFamily = PoppinsFontFamily)
                }
            }
        )
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showPassword: Boolean,
    onToggleVisibility: () -> Unit,
    supportingText: String? = null,
    isError: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            label,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = TextPrimary
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Masukkan $label", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(Icons.Default.Lock, null, tint = if (isError) DangerRed else PrimaryPurple)
            },
            trailingIcon = {
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        null,
                        tint = TextSecondary
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None
                                   else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(14.dp),
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) DangerRed else PrimaryPurple,
                unfocusedBorderColor = if (isError) DangerRed else BorderColor,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            singleLine = true
        )
        if (supportingText != null) {
            Text(
                supportingText,
                fontFamily = PoppinsFontFamily,
                fontSize = 11.sp,
                color = DangerRed
            )
        }
    }
}
