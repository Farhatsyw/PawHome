package com.example.pawhome.ui.screen.myprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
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
import coil.compose.AsyncImage
import com.example.pawhome.data.model.AdoptionRequest
import com.example.pawhome.data.repository.AdoptionRepository
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.ui.theme.PoppinsFontFamily
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MyAdoptionsViewModel : ViewModel() {
    private val _adoptions = MutableStateFlow<List<AdoptionRequest>>(emptyList())
    val adoptions: StateFlow<List<AdoptionRequest>> = _adoptions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadAdoptions() }

    fun loadAdoptions() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = AuthRepository.getCurrentUser()
            _adoptions.value = if (user != null) {
                AdoptionRepository.getUserAdoptions(user.uid)
            } else {
                emptyList()
            }
            _isLoading.value = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAdoptionsScreen(
    onBack: () -> Unit,
    viewModel: MyAdoptionsViewModel = viewModel()
) {
    val adoptions by viewModel.adoptions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adopsi Saya", fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = PoppinsFontFamily) },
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
                adoptions.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🐾", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum ada pengajuan adopsi",
                            color = Color.Gray,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = PoppinsFontFamily
                        )
                        Text(
                            text = "Pengajuan adopsimu akan muncul di sini",
                            color = Color.LightGray,
                            fontSize = 12.sp,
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
                        items(adoptions) { req ->
                            AdoptionCard(req)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdoptionCard(req: AdoptionRequest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF3EEFC))
                ) {
                    if (req.petImageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = req.petImageUrl,
                            contentDescription = req.petName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Face,
                            contentDescription = null,
                            modifier = Modifier.align(Alignment.Center).size(30.dp),
                            tint = Color(0xFFCCCCCC)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = req.petName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF1E1B2E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = statusLabel(req.status),
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF8A8597)
                    )
                }
                StatusBadge(req.status)
            }

            if (req.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color(0xFFF9F6FF),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "💬 ${req.notes}",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF666666)
                    )
                }
            }

            if (req.status == "rejected") {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pengajuan ditolak. Kamu bisa mencoba mengajukan adopsi hewan lain.",
                    fontSize = 12.sp,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFFFF5E5E)
                )
            } else if (req.status == "approved") {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Selamat! Pengajuan adopsimu diterima 🎉",
                    fontSize = 12.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2ECC71)
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (bg, fg) = when (status) {
        "approved" -> Color(0xFF2ECC71).copy(alpha = 0.15f) to Color(0xFF2ECC71)
        "rejected" -> Color(0xFFFF5E5E).copy(alpha = 0.15f) to Color(0xFFFF5E5E)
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

private fun statusLabel(status: String): String = when (status) {
    "approved" -> "Pengajuan adopsimu telah disetujui 🎉"
    "rejected" -> "Pengajuan adopsimu ditolak"
    else -> "Menunggu persetujuan pemilik"
}
