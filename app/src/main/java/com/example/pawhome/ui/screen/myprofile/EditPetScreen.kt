package com.example.pawhome.ui.screen.myprofile

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.components.LocationPickerCard
import com.example.pawhome.ui.theme.PoppinsFontFamily
import com.example.pawhome.ui.theme.PrimaryPurple
import com.example.pawhome.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EditPetViewModel : ViewModel() {
    private val _pet = MutableStateFlow<Pet?>(null)
    val pet: StateFlow<Pet?> = _pet

    private val _isLoadingPet = MutableStateFlow(true)
    val isLoadingPet: StateFlow<Boolean> = _isLoadingPet

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private val _saveResult = MutableStateFlow<Result<Unit>?>(null)
    val saveResult: StateFlow<Result<Unit>?> = _saveResult

    fun loadPet(petId: String) {
        viewModelScope.launch {
            _isLoadingPet.value = true
            _pet.value = PetRepository.getPetById(petId)
            _isLoadingPet.value = false
        }
    }

    fun savePet(updated: Pet, newImageUri: Uri?, context: android.content.Context) {
        if (updated.name.isBlank() || updated.breed.isBlank() || updated.address.isBlank()) {
            _saveResult.value = Result.failure(Exception("Semua field wajib diisi"))
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val res = PetRepository.updatePet(updated.id, updated, newImageUri, context)
            _saveResult.value = res
            _isSaving.value = false
        }
    }

    fun resetResult() { _saveResult.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPetScreen(
    petId: String,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: EditPetViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pet by viewModel.pet.collectAsState()
    val isLoadingPet by viewModel.isLoadingPet.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveResult by viewModel.saveResult.collectAsState()

    LaunchedEffect(petId) { viewModel.loadPet(petId) }

    var initialized by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Dog") }
    var gender by remember { mutableStateOf("Male") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var vaccinated by remember { mutableStateOf(false) }
    var sterilized by remember { mutableStateOf(false) }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    // Pre-fill form sekali saat data pet pertama kali berhasil dimuat
    LaunchedEffect(pet) {
        val p = pet
        if (p != null && !initialized) {
            name = p.name
            breed = p.breed
            category = p.category.ifEmpty { "Dog" }
            gender = p.gender.ifEmpty { "Male" }
            age = p.age
            weight = p.weight
            description = p.description
            vaccinated = p.vaccinated
            sterilized = p.sterilized
            address = p.address
            city = p.city
            province = p.province
            latitude = p.latitude
            longitude = p.longitude
            initialized = true
        }
    }

    val categories = listOf("Dog", "Cat", "Rabbit", "Bird")
    val genders = listOf("Male", "Female")

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> imageUri = uri }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val location = LocationUtils.getLastLocation(context)
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    errorMessage = ""
                }
            }
        }
    }

    LaunchedEffect(saveResult) {
        saveResult?.let {
            if (it.isSuccess) {
                viewModel.resetResult()
                onSaveSuccess()
            } else {
                errorMessage = it.exceptionOrNull()?.message ?: "Gagal menyimpan perubahan"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Pet Listing", fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = PoppinsFontFamily) },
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
        if (isLoadingPet) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryPurple)
            }
            return@Scaffold
        }

        if (pet == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Pet tidak ditemukan", color = Color.Gray, fontFamily = PoppinsFontFamily)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            val infoText = when (pet?.status) {
                "rejected" -> "Listing ini sebelumnya ditolak admin. Perbaiki data di bawah lalu kirim ulang untuk diverifikasi."
                "published" -> "Listing ini sudah tayang. Setelah disimpan, listing akan diverifikasi ulang oleh admin sebelum tayang kembali."
                else -> "Setelah disimpan, listing akan diverifikasi oleh admin."
            }
            Surface(
                color = Color(0xFFFFEDED),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = infoText,
                    modifier = Modifier.padding(14.dp),
                    fontSize = 12.sp,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFFCC4444)
                )
            }

            Text(
                text = "Pet Information",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PoppinsFontFamily,
                color = Color(0xFF1E1B2E)
            )

            // Image Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { galleryLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val previewModel: Any? = imageUri ?: pet?.imageUrl?.takeIf { it.isNotEmpty() }
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Pet image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tap untuk ganti gambar", color = Color.Gray, fontFamily = PoppinsFontFamily)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Pet Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Breed") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            Text("Category", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Text("Gender", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                genders.forEach { gen ->
                    FilterChip(
                        selected = gender == gen,
                        onClick = { gender = gen },
                        label = { Text(gen) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = vaccinated, onCheckedChange = { vaccinated = it })
                Text("Vaccinated", fontFamily = PoppinsFontFamily)
                Spacer(modifier = Modifier.width(24.dp))
                Checkbox(checked = sterilized, onCheckedChange = { sterilized = it })
                Text("Sterilized", fontFamily = PoppinsFontFamily)
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            Text("Lokasi Rumah", fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = PoppinsFontFamily)

            LocationPickerCard(
                currentLat = latitude,
                currentLng = longitude,
                currentAddress = address,
                onLocationSelected = { lat, lng ->
                    latitude = lat
                    longitude = lng
                    errorMessage = ""
                },
                onGetCurrentLocation = {
                    if (LocationUtils.hasLocationPermission(context)) {
                        scope.launch {
                            val loc = fetchLocation(context)
                            if (loc != null) {
                                latitude = loc.first
                                longitude = loc.second
                            }
                        }
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Keterangan rumah / alamat detail", fontFamily = PoppinsFontFamily) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp, fontFamily = PoppinsFontFamily)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isSaving) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else {
                Button(
                    onClick = {
                        val current = pet ?: return@Button
                        val updated = current.copy(
                            name = name,
                            breed = breed,
                            category = category,
                            gender = gender,
                            age = age,
                            weight = weight,
                            description = description,
                            vaccinated = vaccinated,
                            sterilized = sterilized,
                            address = address,
                            city = city,
                            province = province,
                            latitude = latitude,
                            longitude = longitude
                        )
                        viewModel.savePet(updated, imageUri, context)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Kirim Ulang untuk Verifikasi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = PoppinsFontFamily)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private suspend fun fetchLocation(context: Context): Pair<Double, Double>? {
    val fused = LocationUtils.getLastLocation(context)
    if (fused != null) {
        return Pair(fused.latitude, fused.longitude)
    }
    try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            try {
                val loc = lm.getLastKnownLocation(provider)
                if (loc != null && (best == null || loc.accuracy < best.accuracy)) {
                    best = loc
                }
            } catch (_: SecurityException) { }
        }
        if (best != null) {
            return Pair(best.latitude, best.longitude)
        }
    } catch (e: Exception) { }
    return null
}