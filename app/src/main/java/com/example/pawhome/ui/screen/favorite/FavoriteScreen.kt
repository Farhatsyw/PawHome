package com.example.pawhome.ui.screen.favorite

import com.example.pawhome.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.data.repository.UserRepository
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoriteViewModel : ViewModel() {
    private val _favoritePets = MutableStateFlow<List<Pet>>(emptyList())
    val favoritePets: StateFlow<List<Pet>> = _favoritePets

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadFavorites() }

    fun loadFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = AuthRepository.currentUserId
            if (userId != null) {
                val favIds = UserRepository.getUserFavoriteIds(userId)
                _favoritePets.value = PetRepository.getFavoritesByIds(favIds)
            }
            _isLoading.value = false
        }
    }
}

@Composable
fun FavoriteScreen(
    onNavigateToPetDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: FavoriteViewModel = viewModel()
) {
    val favoritePets by viewModel.favoritePets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadFavorites() }

    Column(modifier = Modifier.fillMaxSize().background(CreamBase)) {

        // ── Header ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphic(shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp), style = NeuStyle.CONVEX, elevation = 10.dp)
                .padding(top = 52.dp, bottom = 28.dp, start = 20.dp, end = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NeuIconButton(onClick = onBack, elevation = 4.dp) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                }
                Column {
                    Text(
                        text = "My Favorites",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "${favoritePets.size} pets saved",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Content ─────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    CircularProgressIndicator(color = AccentRed, modifier = Modifier.align(Alignment.Center))
                }
                favoritePets.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                        painter = painterResource(id = R.drawable.ic_heart),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFFEC4899)
                    )
                        Text(
                            "No favorites yet",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            "Tap the heart icon on a pet\nto save it here",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
                    ) {
                        items(favoritePets) { pet ->
                            FavoritePetCard(pet = pet, onClick = { onNavigateToPetDetail(pet.id) })
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritePetCard(pet: Pet, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().neumorphic(shape = RoundedCornerShape(24.dp), style = NeuStyle.CONVEX, elevation = 6.dp).clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pet image
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (pet.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = pet.imageUrl,
                        contentDescription = pet.name,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        painter = painterResource(
                            id = when(pet.category.lowercase()) {
                                "dog" -> R.drawable.ic_dog_face
                                "cat" -> R.drawable.ic_cat_face
                                "rabbit" -> R.drawable.ic_rabbit_face
                                "bird" -> R.drawable.ic_bird
                                else -> R.drawable.ic_paw
                            }
                        ),
                        contentDescription = pet.name,
                        modifier = Modifier.size(48.dp),
                        tint = TextPrimary
                    )
                }
            }

            // Pet info
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = pet.name,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pet.breed.ifEmpty { pet.category }} \u2022 ${pet.gender}",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 2.dp)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = AccentRed, modifier = Modifier.size(12.dp))
                            Text(
                                pet.city,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = AccentRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 2.dp)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${pet.age}y old",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = AccentRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Arrow indicator
            NeuIconButton(onClick = onClick, elevation = 3.dp) {
                Icon(Icons.Default.ChevronRight, null, tint = AccentRed, modifier = Modifier.size(20.dp))
            }
        }
    }
}
