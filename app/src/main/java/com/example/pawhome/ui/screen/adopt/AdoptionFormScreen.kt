package com.example.pawhome.ui.screen.adopt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.model.AdoptionRequest
import com.example.pawhome.data.repository.AdoptionRepository
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdoptionFormViewModel : ViewModel() {
    private val _petName = MutableStateFlow("")
    val petName: StateFlow<String> = _petName

    private val _petImageUrl = MutableStateFlow("")
    val petImageUrl: StateFlow<String> = _petImageUrl

    private val _petOwnerId = MutableStateFlow("")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _submitResult = MutableStateFlow<Result<String>?>(null)
    val submitResult: StateFlow<Result<String>?> = _submitResult

    fun loadPetDetails(petId: String) {
        viewModelScope.launch {
            val pet = PetRepository.getPetById(petId)
            if (pet != null) {
                _petName.value = pet.name
                _petImageUrl.value = pet.imageUrl
                _petOwnerId.value = pet.ownerId
            }
        }
    }

    fun submitAdoption(petId: String, phone: String, address: String, notes: String) {
        if (phone.isEmpty() || address.isEmpty() || notes.isEmpty()) {
            _submitResult.value = Result.failure(Exception("Semua formulir wajib diisi."))
            return
        }
        if (phone.length < 10) {
            _submitResult.value = Result.failure(Exception("Nomor HP minimal harus 10 digit angka."))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val currentUser = AuthRepository.getCurrentUser()
            if (currentUser == null) {
                _submitResult.value = Result.failure(Exception("User belum masuk log."))
                _isLoading.value = false
                return@launch
            }

            val request = AdoptionRequest(
                petId = petId,
                petName = _petName.value,
                petImageUrl = _petImageUrl.value,
                petOwnerId = _petOwnerId.value,
                userId = currentUser.uid,
                userName = currentUser.name,
                phone = phone,
                address = address,
                notes = notes,
                status = "pending",
                createdAt = System.currentTimeMillis()
            )

            val res = AdoptionRepository.submitAdoption(request)
            _submitResult.value = res
            _isLoading.value = false
        }
    }

    fun resetResult() {
        _submitResult.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionFormScreen(
    petId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: AdoptionFormViewModel = viewModel()
) {
    LaunchedEffect(petId) {
        viewModel.loadPetDetails(petId)
    }

    val petName by viewModel.petName.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val submitResult by viewModel.submitResult.collectAsState()

    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    LaunchedEffect(submitResult) {
        submitResult?.let {
            if (it.isSuccess) {
                viewModel.resetResult()
                showSuccessDialog = true
            } else {
                errorMessage = it.exceptionOrNull()?.message ?: "Gagal mengirimkan pengajuan adopsi"
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onSubmitSuccess()
            },
            title = { Text("Pengajuan Terkirim", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("Pengajuan adopsi Anda berhasil dikirimkan. Anda dapat memeriksa status pengajuan secara berkala di menu Adopsi Saya.", fontFamily = PoppinsFontFamily) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onSubmitSuccess()
                    }
                ) {
                    Text("OK", color = PrimaryPurple, fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Formulir Adopsi", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Ajukan Adopsi untuk $petName",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontFamily = PoppinsFontFamily
            )

            Text(
                text = "Silakan lengkapi formulir kontak Anda di bawah ini dengan benar. Pemilik hewan akan memeriksa profil & lokasi rumah Anda.",
                fontSize = 13.sp,
                color = TextSecondary,
                fontFamily = PoppinsFontFamily,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // INPUT NO HP (KHUSUS ANGKA)
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { char -> char.isDigit() } },
                label = { Text("Nomor HP (WhatsApp) *", fontFamily = PoppinsFontFamily) },
                placeholder = { Text("Contoh: 081234567890") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            // INPUT ALAMAT
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Alamat Rumah Lengkap *", fontFamily = PoppinsFontFamily) },
                placeholder = { Text("Nama jalan, nomor rumah, RT/RW, dsb") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            // INPUT ALASAN
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Mengapa Anda ingin mengadopsi? *", fontFamily = PoppinsFontFamily) },
                placeholder = { Text("Ceritakan pengalaman Anda merawat hewan atau alasan ingin mengadopsi...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )


            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 13.sp, fontFamily = PoppinsFontFamily)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else {
                Button(
                    onClick = {
                        viewModel.submitAdoption(petId, phone, address, notes)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Kirim Pengajuan Adopsi", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = PoppinsFontFamily)
                }
            }
        }
    }
}