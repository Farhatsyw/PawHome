package com.example.pawhome.ui.screen.detail

import com.example.pawhome.R
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.data.repository.UserRepository
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import com.example.pawhome.util.LocationUtils
import com.example.pawhome.ui.components.MapboxLocationCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PetDetailViewModel : ViewModel() {
    private val _pet = MutableStateFlow<Pet?>(null)
    val pet: StateFlow<Pet?> = _pet
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _userLat = MutableStateFlow(0.0)
    val userLat: StateFlow<Double> = _userLat
    private val _userLng = MutableStateFlow(0.0)
    val userLng: StateFlow<Double> = _userLng
    private val _ownerProfile = MutableStateFlow<User?>(null)
    val ownerProfile: StateFlow<User?> = _ownerProfile

    fun loadPet(petId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val pet = PetRepository.getPetById(petId)
            _pet.value = pet
            // Load profil lengkap pemilik hewan
            if (pet != null && pet.ownerId.isNotEmpty()) {
                _ownerProfile.value = UserRepository.getUser(pet.ownerId)
            }
            val user = AuthRepository.getCurrentUser()
            if (user != null) {
                val favIds = UserRepository.getUserFavoriteIds(user.uid)
                _isFavorite.value = favIds.contains(petId)
            }
            _isLoading.value = false
        }
    }

    fun setUserLocation(lat: Double, lng: Double) {
        _userLat.value = lat
        _userLng.value = lng
    }

    fun toggleFavorite() {
        val petId = _pet.value?.id ?: return
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: return
        viewModelScope.launch {
            if (_isFavorite.value) {
                UserRepository.removeFavorite(user.uid, petId)
                _isFavorite.value = false
            } else {
                UserRepository.addFavorite(user.uid, petId)
                _isFavorite.value = true
            }
        }
    }
}

@Composable
fun PetDetailScreen(
    petId: String,
    onBack: () -> Unit,
    onNavigateToAdopt: (String) -> Unit,
    viewModel: PetDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(petId) {
        viewModel.loadPet(petId)
        if (LocationUtils.hasLocationPermission(context)) {
            val loc = LocationUtils.getLastLocation(context)
            if (loc != null) viewModel.setUserLocation(loc.latitude, loc.longitude)
        }
    }

    val pet by viewModel.pet.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val userLat by viewModel.userLat.collectAsState()
    val userLng by viewModel.userLng.collectAsState()
    val ownerProfile by viewModel.ownerProfile.collectAsState()

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentRed)
        }
        return
    }

    val p = pet ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pet not found", fontFamily = PoppinsFontFamily)
        }
        return
    }

    val distKm = LocationUtils.distanceKm(userLat, userLng, p.latitude, p.longitude)

    Box(modifier = Modifier.fillMaxSize().background(CreamBase)) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

            // ── Hero image ───────────────────────────────────────────────
            Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                if (p.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = p.imageUrl,
                        contentDescription = p.name,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                            .neumorphic(shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp), style = NeuStyle.CONVEX, elevation = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = when(p.category.lowercase()) {
                                    "dog" -> R.drawable.ic_dog_face; "cat" -> R.drawable.ic_cat_face; "rabbit" -> R.drawable.ic_rabbit_face; "bird" -> R.drawable.ic_bird; else -> R.drawable.ic_paw
                                }
                            ),
                            contentDescription = p.name,
                            modifier = Modifier.size(100.dp),
                            tint = TextPrimary
                        )
                    }
                }

                // Gradient overlay
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp).align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                        .background(Brush.verticalGradient(colors = listOf(Color.Transparent, ShadowDark.copy(alpha = 0.30f))))
                )

                // Back + Favorite row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 52.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NeuIconButton(onClick = onBack, elevation = 6.dp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    NeuIconButton(onClick = { viewModel.toggleFavorite() }, elevation = 6.dp) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            null,
                            tint = if (isFavorite) AccentRed else TextSecondary
                        )
                    }
                }

                // Name + breed overlay
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 22.dp)) {
                    Text(p.name, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = TextPrimary)
                    Text("${p.breed.ifEmpty { p.category }} · ${p.gender}", fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = TextSecondary)
                }

                // Distance badge top-right in image
                if (distKm >= 0) {
                    Box(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 22.dp)
                            .neumorphic(shape = RoundedCornerShape(12.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = AccentRed, modifier = Modifier.size(14.dp))
                            Text(LocationUtils.formatDistance(distKm), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = AccentRed)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Quick stats row ──────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip(icon = Icons.Default.Cake, label = "${p.age} thn", tint = AccentRed, modifier = Modifier.weight(1f))
                StatChip(icon = Icons.Default.MonitorWeight, label = p.weight.ifEmpty { "—" }, tint = WarningAmber, modifier = Modifier.weight(1f))
                StatChip(
                    icon = Icons.Default.Favorite,
                    label = if (p.gender.lowercase() == "male") "Male" else "Female",
                    tint = if (p.gender.lowercase() == "male") Color(0xFF4A90E2) else Color(0xFFFF6B8A),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Health info ──────────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .neumorphic(shape = RoundedCornerShape(22.dp), style = NeuStyle.CONVEX, elevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Health Info", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HealthBadge(label = "Vaccinated", active = p.vaccinated, modifier = Modifier.weight(1f))
                        HealthBadge(label = "Sterilized", active = p.sterilized, modifier = Modifier.weight(1f))
                        HealthBadge(label = "Available", active = p.status == "published", modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Gallery ──────────────────────────────────────────────────
            if (p.gallery.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Gallery",
                        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(p.gallery) { imgUrl ->
                            Box(
                                modifier = Modifier
                                    .neumorphic(shape = RoundedCornerShape(16.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
                            ) {
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = null,
                                    modifier = Modifier.size(width = 140.dp, height = 110.dp).clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── About ────────────────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .neumorphic(shape = RoundedCornerShape(22.dp), style = NeuStyle.CONVEX, elevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("About ${p.name}", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        p.description.ifEmpty { "This lovely ${p.category.lowercase()} is looking for a loving home. Get in touch to learn more!" },
                        fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = TextSecondary, lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Location Map ──────────────────────────────────────────────
            MapboxLocationCard(
                latitude = p.latitude,
                longitude = p.longitude,
                address = p.address.ifEmpty { "Address not specified" },
                city = p.city,
                province = p.province,
                distance = if (distKm >= 0) LocationUtils.formatDistance(distKm) else "",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Owner Profile ─────────────────────────────────────────────
            if (p.ownerName.isNotEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .neumorphic(shape = RoundedCornerShape(22.dp), style = NeuStyle.CONVEX, elevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "Profil Pemilik",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Foto profil pemilik
                            if (ownerProfile?.photoUrl?.isNotEmpty() == true) {
                                AsyncImage(
                                    model = ownerProfile!!.photoUrl,
                                    contentDescription = p.ownerName,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, AccentRed, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .neumorphic(shape = CircleShape, style = NeuStyle.CONVEX, elevation = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        p.ownerName.take(1).uppercase(),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = AccentRed
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    p.ownerName,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                                // Bio pemilik (jika ada)
                                ownerProfile?.bio?.takeIf { it.isNotEmpty() }?.let { bio ->
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        bio,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        lineHeight = 16.sp
                                    )
                                }
                                if (p.ownerPhone.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        p.ownerPhone,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 13.sp,
                                        color = AccentRed
                                    )
                                }
                            }

                            // Tombol telepon
                            if (p.ownerPhone.isNotEmpty()) {
                                NeuIconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${p.ownerPhone}"))
                                        context.startActivity(intent)
                                    },
                                    elevation = 4.dp
                                ) {
                                    Icon(Icons.Default.Phone, null, tint = AccentRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // Statistik adopsi pemilik
                        ownerProfile?.let { owner ->
                            if (owner.adoptionCount > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = AccentRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        "${owner.adoptionCount} hewan berhasil diadopsi",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        // ── Sticky bottom CTA ────────────────────────────────────────────
        Box(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                .background(CreamBase).padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            NeuPrimaryButton(
                text = "Adopt ${p.name}",
                onClick = { onNavigateToAdopt(p.id) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            )
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, label: String, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.neumorphic(shape = RoundedCornerShape(14.dp), style = NeuStyle.CONVEX, elevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp).background(tint.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp)) }
            Text(label, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun HealthBadge(label: String, active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.neumorphic(shape = RoundedCornerShape(12.dp), style = if (active) NeuStyle.CONVEX else NeuStyle.FLAT, elevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .background(if (active) SuccessGreen.copy(alpha = 0.1f) else Color.Transparent, RoundedCornerShape(12.dp))
                .padding(vertical = 10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (active) SuccessGreen else TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, color = TextSecondary, maxLines = 1)
        }
    }
}
