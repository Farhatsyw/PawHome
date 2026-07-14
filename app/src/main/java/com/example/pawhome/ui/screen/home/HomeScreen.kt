package com.example.pawhome.ui.screen.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.R
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.data.repository.UserRepository
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import com.example.pawhome.util.LocationUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _favorites = MutableStateFlow<List<String>>(emptyList())
    val favorites: StateFlow<List<String>> = _favorites

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _userLat = MutableStateFlow(0.0)
    val userLat: StateFlow<Double> = _userLat
    private val _userLng = MutableStateFlow(0.0)
    val userLng: StateFlow<Double> = _userLng

    init { loadData() }

    fun loadData(silent: Boolean = false) {
        viewModelScope.launch {
            // Hanya tampilkan loading state di awal (bukan saat silent refresh saat kembali ke layar)
            if (!silent) _uiState.value = HomeUiState.Loading
            val user = AuthRepository.getCurrentUser()
            _currentUser.value = user
            if (user != null) {
                _favorites.value = UserRepository.getUserFavoriteIds(user.uid)
            }
            fetchPets()
        }
    }

    fun setUserLocation(lat: Double, lng: Double) {
        _userLat.value = lat
        _userLng.value = lng
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        fetchPets()
    }

    private fun fetchPets() {
        viewModelScope.launch {
            val cat = _selectedCategory.value
            val currentUid = _currentUser.value?.uid
            val allPets = if (cat == "All") PetRepository.getPublishedPets()
            else PetRepository.getPetsByCategory(cat)
            val filtered = if (currentUid != null) allPets.filter { it.ownerId != currentUid } else allPets
            // Urutkan dari yang paling lama di-upload agar hewan lama tetap terlihat oleh user
            val sorted = filtered.sortedBy { it.createdAt }
            _uiState.value = HomeUiState.Success(sorted)
        }
    }

    fun toggleFavorite(petId: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val favs = _favorites.value.toMutableList()
            if (favs.contains(petId)) {
                UserRepository.removeFavorite(user.uid, petId)
                favs.remove(petId)
            } else {
                UserRepository.addFavorite(user.uid, petId)
                favs.add(petId)
            }
            _favorites.value = favs
        }
    }
}

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val pets: List<Pet>) : HomeUiState
}

data class CategoryItem(val name: String, val imageRes: Int, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToPetDetail: (String) -> Unit,
    onNavigateToFavorite: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSubmit: () -> Unit,
    onNavigateToChat: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val userLat by viewModel.userLat.collectAsState()
    val userLng by viewModel.userLng.collectAsState()

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) {
            viewModel.viewModelScope.launch {
                val loc = LocationUtils.getLastLocation(context)
                if (loc != null) viewModel.setUserLocation(loc.latitude, loc.longitude)
            }
        }
    }

    // Refresh data saat kembali ke HomeScreen — silent=true agar kartu tidak kedip
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.loadData(silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        if (LocationUtils.hasLocationPermission(context)) {
            val loc = LocationUtils.getLastLocation(context)
            if (loc != null) viewModel.setUserLocation(loc.latitude, loc.longitude)
        } else {
            locationPermLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val categories = listOf(
        CategoryItem("All", R.drawable.all, AccentRed),
        CategoryItem("Dog", R.drawable.anjing, Color(0xFFF97316)),
        CategoryItem("Cat", R.drawable.kucing, Color(0xFF0EA5E9)),
        CategoryItem("Rabbit", R.drawable.kelinci, Color(0xFFD946EF)),
        CategoryItem("Bird", R.drawable.burung, Color(0xFF22C55E))
    )

    Box(modifier = Modifier.fillMaxSize().background(CreamBase)) {
        // Decorative background blobs
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopStart)
                .offset(x = (-60).dp, y = (-40).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AccentRedSoft.copy(alpha = 0.20f),
                            CreamBase.copy(alpha = 0.0f)
                        )
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = 60.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PeachSurface.copy(alpha = 0.30f),
                            PeachSurface.copy(alpha = 0.0f)
                        )
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 30.dp, y = 30.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            SuccessGreen.copy(alpha = 0.10f),
                            SuccessGreen.copy(alpha = 0.0f)
                        )
                    ),
                    CircleShape
                )
        )

        // ── Decorative floating circles ──
        Box(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.CenterStart)
                .offset(x = (-30).dp)
                .background(PeachSurface.copy(alpha = 0.20f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(70.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 15.dp, y = (-80).dp)
                .background(AccentRedSoft.copy(alpha = 0.20f), CircleShape)
        )

        val scrollState = rememberScrollState()
        var carouselDragActive by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    state = scrollState,
                    enabled = !carouselDragActive
                )
        ) {
            // ── Compact Header ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphic(
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                        style = NeuStyle.CONVEX,
                        elevation = 8.dp
                    )
                    .padding(top = 40.dp, bottom = 16.dp, start = 20.dp, end = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.clickable { onNavigateToProfile() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!currentUser?.photoUrl.isNullOrEmpty()) {
                                AsyncImage(
                                    model = currentUser!!.photoUrl,
                                    contentDescription = "Profile",
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = currentUser?.name?.take(1)?.uppercase() ?: "U",
                                    color = AccentRed,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Halo, ${currentUser?.name?.split(" ")?.firstOrNull() ?: "there"}!",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "Cari teman terbaikmu",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    NeuIconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, "Search", tint = TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Category Section ────────────────────────────────────────
            Text(
                text = "Kategori",
                modifier = Modifier.padding(horizontal = 24.dp),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat.name
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.clickable { viewModel.selectCategory(cat.name) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .neumorphic(
                                    shape = CircleShape,
                                    style = if (isSelected) NeuStyle.PRESSED else NeuStyle.CONVEX,
                                    darkShadowColor = if (isSelected) ShadowDarkStrong else ShadowDark,
                                    elevation = if (isSelected) 2.dp else 4.dp
                                )
                                .background(
                                    if (isSelected) AccentRed else Color.Transparent,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = cat.imageRes),
                                contentDescription = cat.name,
                                modifier = Modifier
                                    .size(if (isSelected) 48.dp else 44.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isSelected) Modifier.background(Color.White, CircleShape).padding(3.dp).clip(CircleShape)
                                        else Modifier
                                    ),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            cat.name,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (isSelected) AccentRed else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Pet Cards Section ───────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hewan Terdekat",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Lihat Semua",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = AccentRed,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToSearch() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (val state = uiState) {
                HomeUiState.Loading -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(2) {
                            Box(
                                modifier = Modifier
                                    .fillParentMaxWidth(0.88f)
                                    .padding(horizontal = 8.dp)
                            ) {
                                SkeletonPetCard()
                            }
                        }
                    }
                }
                is HomeUiState.Success -> {
                    if (state.pets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_paw),
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp),
                                    tint = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                text = "Ups! Tidak ada hewan ditemukan",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TextPrimary
                            )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Coba ubah pencarian atau cek lagi nanti",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val pets = state.pets
                        var carouselIndex by remember { mutableStateOf(0) }

                        PetCardStackCarousel(
                            pets = pets,
                            currentIndex = carouselIndex,
                            onIndexChange = { carouselIndex = it },
                            onCardClick = { petId -> onNavigateToPetDetail(petId) },
                            modifier = Modifier.padding(top = 8.dp),
                            onDragActive = { active -> carouselDragActive = active }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        // ── Floating Action Buttons ────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Favorites
            NeuIconButton(
                onClick = onNavigateToFavorite,
                modifier = Modifier.size(58.dp),
                elevation = 6.dp
            ) {
                Icon(Icons.Default.Favorite, "Favorites", tint = AccentRed, modifier = Modifier.size(26.dp))
            }

            // Center: Chat
            Box(
                modifier = Modifier
                    .neumorphic(shape = RoundedCornerShape(28.dp), style = NeuStyle.CONVEX, elevation = 8.dp)
                    .clickable(onClick = onNavigateToChat)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = "Chat", tint = AccentRed, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Chat Komunitas",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                }
            }

            // Right: Add Pet
            NeuIconButton(
                onClick = onNavigateToSubmit,
                modifier = Modifier.size(58.dp),
                elevation = 6.dp
            ) {
                Icon(Icons.Default.Add, "Add Pet", tint = AccentRed, modifier = Modifier.size(28.dp))
            }
        }
    }
}

// ─── Modern Pet Card ─────────────────────────────────────────────────────
@Composable
fun ModernPetCard(
    pet: Pet,
    isFavorite: Boolean,
    distanceText: String,
    onFavoriteClick: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBurst by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .neumorphic(shape = RoundedCornerShape(28.dp), style = NeuStyle.CONVEX, elevation = 8.dp)
            .clickable(onClick = onCardClick)
    ) {
        Column {
            // ── Large Image Area ───────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f)
                    .background(
                        brush = Brush.verticalGradient(listOf(AccentRedSoft, CreamBase)),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
            ) {
                if (pet.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = pet.imageUrl,
                        contentDescription = pet.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(
                                id = when (pet.category.lowercase()) {
                                    "dog" -> R.drawable.ic_dog_face; "cat" -> R.drawable.ic_cat_face; "rabbit" -> R.drawable.ic_rabbit_face; "bird" -> R.drawable.ic_bird; else -> R.drawable.ic_paw
                                }
                            ),
                            contentDescription = pet.name,
                            modifier = Modifier.size(80.dp),
                            tint = TextPrimary
                        )
                    }
                }

                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ShadowDark.copy(alpha = 0.30f))
                            )
                        )
                )

                // Category badge — neumorphic
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .neumorphic(
                            shape = RoundedCornerShape(10.dp),
                            style = NeuStyle.CONVEX,
                            elevation = 3.dp
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = pet.category,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }

                // Favorite button — with burst animation
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 4.dp)
                        .clickable(onClick = {
                            showBurst = true
                            onFavoriteClick()
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) AccentRed else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Burst animation overlay
                if (showBurst) {
                    val burstScale by animateFloatAsState(
                        targetValue = 0f,
                        animationSpec = tween(600),
                        label = "burstScale"
                    )
                    LaunchedEffect(Unit) { delay(100); showBurst = false }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width - 42.dp.toPx()
                        val cy = 42.dp.toPx()
                        val r = 12.dp.toPx() * (1f - burstScale)
                        for (i in 0 until 6) {
                            val angle = i * (Math.PI * 2 / 6)
                            val x = cx + r * kotlin.math.cos(angle).toFloat()
                            val y = cy + r * kotlin.math.sin(angle).toFloat()
                            drawCircle(
                                color = AccentRed.copy(alpha = (1f - burstScale)),
                                radius = 3.dp.toPx() * (1f - burstScale),
                                center = androidx.compose.ui.geometry.Offset(x, y)
                            )
                        }
                    }
                }

                // Name overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 14.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = pet.name,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = pet.breed.ifEmpty { pet.category },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                // Distance badge — neumorphic
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 10.dp)
                        .neumorphic(
                            shape = RoundedCornerShape(12.dp),
                            style = NeuStyle.CONVEX,
                            elevation = 3.dp
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn, null,
                            tint = AccentRed, modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = distanceText,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = AccentRed
                        )
                    }
                }
            }

            // ── Compact Info ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                if (pet.gender.lowercase() == "male") Color(0xFFDBEAFE) else Color(0xFFFCE7F3),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (pet.gender.lowercase() == "male") "\u2642\uFE0F" else "\u2640\uFE0F",
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "${pet.age} years old \u00B7 ${pet.gender}",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(SuccessGreen, CircleShape)
                    )
                    Text(
                        text = "Ready",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = SuccessGreen
                    )
                }
            }
        }
    }
}

// ─── Skeleton Loading (Neumorphic Shimmer) ────────────────────────────────
@Composable
fun SkeletonPetCard(modifier: Modifier = Modifier) {
    val shimmerOffset by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -300f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "offset"
    )

    Box(
        modifier = modifier
            .neumorphic(shape = RoundedCornerShape(28.dp), style = NeuStyle.CONVEX, elevation = 6.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(CreamBase, PeachSurface, CreamBase),
                            start = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f),
                            end = androidx.compose.ui.geometry.Offset(shimmerOffset + 300f, 300f)
                        ),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(14.dp)
                        .background(PeachSurface.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(PeachSurface.copy(alpha = 0.6f), CircleShape)
                )
            }
        }
    }
}
