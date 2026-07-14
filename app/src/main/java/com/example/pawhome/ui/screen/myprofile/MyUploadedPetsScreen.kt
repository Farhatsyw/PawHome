package com.example.pawhome.ui.screen.myprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.People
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
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.theme.DangerRed
import com.example.pawhome.ui.theme.PoppinsFontFamily
import com.example.pawhome.ui.theme.PrimaryPurple
import com.example.pawhome.ui.theme.SuccessGreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MyUploadedPetsViewModel : ViewModel() {
    private val _pets = MutableStateFlow<List<Pet>>(emptyList())
    val pets: StateFlow<List<Pet>> = _pets

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadPets() }

    fun loadPets() {
        viewModelScope.launch {
            _isLoading.value = true
            val user = AuthRepository.getCurrentUser()
            _pets.value = if (user != null) {
                PetRepository.getPetsByOwnerId(user.uid)
            } else {
                emptyList()
            }
            _isLoading.value = false
        }
    }

    fun deletePet(petId: String) {
        viewModelScope.launch {
            val res = PetRepository.deletePet(petId)
            if (res.isSuccess) {
                loadPets()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyUploadedPetsScreen(
    onBack: () -> Unit,
    onEditPet: (String) -> Unit,
    onViewApplicants: (String, String) -> Unit = { _, _ -> },
    viewModel: MyUploadedPetsViewModel = viewModel()
) {
    val pets by viewModel.pets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var petToDelete by remember { mutableStateOf<Pet?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Uploaded Pets", fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = PoppinsFontFamily) },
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
                pets.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📤", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum ada hewan yang diupload",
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
                        items(pets) { pet ->
                            UploadedPetCard(
                                pet = pet,
                                onEdit = { onEditPet(pet.id) },
                                onDelete = { petToDelete = pet },
                                onViewApplicants = { onViewApplicants(pet.id, pet.name) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Konfirmasi hapus
    petToDelete?.let { pet ->
        AlertDialog(
            onDismissRequest = { petToDelete = null },
            title = { Text("Hapus listing?", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("\"${pet.name}\" akan dihapus permanen dan tidak bisa dikembalikan.", fontFamily = PoppinsFontFamily) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePet(pet.id)
                    petToDelete = null
                }) {
                    Text("Hapus", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { petToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun UploadedPetCard(
    pet: Pet,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewApplicants: () -> Unit
) {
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
                    if (pet.imageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = pet.imageUrl,
                            contentDescription = pet.name,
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
                        text = pet.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF1E1B2E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pet.breed.ifEmpty { pet.category },
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = Color(0xFF8A8597)
                    )
                }
                StatusBadge(pet.status)
            }

            if (pet.status == "rejected") {
                if (pet.rejectionReason.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFFFFEDED),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Alasan ditolak: ${pet.rejectionReason}",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            fontFamily = PoppinsFontFamily,
                            color = Color(0xFFCC4444)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                EditDeleteRow(onEdit = onEdit, onDelete = onDelete)
            } else if (pet.status == "published") {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Listing sudah tayang dan bisa dilihat publik.",
                    fontSize = 12.sp,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFF8A8597)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onViewApplicants,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lihat Pelamar Adopsi", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFamily = PoppinsFontFamily)
                }

                Spacer(modifier = Modifier.height(10.dp))
                EditDeleteRow(onEdit = onEdit, onDelete = onDelete)
            } else if (pet.status == "adopted") {
                var adopterName by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(pet.id) {
                    val requests = com.example.pawhome.data.repository.AdoptionRepository.getAdoptionsForPet(pet.id)
                    val approvedReq = requests.find { it.status == "approved" }
                    if (approvedReq != null) {
                        adopterName = approvedReq.userName
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = SuccessGreen.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Hewan ini telah berhasil diadopsi${if (adopterName != null) " oleh $adopterName" else ""} 🎉. Listing telah ditutup dan tidak dapat diedit kembali.",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = SuccessGreen,
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                // Hanya tampilkan tombol Hapus jika ingin membersihkan riwayat
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, DangerRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus Riwayat Listing", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFamily = PoppinsFontFamily)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = PrimaryPurple.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Sedang menunggu verifikasi admin. Sementara waktu, listing hewan ini tidak ditampilkan di Home user lain.",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        fontFamily = PoppinsFontFamily,
                        color = PrimaryPurple,
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                EditDeleteRow(onEdit = onEdit, onDelete = onDelete)
            }
        }
    }
}

@Composable
private fun EditDeleteRow(onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier.weight(1f).height(44.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPurple)
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFamily = PoppinsFontFamily)
        }
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.weight(1f).height(44.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, DangerRed)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Hapus", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFamily = PoppinsFontFamily)
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (bg, fg, label) = when (status) {
        "published" -> Triple(Color(0xFF2ECC71).copy(alpha = 0.15f), Color(0xFF2ECC71), "PUBLISHED")
        "rejected" -> Triple(Color(0xFFFF5E5E).copy(alpha = 0.15f), Color(0xFFFF5E5E), "REJECTED")
        "adopted" -> Triple(SuccessGreen.copy(alpha = 0.15f), SuccessGreen, "ADOPTED")
        else -> Triple(PrimaryPurple.copy(alpha = 0.15f), PrimaryPurple, "PENDING")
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