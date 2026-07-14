package com.example.pawhome.ui.screen.admin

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
import kotlin.coroutines.resume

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
import com.example.pawhome.ui.components.LocationPickerCard
import com.example.pawhome.ui.theme.PoppinsFontFamily
import com.example.pawhome.ui.theme.PrimaryPurple
import com.example.pawhome.ui.theme.TextPrimary
import com.example.pawhome.ui.theme.TextSecondary
import com.example.pawhome.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminSubmitPetViewModel : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _submitResult = MutableStateFlow<Result<String>?>(null)
    val submitResult: StateFlow<Result<String>?> = _submitResult

    fun submitPet(
        name: String,
        breed: String,
        category: String,
        gender: String,
        age: String,
        weight: String,
        description: String,
        vaccinated: Boolean,
        sterilized: Boolean,
        address: String,
        city: String,
        province: String,
        latitude: Double,
        longitude: Double,
        imageUri: Uri?,
        context: android.content.Context
    ) {
        if (name.isEmpty() || breed.isEmpty() || category.isEmpty() || gender.isEmpty() || age.isEmpty() || address.isEmpty()) {
            _submitResult.value = Result.failure(Exception("Semua field wajib diisi"))
            return
        }

        if (latitude == 0.0 || longitude == 0.0) {
            _submitResult.value = Result.failure(Exception("Pilih lokasi di peta terlebih dahulu"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val user = AuthRepository.getCurrentUser()
            if (user == null) {
                _submitResult.value = Result.failure(Exception("Admin tidak terautentikasi"))
                _isLoading.value = false
                return@launch
            }

            val pet = Pet(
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
                longitude = longitude,
                ownerId = user.uid,
                ownerName = user.name,
                status = "published",
                createdAt = System.currentTimeMillis()
            )

            val res = PetRepository.addPetByAdmin(pet, imageUri, context)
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
fun AdminSubmitPetScreen(
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: AdminSubmitPetViewModel = viewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val submitResult by viewModel.submitResult.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Dog") }
    var gender by remember { mutableStateOf("Male") }
    var ageValue by remember { mutableStateOf("") }
    var ageUnit by remember { mutableStateOf("Tahun") }
    var weightValue by remember { mutableStateOf("") }
    var weightUnit by remember { mutableStateOf("Kg") }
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
    var showGpsDialog by remember { mutableStateOf(false) }
    var cameraTrigger by remember { mutableStateOf(0) }

    // Auto-dismiss dialog saat user mengaktifkan GPS secara manual (tanpa klik Buka Pengaturan)
    DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: android.content.Context?, intent: android.content.Intent?) {
                if (intent?.action == android.location.LocationManager.PROVIDERS_CHANGED_ACTION) {
                    val lm = context.getSystemService(android.content.Context.LOCATION_SERVICE)
                            as android.location.LocationManager
                    val isEnabled = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                            lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
                    if (isEnabled && showGpsDialog) {
                        showGpsDialog = false
                        if (LocationUtils.hasLocationPermission(context)) {
                            scope.launch {
                                val result = fetchLocation(context)
                                if (result != null) {
                                    latitude = result.first
                                    longitude = result.second
                                    errorMessage = ""
                                    cameraTrigger++
                                }
                            }
                        }
                    }
                }
            }
        }
        val filter = android.content.IntentFilter(android.location.LocationManager.PROVIDERS_CHANGED_ACTION)
        context.registerReceiver(receiver, filter)
        onDispose { context.unregisterReceiver(receiver) }
    }

    val categories = listOf("Dog", "Cat", "Rabbit", "Bird")
    val genders = listOf("Male", "Female")

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> imageUri = uri }

    fun checkGpsEnabledAndRequest(ctx: android.content.Context) {
        val lm = ctx.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        val isGpsEnabled = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        if (!isGpsEnabled) {
            showGpsDialog = true
        } else {
            if (LocationUtils.hasLocationPermission(ctx)) {
                scope.launch {
                    val result = fetchLocation(ctx)
                    if (result != null) {
                        latitude = result.first
                        longitude = result.second
                        errorMessage = ""
                        cameraTrigger++
                    }
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            checkGpsEnabledAndRequest(context)
        } else {
            errorMessage = "Izin lokasi diperlukan untuk menempatkan pin di alamat Anda."
        }
    }

    // Auto-fetch lokasi
    LaunchedEffect(Unit) {
        if (LocationUtils.hasLocationPermission(context)) {
            checkGpsEnabledAndRequest(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(submitResult) {
        submitResult?.let {
            if (it.isSuccess) {
                viewModel.resetResult()
                onSubmitSuccess()
            } else {
                errorMessage = it.exceptionOrNull()?.message ?: "Gagal upload hewan"
            }
        }
    }

    // Lifecycle observer untuk mendeteksi saat kembali dari halaman Pengaturan (ON_RESUME)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val lm = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
                val isGpsEnabled = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                        lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
                if (isGpsEnabled && showGpsDialog) {
                    showGpsDialog = false
                    if (LocationUtils.hasLocationPermission(context)) {
                        scope.launch {
                            val result = fetchLocation(context)
                            if (result != null) {
                                latitude = result.first
                                longitude = result.second
                                errorMessage = ""
                                cameraTrigger++
                            }
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Alert Dialog untuk mengaktifkan GPS
    if (showGpsDialog) {
        AlertDialog(
            onDismissRequest = { showGpsDialog = false; onBack() },
            title = { Text("Aktifkan Lokasi", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("Aplikasi membutuhkan GPS aktif untuk menempatkan pin peta di alamat Anda secara otomatis.", fontFamily = PoppinsFontFamily) },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Jangan langsung diset false agar receiver & ON_RESUME mendeteksi pembaruan dengan benar
                        try {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            showGpsDialog = false
                            errorMessage = "Tidak bisa membuka pengaturan lokasi. Silakan aktifkan manual."
                        }
                    }
                ) {
                    Text("Buka Pengaturan", color = PrimaryPurple, fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGpsDialog = false; onBack() }) {
                    Text("Batal", color = Color.Gray, fontFamily = PoppinsFontFamily)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Upload Hewan (Admin)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = PoppinsFontFamily
                        )
                        Text(
                            "Langsung terbit tanpa verifikasi",
                            fontSize = 11.sp,
                            color = PrimaryPurple,
                            fontFamily = PoppinsFontFamily
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Info banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryPurple.copy(alpha = 0.12f))
            ) {
                Text(
                    "⚡ Hewan yang diupload admin akan langsung muncul di halaman user tanpa perlu di-acc.",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    fontFamily = PoppinsFontFamily
                )
            }

            Text(
                text = "Informasi Hewan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PoppinsFontFamily,
                color = TextPrimary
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
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tap untuk pilih foto", color = Color.Gray, fontFamily = PoppinsFontFamily)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Hewan *", fontFamily = PoppinsFontFamily) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Ras * (contoh: Persian, Golden Retriever)", fontFamily = PoppinsFontFamily) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            Text("Kategori *", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    val selected = category == cat
                    FilterChip(selected = selected, onClick = { category = cat }, label = { Text(cat) })
                }
            }

            Text("Jenis Kelamin *", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                genders.forEach { gen ->
                    val selected = gender == gen
                    FilterChip(selected = selected, onClick = { gender = gen }, label = { Text(gen) })
                }
            }

            // Usia dengan toggle satuan
            Text("Usia *", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = ageValue,
                    onValueChange = { ageValue = it.filter { c -> c.isDigit() } },
                    label = { Text("Usia", fontFamily = PoppinsFontFamily) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
                )
                FilterChip(
                    selected = ageUnit == "Tahun",
                    onClick = { ageUnit = "Tahun" },
                    label = { Text("Tahun") }
                )
                FilterChip(
                    selected = ageUnit == "Bulan",
                    onClick = { ageUnit = "Bulan" },
                    label = { Text("Bulan") }
                )
            }

            // Berat dengan toggle satuan
            Text("Berat *", fontWeight = FontWeight.Bold, fontFamily = PoppinsFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = weightValue,
                    onValueChange = { weightValue = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Berat", fontFamily = PoppinsFontFamily) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
                )
                FilterChip(
                    selected = weightUnit == "Kg",
                    onClick = { weightUnit = "Kg" },
                    label = { Text("Kg") }
                )
                FilterChip(
                    selected = weightUnit == "Gram",
                    onClick = { weightUnit = "Gram" },
                    label = { Text("Gram") }
                )
            }

            Text("Lainnya (opsional)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = vaccinated, onCheckedChange = { vaccinated = it })
                Text("Sudah Vaksin", fontFamily = PoppinsFontFamily)
                Spacer(modifier = Modifier.width(24.dp))
                Checkbox(checked = sterilized, onCheckedChange = { sterilized = it })
                Text("Sudah Steril", fontFamily = PoppinsFontFamily)
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi *", fontFamily = PoppinsFontFamily) },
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
                            val result = fetchLocation(context)
                            if (result != null) {
                                latitude = result.first
                                longitude = result.second
                                errorMessage = ""
                                cameraTrigger++
                            } else {
                                errorMessage = "Tidak dapat mengambil lokasi. Geser peta secara manual."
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
                },
                cameraTrigger = cameraTrigger
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Keterangan rumah / alamat detail *", fontFamily = PoppinsFontFamily) },
                placeholder = { Text("Contoh: rumah pagar hitam, dekat minimarket") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple)
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp, fontFamily = PoppinsFontFamily)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else {
                Button(
                    onClick = {
                        val fullAge = "$ageValue $ageUnit"
                        val fullWeight = "$weightValue $weightUnit"
                        viewModel.submitPet(
                            name, breed, category, gender, fullAge, fullWeight,
                            description, vaccinated, sterilized, address, city, province,
                            latitude, longitude, imageUri, context
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(
                        "Upload & Terbitkan Sekarang",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = PoppinsFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding())
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private suspend fun fetchLocation(context: Context): Pair<Double, Double>? {
    // Ambil lokasi terbaru secara instan dari Fused Location Provider Client
    val location = LocationUtils.getCurrentLocation(context) ?: LocationUtils.getLastLocation(context)
    return location?.let { Pair(it.latitude, it.longitude) }
}
