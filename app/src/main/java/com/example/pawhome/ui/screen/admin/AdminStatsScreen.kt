package com.example.pawhome.ui.screen.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.model.Pet
import com.example.pawhome.data.repository.PetRepository
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val MONTH_LABELS = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
private val MONTH_NAMES = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
private val DATE_FMT = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

class AdminStatsViewModel : ViewModel() {
    private val _allPets = MutableStateFlow<List<Pet>>(emptyList())
    val allPets: StateFlow<List<Pet>> = _allPets
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth

    private val _availableYears = MutableStateFlow(listOf(Calendar.getInstance().get(Calendar.YEAR)))
    val availableYears: StateFlow<List<Int>> = _availableYears

    private val _monthlyCounts = MutableStateFlow(List(12) { 0 })
    val monthlyCounts: StateFlow<List<Int>> = _monthlyCounts

    init {
        loadPets()
    }

    fun loadPets() {
        viewModelScope.launch {
            _isLoading.value = true
            val pets = PetRepository.getAllPets()
            _allPets.value = pets.sortedByDescending { it.createdAt }

            val thisYear = Calendar.getInstance().get(Calendar.YEAR)
            val years = (pets.map { yearOf(it.createdAt) } + thisYear).distinct().sortedDescending()
            _availableYears.value = years

            recomputeMonthlyCounts()
            _isLoading.value = false
        }
    }

    fun selectMonth(month: Int) {
        _selectedMonth.value = month
        recomputeMonthlyCounts()
    }

    fun selectYear(year: Int) {
        _selectedYear.value = year
        recomputeMonthlyCounts()
    }

    fun selectDate(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
        recomputeMonthlyCounts()
    }

    private fun recomputeMonthlyCounts() {
        val year = _selectedYear.value
        val counts = IntArray(12)
        _allPets.value.forEach { pet ->
            val cal = Calendar.getInstance().apply { timeInMillis = pet.createdAt }
            if (cal.get(Calendar.YEAR) == year) {
                counts[cal.get(Calendar.MONTH)] += 1
            }
        }
        _monthlyCounts.value = counts.toList()
    }

    private fun yearOf(millis: Long): Int =
        Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.YEAR)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStatsScreen(
    onBack: () -> Unit,
    viewModel: AdminStatsViewModel = viewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val monthlyCounts by viewModel.monthlyCounts.collectAsState()
    val availableYears by viewModel.availableYears.collectAsState()
    val allPets by viewModel.allPets.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistik Hewan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            "Pengajuan hewan per bulan",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }

                    item {
                        // Month picker button
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple)
                        ) {
                            Icon(Icons.Default.DateRange, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${MONTH_NAMES[selectedMonth]} $selectedYear",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    item {
                        // Chart card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Total ${MONTH_NAMES[selectedMonth]} $selectedYear: ${monthlyCounts[selectedMonth]} hewan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1E1B2E)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                MonthlyLineChart(
                                    values = monthlyCounts,
                                    labels = MONTH_LABELS,
                                    highlightIndex = selectedMonth,
                                    lineColor = PrimaryPurple,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Unggahan Bulan ${MONTH_NAMES[selectedMonth]} $selectedYear",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E1B2E)
                        )
                    }

                    val monthPets = allPets.filter { pet ->
                        val cal = Calendar.getInstance().apply { timeInMillis = pet.createdAt }
                        cal.get(Calendar.YEAR) == selectedYear && cal.get(Calendar.MONTH) == selectedMonth
                    }

                    if (monthPets.isEmpty()) {
                        item {
                            Text(
                                "Belum ada unggahan di bulan ini.",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(monthPets) { pet ->
                            RecentUploadItem(pet)
                        }
                    }
                }
            }
        }
    }

    // DatePicker dialog untuk pilih bulan
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Calendar.getInstance().apply {
                set(selectedYear, selectedMonth, 1)
            }.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance().apply { timeInMillis = millis }
                        viewModel.selectDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState, title = null, headline = { Text("Pilih Bulan") })
        }
    }
}

@Composable
private fun RecentUploadItem(pet: Pet, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar placeholder
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(PrimaryPurple.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pet.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E1B2E)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color.Gray
                    )
                    Text(
                        text = pet.ownerName.ifEmpty { "Tidak diketahui" },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color.Gray
                    )
                    Text(
                        text = formatTime(pet.createdAt),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            // Status badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor(pet.status).copy(alpha = 0.12f)
            ) {
                Text(
                    text = pet.status.replace("_", " "),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor(pet.status)
                )
            }
        }
    }
}

private fun statusColor(status: String): Color = when (status) {
    "published" -> Color(0xFF10B981)
    "waiting_verification" -> Color(0xFFF59E0B)
    "rejected" -> Color(0xFFEF4444)
    "adopted" -> Color(0xFF3B82F6)
    else -> Color.Gray
}

private fun formatTime(millis: Long): String {
    if (millis == 0L) return "—"
    return DATE_FMT.format(Date(millis))
}

@Composable
private fun MonthlyLineChart(
    values: List<Int>,
    labels: List<String>,
    highlightIndex: Int = -1,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val maxValue = (values.maxOrNull() ?: 0).coerceAtLeast(1)

    Canvas(modifier = modifier) {
        val leftPadding = 28.dp.toPx()
        val bottomPadding = 28.dp.toPx()
        val topPadding = 10.dp.toPx()
        val chartWidth = size.width - leftPadding
        val chartHeight = size.height - bottomPadding - topPadding

        val gridSteps = 4
        val textPaint = Paint().asFrameworkPaint().apply {
            color = android.graphics.Color.GRAY
            textSize = 10.sp.toPx()
            isAntiAlias = true
        }
        for (i in 0..gridSteps) {
            val ratio = i / gridSteps.toFloat()
            val y = topPadding + chartHeight - (chartHeight * ratio)
            drawLine(
                color = Color(0xFFE8E8E8),
                start = Offset(leftPadding, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            val labelValue = (maxValue * ratio).toInt()
            drawContext.canvas.nativeCanvas.drawText(
                "$labelValue",
                0f,
                y + 4.dp.toPx(),
                textPaint
            )
        }

        if (values.isEmpty() || values.all { it == 0 }) return@Canvas

        val stepX = chartWidth / (values.size - 1).coerceAtLeast(1)

        val points = values.mapIndexed { index, value ->
            val x = leftPadding + stepX * index
            val y = topPadding + chartHeight - (chartHeight * (value / maxValue.toFloat()))
            Offset(x, y)
        }

        for (i in 0 until points.size - 1) {
            drawLine(
                color = lineColor,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        points.forEachIndexed { index, point ->
            val isHighlighted = index == highlightIndex
            drawCircle(
                color = if (isHighlighted) Color(0xFFFF6B6B) else lineColor,
                radius = if (isHighlighted) 7.dp.toPx() else 4.dp.toPx(),
                center = point
            )
            drawCircle(color = Color.White, radius = if (isHighlighted) 4.dp.toPx() else 2.dp.toPx(), center = point)
        }

        val labelPaint = Paint().asFrameworkPaint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 9.sp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        points.forEachIndexed { index, point ->
            drawContext.canvas.nativeCanvas.drawText(
                labels.getOrElse(index) { "" },
                point.x,
                size.height,
                labelPaint
            )
        }
    }
}
