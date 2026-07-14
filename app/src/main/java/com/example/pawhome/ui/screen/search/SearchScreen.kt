package com.example.pawhome.ui.screen.search

import com.example.pawhome.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.components.*
import com.example.pawhome.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _searchResults = MutableStateFlow<List<Pet>>(emptyList())
    val searchResults: StateFlow<List<Pet>> = _searchResults

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { performSearch("") }

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
        performSearch(newQuery)
    }

    private fun performSearch(q: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _searchResults.value = PetRepository.searchPets(q)
            _isLoading.value = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateToPetDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    val query by viewModel.query.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(modifier = Modifier.fillMaxSize().background(CreamBase)) {

        // ── Search Header ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphic(
                    shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp),
                    style = NeuStyle.CONVEX,
                    elevation = 10.dp
                )
                .padding(top = 52.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeuIconButton(onClick = onBack, elevation = 4.dp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    Text(
                        text = "Search Pets",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }

                // Search input (concave)
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONCAVE, elevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Search, null, tint = AccentRed, modifier = Modifier.size(22.dp))
                        TextField(
                            value = query,
                            onValueChange = { viewModel.onQueryChanged(it) },
                            placeholder = {
                                Text(
                                    "Breed, city, name...",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 14.sp,
                                    color = TextSecondary
                                )
                            },
                            modifier = Modifier.weight(1f).focusRequester(focusRequester),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = AccentRed
                            )
                        )
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChanged("") }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Results info ─────────────────────────────────────────────────
        if (!isLoading) {
            Text(
                text = if (query.isEmpty()) "All pets \u2022 ${results.size}" else "${results.size} result${if (results.size != 1) "s" else ""} for \"$query\"",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // ── Grid / Loading / Empty ───────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    CircularProgressIndicator(color = AccentRed, modifier = Modifier.align(Alignment.Center))
                }
                results.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_paw),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = TextPrimary
                        )
                        Text(
                            "No pets found",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            "Try a different keyword",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(results) { pet ->
                            SearchPetCard(pet = pet, onClick = { onNavigateToPetDetail(pet.id) })
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPetCard(pet: Pet, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neumorphic(shape = RoundedCornerShape(24.dp), style = NeuStyle.CONVEX, elevation = 6.dp)
            .clickable { onClick() }
    ) {
        Column {
            // Image / emoji area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        brush = Brush.verticalGradient(listOf(AccentRedSoft, CreamBase)),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (pet.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = pet.imageUrl,
                        contentDescription = pet.name,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        painter = painterResource(
                            id = when(pet.category.lowercase()) {
                                "dog" -> R.drawable.ic_dog_face; "cat" -> R.drawable.ic_cat_face; "rabbit" -> R.drawable.ic_rabbit_face; "bird" -> R.drawable.ic_bird; else -> R.drawable.ic_paw
                            }
                        ),
                        contentDescription = pet.name,
                        modifier = Modifier.size(60.dp),
                        tint = TextPrimary
                    )
                }
                // Name overlay
                Box(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                        .neumorphic(shape = RoundedCornerShape(10.dp), style = NeuStyle.CONVEX, elevation = 3.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pet.name,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp)) {
                Text(
                    text = pet.breed.ifEmpty { pet.category },
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier.neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 2.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = AccentRed, modifier = Modifier.size(10.dp))
                            Text(pet.city.take(7), fontFamily = PoppinsFontFamily, fontSize = 10.sp, color = AccentRed, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier.neumorphic(shape = RoundedCornerShape(20.dp), style = NeuStyle.CONVEX, elevation = 2.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${pet.age}y",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 10.sp,
                            color = AccentRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
