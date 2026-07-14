package com.example.pawhome.ui.screen.profile

import com.example.pawhome.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _submittedCount = MutableStateFlow(0)
    val submittedCount: StateFlow<Int> = _submittedCount

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = AuthRepository.getCurrentUser()
            _currentUser.value = user
            _submittedCount.value = user?.let { PetRepository.getPetsByOwnerId(it.uid).size } ?: 0
            _isLoading.value = false
        }
    }

    fun logout() { AuthRepository.logout() }
}

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onBack: () -> Unit,
    onNavigateToMyAdoptions: () -> Unit = {},
    onNavigateToMyUploadedPets: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToChangePassword: () -> Unit = {},
    onNavigateToHelpCenter: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val submittedCount by viewModel.submittedCount.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Refresh profile automatically when the screen comes back into focus (ON_RESUME)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.loadProfile()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CreamBase)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // ── Header neumorphic dengan avatar center ────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphic(shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp), style = NeuStyle.CONVEX, elevation = 12.dp)
            ) {
                // Dekorasi lingkaran background
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-40).dp)
                        .background(PeachSurface.copy(alpha = 0.3f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-30).dp, y = 30.dp)
                        .background(AccentRedSoft.copy(alpha = 0.2f), CircleShape)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(bottom = 32.dp),
                ) {
                    // Back button — kiri atas
                    NeuIconButton(
                        onClick = onBack,
                        modifier = Modifier.padding(top = 8.dp, start = 12.dp),
                        elevation = 4.dp
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Avatar + nama + email — CENTER penuh
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar circle neumorphic
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!currentUser?.photoUrl.isNullOrEmpty()) {
                                AsyncImage(
                                    model = currentUser!!.photoUrl,
                                    contentDescription = "Profile photo",
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = currentUser?.name?.take(1)?.uppercase() ?: "U",
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentRed,
                                    fontFamily = PoppinsFontFamily,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = currentUser?.name ?: "Animal Lover",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = currentUser?.email ?: "",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentRed)
                }
            } else {
                // ── Stats row ─────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        iconRes = R.drawable.ic_paw,
                        value = "${currentUser?.adoptionCount ?: 0}",
                        label = "Adopsi",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMyAdoptions
                    )
                    StatCard(
                        iconRes = R.drawable.ic_upload,
                        value = "$submittedCount",
                        label = "Diunggah",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMyUploadedPets
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ── Menu items ────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel("Akun")
                    ProfileMenuItem(
                        icon = Icons.Default.Person,
                        label = "Edit Profil",
                        sublabel = "Perbarui info pribadi",
                        onClick = onNavigateToEditProfile
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Notifications,
                        label = "Notifikasi",
                        sublabel = "Atur notifikasi Anda",
                        onClick = onNavigateToNotifications
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Lock,
                        label = "Ubah Kata Sandi",
                        sublabel = "Kelola keamanan akun",
                        onClick = onNavigateToChangePassword
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    SectionLabel("Bantuan")
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        label = "Pusat Bantuan",
                        sublabel = "FAQ & cara penggunaan",
                        onClick = onNavigateToHelpCenter
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Info,
                        label = "Tentang PawHome",
                        sublabel = "Versi aplikasi 1.0.0",
                        onClick = onNavigateToAbout
                    )

                    // ── Admin Section ───────────────────────────────────────
                    // (dihapus — admin punya Admin Dashboard terpisah, lihat AdminDashboardScreen)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Logout button
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .neumorphic(shape = RoundedCornerShape(18.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
                            .clickable { viewModel.logout(); onLogout() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Logout,
                                    null,
                                    tint = AccentRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Keluar",
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = AccentRed
                                )
                                Text(
                                    "Keluar dari akun",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp,
                                    color = AccentRed.copy(alpha = 0.7f)
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                null,
                                tint = AccentRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.navigationBarsPadding())
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = TextSecondary,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun StatCard(
    iconRes: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .neumorphic(shape = RoundedCornerShape(16.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
            .clickable { onClick?.invoke() }
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 14.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = AccentRed
            )
            Text(
                text = value,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = label,
                fontFamily = PoppinsFontFamily,
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    sublabel: String,
    iconBgColor: Color = PeachSurface,
    iconTintColor: Color = AccentRed,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .neumorphic(shape = RoundedCornerShape(16.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
            .clickable { onClick?.invoke() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTintColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    sublabel,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
