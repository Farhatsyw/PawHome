package com.example.pawhome.ui.screen.myprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.pawhome.data.model.AdoptionRequest
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AdoptionRepository
import com.example.pawhome.data.repository.UserRepository
import com.example.pawhome.ui.theme.DangerRed
import com.example.pawhome.ui.theme.PoppinsFontFamily
import com.example.pawhome.ui.theme.PrimaryPurple
import com.example.pawhome.ui.theme.SuccessGreen
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.gestures.gestures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PetApplicantsViewModel : ViewModel() {
    private val _applicants = MutableStateFlow<List<AdoptionRequest>>(emptyList())
    val applicants: StateFlow<List<AdoptionRequest>> = _applicants

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadApplicants(petId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _applicants.value = AdoptionRepository.getAdoptionsForPet(petId)
            _isLoading.value = false
        }
    }

    fun updateStatus(petId: String, requestId: String, userId: String, status: String) {
        viewModelScope.launch {
            val res = AdoptionRepository.updateAdoptionStatus(requestId, status, if (status == "approved") petId else "")
            if (res.isSuccess) {
                if (status == "approved") {
                    UserRepository.incrementAdoptionCount(userId)
                }
                loadApplicants(petId)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetApplicantsScreen(
    petId: String,
    petName: String,
    onBack: () -> Unit,
    viewModel: PetApplicantsViewModel = viewModel()
) {
    val applicants by viewModel.applicants.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(petId) { viewModel.loadApplicants(petId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Pelamar Adopsi", fontWeight = FontWeight.Bold, fontSize = 18.sp, fontFamily = PoppinsFontFamily)
                        if (petName.isNotEmpty()) {
                            Text(petName, fontSize = 12.sp, fontFamily = PoppinsFontFamily, color = Color.Gray)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.align(Alignment.Center))
                }
                applicants.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📋", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum ada yang mengajukan adopsi",
                            color = Color.Gray,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = PoppinsFontFamily
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(applicants) { req ->
                            ApplicantCard(
                                req = req,
                                onApprove = { viewModel.updateStatus(petId, req.id, req.userId, "approved") },
                                onReject = { viewModel.updateStatus(petId, req.id, req.userId, "rejected") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicantCard(
    req: AdoptionRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    var userProfile by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(req.userId) {
        userProfile = UserRepository.getUser(req.userId)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            // Header: foto profil pelamar + nama + telepon + status
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (userProfile?.photoUrl?.isNotEmpty() == true) {
                    AsyncImage(
                        model = userProfile!!.photoUrl,
                        contentDescription = req.userName,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, PrimaryPurple, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3EEFC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = req.userName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF1E1B2E)
                    )
                    Text(
                        text = "📞 ${req.phone}",
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF8A8597)
                    )
                    userProfile?.bio?.takeIf { it.isNotEmpty() }?.let { bio ->
                        Text(
                            text = bio,
                            fontSize = 11.sp,
                            fontFamily = PoppinsFontFamily,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                }
                StatusBadgeApplicant(req.status)
            }

            // Alamat teks
            if (req.address.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "📍 ${req.address}",
                    fontSize = 12.sp,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFF8A8597)
                )
            }

            // Peta lokasi rumah pelamar (non-interactive)
            if (req.latitude != 0.0 && req.longitude != 0.0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "🏠 Lokasi Rumah Pelamar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFF1E1B2E)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF3F3F3))
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            MapView(ctx).apply {
                                getMapboxMap().apply {
                                    loadStyleUri(Style.MAPBOX_STREETS)
                                    setCamera(
                                        CameraOptions.Builder()
                                            .center(Point.fromLngLat(req.longitude, req.latitude))
                                            .zoom(15.0)
                                            .build()
                                    )
                                }
                                gestures.doubleTapToZoomInEnabled = false
                                gestures.pinchToZoomEnabled = false
                                gestures.pitchEnabled = false
                                gestures.scrollEnabled = false
                                gestures.rotateEnabled = false
                            }
                        },
                        update = {}
                    )
                    // Pin di tengah peta
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Lokasi pelamar",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-18).dp)
                            .size(36.dp),
                        tint = PrimaryPurple
                    )
                }
            }

            // Alasan adopsi
            if (req.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFF9F6FF),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "💬 Alasan: ${req.notes}",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF666666)
                    )
                }
            }

            // Tombol Terima / Tolak (hanya untuk status pending)
            if (req.status == "pending") {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(4.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Terima", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, fontFamily = PoppinsFontFamily)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, DangerRed)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tolak", color = DangerRed, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, fontFamily = PoppinsFontFamily)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgeApplicant(status: String) {
    val (bg, fg) = when (status) {
        "approved" -> SuccessGreen.copy(alpha = 0.15f) to SuccessGreen
        "rejected" -> DangerRed.copy(alpha = 0.15f) to DangerRed
        else -> PrimaryPurple.copy(alpha = 0.15f) to PrimaryPurple
    }
    val label = when (status) {
        "approved" -> "DISETUJUI"
        "rejected" -> "DITOLAK"
        else -> "MENUNGGU"
    }
    Surface(color = bg, shape = RoundedCornerShape(10.dp)) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily,
            color = fg
        )
    }
}
