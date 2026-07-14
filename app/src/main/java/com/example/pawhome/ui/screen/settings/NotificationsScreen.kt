package com.example.pawhome.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class NotificationSettings(
    val adoptionRequest: Boolean = true,
    val petLiked: Boolean = true,
    val adoptionAccepted: Boolean = true,
    val adoptionRejected: Boolean = true,
    val newDeviceLogin: Boolean = true,
    val communityChat: Boolean = true
)

class NotificationsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _settings = MutableStateFlow(NotificationSettings())
    val settings: StateFlow<NotificationSettings> = _settings

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    init { loadSettings() }

    private fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val uid = AuthRepository.currentUserId ?: return@launch
                val doc = db.collection("users").document(uid)
                    .collection("settings").document("notifications").get().await()
                if (doc.exists()) {
                    _settings.value = NotificationSettings(
                        adoptionRequest = doc.getBoolean("adoptionRequest") ?: true,
                        petLiked = doc.getBoolean("petLiked") ?: true,
                        adoptionAccepted = doc.getBoolean("adoptionAccepted") ?: true,
                        adoptionRejected = doc.getBoolean("adoptionRejected") ?: true,
                        newDeviceLogin = doc.getBoolean("newDeviceLogin") ?: true,
                        communityChat = doc.getBoolean("communityChat") ?: true
                    )
                }
            } catch (_: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSetting(update: NotificationSettings.() -> NotificationSettings) {
        _settings.value = _settings.value.update()
        saveSettings()
    }

    private fun saveSettings() {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val uid = AuthRepository.currentUserId ?: return@launch
                val s = _settings.value
                db.collection("users").document(uid)
                    .collection("settings").document("notifications")
                    .set(mapOf(
                        "adoptionRequest" to s.adoptionRequest,
                        "petLiked" to s.petLiked,
                        "adoptionAccepted" to s.adoptionAccepted,
                        "adoptionRejected" to s.adoptionRejected,
                        "newDeviceLogin" to s.newDeviceLogin,
                        "communityChat" to s.communityChat
                    )).await()
            } catch (_: Exception) {
            } finally {
                _isSaving.value = false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    viewModel: NotificationsViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Notifikasi",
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
                actions = {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .padding(end = 16.dp),
                            color = PrimaryPurple,
                            strokeWidth = 2.dp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryPurple)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Ilustrasi header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(GradientStart, DeepPurple)),
                            RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔔", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Atur notifikasi yang kamu inginkan",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Section: Adopsi
                    NotifSectionLabel("Adopsi")

                    NotifToggleCard(
                        icon = Icons.Default.Pets,
                        title = "Permintaan Adopsi",
                        subtitle = "Ada yang mengajukan adopsi untuk petmu",
                        checked = settings.adoptionRequest,
                        onCheckedChange = { viewModel.updateSetting { copy(adoptionRequest = it) } }
                    )

                    NotifToggleCard(
                        icon = Icons.Default.CheckCircle,
                        iconColor = SuccessGreen,
                        title = "Adopsi Diterima",
                        subtitle = "Pengajuan adopsimu disetujui pemilik",
                        checked = settings.adoptionAccepted,
                        onCheckedChange = { viewModel.updateSetting { copy(adoptionAccepted = it) } }
                    )

                    NotifToggleCard(
                        icon = Icons.Default.Cancel,
                        iconColor = DangerRed,
                        title = "Adopsi Ditolak",
                        subtitle = "Pengajuan adopsimu tidak disetujui",
                        checked = settings.adoptionRejected,
                        onCheckedChange = { viewModel.updateSetting { copy(adoptionRejected = it) } }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Section: Aktivitas
                    NotifSectionLabel("Aktivitas")

                    NotifToggleCard(
                        icon = Icons.Default.Favorite,
                        iconColor = Color(0xFFFF6B6B),
                        title = "Like pada Peliharaan",
                        subtitle = "Seseorang menyukai unggahan petmu",
                        checked = settings.petLiked,
                        onCheckedChange = { viewModel.updateSetting { copy(petLiked = it) } }
                    )

                    NotifToggleCard(
                        icon = Icons.Default.Chat,
                        iconColor = Color(0xFF4A90E2),
                        title = "Chat Komunitas",
                        subtitle = "Notifikasi pesan baru di chat komunitas",
                        checked = settings.communityChat,
                        onCheckedChange = { viewModel.updateSetting { copy(communityChat = it) } }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Section: Keamanan
                    NotifSectionLabel("Keamanan")

                    NotifToggleCard(
                        icon = Icons.Default.PhoneAndroid,
                        iconColor = WarningOrange,
                        title = "Login di Perangkat Baru",
                        subtitle = "Peringatkan jika akun login di HP berbeda",
                        checked = settings.newDeviceLogin,
                        onCheckedChange = { viewModel.updateSetting { copy(newDeviceLogin = it) } }
                    )

                    Spacer(modifier = Modifier.navigationBarsPadding())
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun NotifSectionLabel(text: String) {
    Text(
        text,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = TextSecondary,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun NotifToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconColor: Color = PrimaryPurple
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconColor.copy(alpha = 0.12f), androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    subtitle,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryPurple
                )
            )
        }
    }
}
