package com.example.pawhome.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminVerificationViewModel : ViewModel() {
    private val _pendingPets = MutableStateFlow<List<Pet>>(emptyList())
    val pendingPets: StateFlow<List<Pet>> = _pendingPets

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadPending()
    }

    fun loadPending() {
        viewModelScope.launch {
            _isLoading.value = true
            _pendingPets.value = PetRepository.getPendingPets()
            _isLoading.value = false
        }
    }

    fun approvePet(petId: String) {
        viewModelScope.launch {
            val res = PetRepository.approvePet(petId)
            if (res.isSuccess) {
                loadPending()
            }
        }
    }

    fun rejectPet(petId: String, reason: String) {
        viewModelScope.launch {
            val res = PetRepository.rejectPet(petId, reason)
            if (res.isSuccess) {
                loadPending()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVerificationScreen(
    onBack: () -> Unit,
    viewModel: AdminVerificationViewModel = viewModel()
) {
    val pendingPets by viewModel.pendingPets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showRejectDialog by remember { mutableStateOf(false) }
    var selectedPetId by remember { mutableStateOf("") }
    var rejectReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verifikasi Hewan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.align(Alignment.Center))
            } else if (pendingPets.isEmpty()) {
                Text(
                    text = "Tidak ada pengajuan hewan yang menunggu verifikasi.",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(pendingPets) { pet ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.LightGray)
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
                                                modifier = Modifier.align(Alignment.Center).size(36.dp),
                                                tint = Color.DarkGray
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(text = pet.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "Ras: ${pet.breed}", fontSize = 14.sp, color = Color.Gray)
                                        Text(text = "Diupload oleh: ${pet.ownerName}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.approvePet(pet.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Setujui", color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            selectedPetId = pet.id
                                            showRejectDialog = true
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Tolak", color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Tolak Hewan") },
            text = {
                Column {
                    Text("Berikan alasan penolakan:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contoh: Foto kurang jelas, alamat tidak lengkap") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.rejectPet(selectedPetId, rejectReason)
                        showRejectDialog = false
                        rejectReason = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Tolak", color = Color.White)
                }
            },
            dismissButton = {
                    TextButton(onClick = { showRejectDialog = false }) {
                        Text("Batal")
                    }
            }
        )
    }
}
