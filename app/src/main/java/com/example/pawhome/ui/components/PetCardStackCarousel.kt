package com.example.pawhome.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import com.example.pawhome.R
import com.example.pawhome.data.model.Pet
import com.example.pawhome.ui.theme.*
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PetCardStackCarousel(
    pets: List<Pet>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onCardClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDragActive: ((Boolean) -> Unit)? = null
) {
    if (pets.isEmpty()) return

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val dragThreshold = 80f
    var lastScrollTime by remember { mutableLongStateOf(0L) }

    fun commitCardChange() {
        if (abs(dragOffset) > dragThreshold) {
            val steps = -(dragOffset / dragThreshold).roundToInt()
            val next = (currentIndex + steps).coerceIn(0, pets.size - 1)
            onIndexChange(next)
        }
        dragOffset = 0f
        isDragging = false
        onDragActive?.invoke(false)
    }

    val nestedScrollConnection = remember(currentIndex, pets.size) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.x != 0f) {
                    val canDragRight = currentIndex > 0
                    val canDragLeft = currentIndex < pets.size - 1
                    if ((available.x > 0 && canDragRight) || (available.x < 0 && canDragLeft)) {
                        isDragging = true
                        dragOffset = (dragOffset + available.x).coerceIn(-200f, 200f)
                        lastScrollTime = System.currentTimeMillis()
                        onDragActive?.invoke(true)
                        return Offset(available.x, 0f)
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (abs(dragOffset) > 0f) {
                    commitCardChange()
                }
                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(200)
            if (dragOffset != 0f && System.currentTimeMillis() - lastScrollTime > 250) {
                commitCardChange()
            }
        }
    }

    val density = androidx.compose.ui.platform.LocalDensity.current.density

    Box(
        modifier = modifier.fillMaxWidth().height(430.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardWidth = 300.dp
        val cardHeight = 360.dp
        val cardSpacing = 70f
        val maxRotation = 18f
        val maxScaleOff = 0.12f

        val visibleOffsets = remember(currentIndex, pets.size) {
            val offsets = mutableListOf<Int>()
            for (o in listOf(-2, -1, 1, 2)) {
                val targetIdx = currentIndex + o
                if (targetIdx in 0 until pets.size) {
                    offsets.add(o)
                }
            }
            offsets.add(0)
            offsets
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .nestedScroll(nestedScrollConnection)
                .pointerInput(currentIndex) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                            onDragActive?.invoke(true)
                        },
                        onDragEnd = {
                            commitCardChange()
                        },
                        onDragCancel = {
                            dragOffset = 0f
                            isDragging = false
                            onDragActive?.invoke(false)
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        val canDragRight = currentIndex > 0
                        val canDragLeft = currentIndex < pets.size - 1
                        val dx = dragAmount.x
                        if ((dx > 0 && canDragRight) || (dx < 0 && canDragLeft)) {
                            isDragging = true
                            dragOffset = (dragOffset + dx).coerceIn(-300f, 300f)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            for (offset in visibleOffsets.sortedByDescending { abs(it) }) {
                val idx = (currentIndex + offset).coerceIn(0, pets.size - 1)
                val pet = pets[idx]
                val isCenter = offset == 0
                val absOff = abs(offset)

                // Spek animasi: responsif saat drag, smooth saat lepas
                val smoothSpec = if (isDragging)
                    spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                else
                    tween(durationMillis = 350, easing = EaseOutCubic)

                // Hanya card aktif (offset == 0) yang translasinya mengikuti drag secara langsung agar terasa interaktif
                val targetTransX by animateFloatAsState(
                    targetValue = if (isCenter) dragOffset else (offset * cardSpacing),
                    animationSpec = smoothSpec,
                    label = "transX"
                )

                // Rotasi miring sedikit saat digeser
                val targetRot by animateFloatAsState(
                    targetValue = if (isCenter) (dragOffset * -0.05f) else (-offset * (maxRotation + absOff * 1.5f)),
                    animationSpec = smoothSpec,
                    label = "rotY"
                )

                // Scale menyusut sedikit jika ditekan
                val targetScale by animateFloatAsState(
                    targetValue = if (isCenter) {
                        if (isDragging) 0.95f else 1.0f
                    } else {
                        1f - absOff * maxScaleOff
                    },
                    animationSpec = smoothSpec,
                    label = "scale"
                )

                // Alpha memudar sedikit ketika card di-swipe jauh
                val targetAlpha by animateFloatAsState(
                    targetValue = if (isCenter) {
                        (1f - (abs(dragOffset) / 300f)).coerceIn(0.5f, 1f)
                    } else {
                        1f - absOff * 0.2f
                    },
                    animationSpec = smoothSpec,
                    label = "alpha"
                )

                val targetArcDrop by animateFloatAsState(
                    targetValue = absOff * 18f + (if (isCenter && isDragging) 8f else 0f),
                    animationSpec = smoothSpec,
                    label = "arcDrop"
                )

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .height(cardHeight)
                        .graphicsLayer {
                            rotationY = targetRot
                            scaleX = targetScale
                            scaleY = targetScale
                            translationX = targetTransX
                            translationY = targetArcDrop
                            alpha = targetAlpha
                            shadowElevation = if (isCenter) {
                                if (isDragging) 10f else 20f
                            } else 6f
                            clip = true
                            shape = RoundedCornerShape(28.dp)
                            cameraDistance = 14f * density
                        }
                        .then(
                            if (isCenter) Modifier.clickable { onCardClick(pet.id) }
                            else Modifier
                        )
                ) {
                    PetCardContent(
                        pet = pet,
                        isCenter = isCenter
                    )
                }
            }
        }

        if (pets.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(pets.size) { i ->
                    Box(
                        modifier = Modifier
                            .width(if (i == currentIndex) 24.dp else 8.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (i == currentIndex) AccentRed else ShadowDark
                            )
                            .clickable { onIndexChange(i) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PetCardContent(
    pet: Pet,
    isCenter: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .neumorphic(
                shape = RoundedCornerShape(28.dp),
                style = NeuStyle.CONVEX,
                elevation = if (isCenter) 8.dp else 4.dp
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.68f)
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
                                    "dog" -> R.drawable.ic_dog_face; "cat" -> R.drawable.ic_cat_face
                                    "rabbit" -> R.drawable.ic_rabbit_face; "bird" -> R.drawable.ic_bird
                                    else -> R.drawable.ic_paw
                                }
                            ),
                            contentDescription = pet.name,
                            modifier = Modifier.size(60.dp),
                            tint = TextPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ShadowDark.copy(alpha = 0.25f)))
                        )
                )

                if (isCenter) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .neumorphic(
                                shape = RoundedCornerShape(8.dp),
                                style = NeuStyle.CONVEX,
                                elevation = 3.dp
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = pet.category,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(32.dp)
                            .neumorphic(CircleShape, NeuStyle.CONVEX, elevation = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FavoriteBorder, null,
                            tint = AccentRed, modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = pet.name,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCenter) 20.sp else 15.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pet.breed.ifEmpty { pet.category },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (isCenter) 12.sp else 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                if (pet.gender.lowercase() == "male") Color(0xFFDBEAFE)
                                else Color(0xFFFCE7F3),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (pet.gender.lowercase() == "male") "\u2642\uFE0F" else "\u2640\uFE0F",
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = "${pet.age} thn \u00B7 ${pet.gender}",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (isCenter) 11.sp else 9.sp,
                        color = TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(SuccessGreen, CircleShape)
                )
            }
        }
    }
}
