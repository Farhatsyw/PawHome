package com.example.pawhome.ui.screen.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

private val MONTH_LABELS_SHORT = listOf("J","F","M","A","M","J","J","A","S","O","N","D")
private val MONTH_LABELS_FULL  = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")

class AdminDashboardViewModel : ViewModel() {

    // ── logout ────────────────────────────────────────────────────────────
    fun logout() { AuthRepository.logout() }

    // ── inline stats (chart) ──────────────────────────────────────────────
    private val _allPets        = MutableStateFlow<List<Pet>>(emptyList())
    private val _statsLoading   = MutableStateFlow(false)
    val statsLoading: StateFlow<Boolean> = _statsLoading

    private val _selectedYear   = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear

    private val _availableYears = MutableStateFlow(listOf(Calendar.getInstance().get(Calendar.YEAR)))
    val availableYears: StateFlow<List<Int>> = _availableYears

    private val _monthlyCounts  = MutableStateFlow(List(12) { 0 })
    val monthlyCounts: StateFlow<List<Int>> = _monthlyCounts

    init { loadStats() }

    fun loadStats() {
        viewModelScope.launch {
            _statsLoading.value = true
            val pets = PetRepository.getAllPets()
            _allPets.value = pets

            val thisYear = Calendar.getInstance().get(Calendar.YEAR)
            val years = (pets.map { yearOf(it.createdAt) } + thisYear)
                .distinct().sortedDescending()
            _availableYears.value = years
            recomputeMonthlyCounts()
            _statsLoading.value = false
        }
    }

    fun selectYear(year: Int) {
        _selectedYear.value = year
        recomputeMonthlyCounts()
    }

    private fun recomputeMonthlyCounts() {
        val year = _selectedYear.value
        val counts = IntArray(12)
        _allPets.value.forEach { pet ->
            val cal = Calendar.getInstance().apply { timeInMillis = pet.createdAt }
            if (cal.get(Calendar.YEAR) == year) counts[cal.get(Calendar.MONTH)] += 1
        }
        _monthlyCounts.value = counts.toList()
    }

    private fun yearOf(millis: Long) =
        Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.YEAR)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateToPetManagement: () -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToAdoptions: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToSubmitPet: () -> Unit,
    onNavigateToCommunityChat: () -> Unit,
    onLogout: () -> Unit,
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val statsLoading   by viewModel.statsLoading.collectAsState()
    val selectedYear   by viewModel.selectedYear.collectAsState()
    val monthlyCounts  by viewModel.monthlyCounts.collectAsState()
    val availableYears by viewModel.availableYears.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Panel Admin", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Surface(
                            color = PrimaryPurple.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "ADMIN",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = Color(0xFFFF5E5E))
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Welcome Card ──────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(com.example.pawhome.ui.theme.GradientStart, com.example.pawhome.ui.theme.DeepPurple)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Halo Admin! 👋",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Kelola hewan, verifikasi pengajuan, dan pantau adopsi",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // ── Inline Statistics Chart ───────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Statistik Hewan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF1E1B2E)
                            )
                            Text(
                                "Pengajuan hewan per bulan",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        TextButton(onClick = onNavigateToStats) {
                            Text("Detail", color = PrimaryPurple, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (statsLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        // Year selector dropdown
                        var yearExpanded by remember { mutableStateOf(false) }
                        Box {
                            OutlinedTextField(
                                value = selectedYear.toString(),
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                modifier = Modifier.width(140.dp).clickable { yearExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            DropdownMenu(
                                expanded = yearExpanded,
                                onDismissRequest = { yearExpanded = false }
                            ) {
                                availableYears.forEach { year ->
                                    DropdownMenuItem(
                                        text = { Text(year.toString()) },
                                        onClick = {
                                            viewModel.selectYear(year)
                                            yearExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Total $selectedYear: ${monthlyCounts.sum()} hewan",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF1E1B2E)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Compact line chart
                        DashboardLineChart(
                            values = monthlyCounts,
                            labels = MONTH_LABELS_SHORT,
                            lineColor = PrimaryPurple,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                    }
                }
            }

            // ── Management section ────────────────────────────────────────
            Text(
                text = "Menu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E1B2E)
            )

            AdminMenuCard(
                title = "Verifikasi Hewan",
                subtitle = "Setujui atau tolak pengajuan hewan baru",
                icon = Icons.Default.CheckCircle,
                iconBg = Color(0xFFFFB347).copy(alpha = 0.15f),
                iconTint = Color(0xFFFFB347),
                onClick = onNavigateToVerification
            )

            AdminMenuCard(
                title = "Kelola Hewan",
                subtitle = "Lihat, edit, atau hapus daftar hewan",
                icon = Icons.Default.List,
                iconBg = PrimaryPurple.copy(alpha = 0.15f),
                iconTint = PrimaryPurple,
                onClick = onNavigateToPetManagement
            )

            AdminMenuCard(
                title = "Pengajuan Adopsi",
                subtitle = "Tinjau dan kelola aplikasi adopsi",
                icon = Icons.Default.Email,
                iconBg = Color(0xFF2ECC71).copy(alpha = 0.15f),
                iconTint = Color(0xFF2ECC71),
                onClick = onNavigateToAdoptions
            )

            AdminMenuCard(
                title = "Daftar Pengguna",
                subtitle = "Kelola pengguna dan peran mereka",
                icon = Icons.Default.AccountBox,
                iconBg = Color(0xFF87CEEB).copy(alpha = 0.15f),
                iconTint = Color(0xFF87CEEB),
                onClick = onNavigateToUsers
            )

            AdminMenuCard(
                title = "Statistik Hewan",
                subtitle = "Rincian bulanan per tahun",
                icon = Icons.Default.BarChart,
                iconBg = Color(0xFFFF8A65).copy(alpha = 0.15f),
                iconTint = Color(0xFFFF8A65),
                onClick = onNavigateToStats
            )

            AdminMenuCard(
                title = "Upload Hewan",
                subtitle = "Upload hewan langsung terbit tanpa verifikasi",
                icon = Icons.Default.AddCircle,
                iconBg = Color(0xFF7B61FF).copy(alpha = 0.15f),
                iconTint = Color(0xFF7B61FF),
                onClick = onNavigateToSubmitPet
            )

            AdminMenuCard(
                title = "Chat Komunitas",
                subtitle = "Kirim pengumuman ke semua pengguna",
                icon = Icons.Default.Chat,
                iconBg = Color(0xFF3B82F6).copy(alpha = 0.15f),
                iconTint = Color(0xFF3B82F6),
                onClick = onNavigateToCommunityChat
            )
        }
    }
}

// ── Compact line chart for dashboard ─────────────────────────────────────────
@Composable
private fun DashboardLineChart(
    values: List<Int>,
    labels: List<String>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val maxValue = (values.maxOrNull() ?: 0).coerceAtLeast(1)

    Canvas(modifier = modifier) {
        val leftPadding   = 24.dp.toPx()
        val bottomPadding = 22.dp.toPx()
        val topPadding    = 8.dp.toPx()
        val chartWidth    = size.width - leftPadding
        val chartHeight   = size.height - bottomPadding - topPadding

        // Grid lines
        val textPaint = Paint().asFrameworkPaint().apply {
            color = android.graphics.Color.GRAY
            textSize = 9.sp.toPx()
            isAntiAlias = true
        }
        for (i in 0..3) {
            val ratio = i / 3f
            val y = topPadding + chartHeight - (chartHeight * ratio)
            drawLine(
                color = Color(0xFFE8E8E8),
                start = Offset(leftPadding, y),
                end   = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            val lv = (maxValue * ratio).toInt()
            drawContext.canvas.nativeCanvas.drawText("$lv", 0f, y + 3.dp.toPx(), textPaint)
        }

        if (values.isEmpty() || values.all { it == 0 }) return@Canvas

        val stepX = chartWidth / (values.size - 1).coerceAtLeast(1)
        val points = values.mapIndexed { index, value ->
            val x = leftPadding + stepX * index
            val y = topPadding + chartHeight - (chartHeight * (value / maxValue.toFloat()))
            Offset(x, y)
        }

        // Line
        for (i in 0 until points.size - 1) {
            drawLine(
                color = lineColor,
                start = points[i],
                end   = points[i + 1],
                strokeWidth = 2.5.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        // Dots
        points.forEach { p ->
            drawCircle(color = lineColor,    radius = 3.5.dp.toPx(), center = p)
            drawCircle(color = Color.White,  radius = 1.8.dp.toPx(), center = p)
        }

        // X labels
        val labelPaint = Paint().asFrameworkPaint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 8.5.sp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        points.forEachIndexed { index, p ->
            drawContext.canvas.nativeCanvas.drawText(
                labels.getOrElse(index) { "" },
                p.x,
                size.height,
                labelPaint
            )
        }
    }
}

@Composable
fun AdminMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color = PrimaryPurple.copy(alpha = 0.1f),
    iconTint: Color = PrimaryPurple,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(iconBg, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title,    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1B2E))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF8A8597))
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
    }
}