package com.example.pawhome.ui.screen.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.util.CloudinaryHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EditProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadUser()
    }

    fun loadUser() {
        viewModelScope.launch {
            _user.value = AuthRepository.getCurrentUser()
        }
    }

    fun saveProfile(
        name: String,
        email: String,
        phone: String,
        address: String,
        bio: String,
        photoUri: Uri?,
        context: android.content.Context
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
                var photoUrl = _user.value?.photoUrl ?: ""

                // Upload photo via Cloudinary if new one selected
                if (photoUri != null) {
                    val uploaded = CloudinaryHelper.uploadImage(photoUri, context, filenamePrefix = "profile_")
                        ?: throw Exception("Gagal upload foto ke Cloudinary")
                    photoUrl = uploaded
                }

                val updates = mapOf(
                    "name" to name,
                    "email" to email,
                    "phone" to phone,
                    "address" to address,
                    "bio" to bio.take(100),
                    "photoUrl" to photoUrl
                )
                db.collection("users").document(uid)
                    .set(updates, SetOptions.merge())
                    .await()

                // Update display name in Firebase Auth
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                auth.currentUser?.updateProfile(profileUpdates)?.await()

                // Refresh local cache
                AuthRepository.refreshCurrentUser()

                _saveSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal menyimpan profil"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _errorMessage.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val user by viewModel.user.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(user) {
        user?.let {
            name = it.name
            email = it.email
            phone = it.phone
            address = it.address
            bio = it.bio
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) onBack()
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> selectedPhotoUri = uri }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Profile",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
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
            // Header gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(GradientStart, DeepPurple)
                        ),
                        RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Avatar container
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Real Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape)
                                .clickable { photoPicker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedPhotoUri != null) {
                                AsyncImage(
                                    model = selectedPhotoUri,
                                    contentDescription = "Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else if (user?.photoUrl?.isNotEmpty() == true) {
                                AsyncImage(
                                    model = user?.photoUrl,
                                    contentDescription = "Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (name.firstOrNull()?.uppercase() ?: "U"),
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryPurple,
                                        fontFamily = PoppinsFontFamily
                                    )
                                }
                            }
                        }

                        // Camera icon overlay outside the clipped Avatar Box
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-4).dp, y = (-4).dp)
                                .size(30.dp)
                                .background(PrimaryPurple, CircleShape)
                                .border(2.dp, Color.White, CircleShape)
                                .clickable { photoPicker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tap foto untuk mengubah",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Name field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Nama Lengkap",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Masukkan nama lengkap", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Person, null, tint = PrimaryPurple)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                // Email field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Email",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Masukkan email (opsional)", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Email, null, tint = PrimaryPurple)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                 // Phone field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "No. Telepon *",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { char -> char.isDigit() } },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Contoh: 081234567890", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, null, tint = PrimaryPurple)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                // Address field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Alamat Rumah Lengkap *",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Masukkan alamat lengkap Anda", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, null, tint = PrimaryPurple)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        minLines = 2,
                        maxLines = 3
                    )
                }

                // Bio field (maks 100 karakter)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Bio",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            "${bio.length}/100",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = if (bio.length >= 100) DangerRed else TextSecondary
                        )
                    }
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 100) bio = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Ceritakan sedikit tentang dirimu", fontFamily = PoppinsFontFamily, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, null, tint = PrimaryPurple)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        minLines = 2,
                        maxLines = 4
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save button
                var validationError by remember { mutableStateOf<String?>(null) }
                Button(
                    onClick = {
                        if (phone.length < 10) {
                            validationError = "Nomor telepon minimal harus 10 digit angka."
                        } else if (address.isBlank()) {
                            validationError = "Alamat rumah lengkap wajib diisi."
                        } else {
                            viewModel.saveProfile(name, email, phone, address, bio, selectedPhotoUri, context)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    enabled = !isLoading && name.isNotBlank()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Simpan Perubahan",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }

                // Show local validation error in a dialog
                validationError?.let { err ->
                    AlertDialog(
                        onDismissRequest = { validationError = null },
                        title = { Text("Formulir Tidak Valid", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold) },
                        text = { Text(err, fontFamily = PoppinsFontFamily, fontSize = 14.sp) },
                        confirmButton = {
                            TextButton(onClick = { validationError = null }) {
                                Text("OK", color = PrimaryPurple, fontFamily = PoppinsFontFamily)
                            }
                        }
                    )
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
                Text("Gagal Menyimpan", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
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