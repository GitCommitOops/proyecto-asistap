package com.example.login_app.ui.records

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.RecordRepository
import com.example.login_app.data.models.AttendanceRecord
import com.example.login_app.ui.location.getUserId
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecordsScreen(context1: Context) {

    val context = LocalContext.current
    val userId = getUserId(context) ?: -1

    val api = RetrofitInstance.api
    val repository = RecordRepository(api)
    val viewModel: RecordsViewModel = viewModel(factory = RecordsViewModelFactory(repository))
    var selectedYear by remember { mutableStateOf(2025) }
    var selectedMonth by remember { mutableStateOf("Todos") }

    LaunchedEffect(selectedYear) {
        viewModel.fetchRecords(userId, selectedYear)
    }

    val records by viewModel.records.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val accentColor = Color(0xFF0078D7)
    val months = listOf(
        "Todos", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Historial de Asistencias",
            style = MaterialTheme.typography.titleLarge.copy(
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Selección de año y mes
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Año", color = accentColor)
                DropdownYearSelector(selectedYear, accentColor) { selectedYear = it }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Mes", color = accentColor)
                DropdownMonthSelector(selectedMonth, months, accentColor) {
                    selectedMonth = it
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
            }
        } else {
            // Filtramos por mes antes de mostrar
            val filteredRecords = if (selectedMonth == "Todos") {
                records
            } else {
                val monthIndex = months.indexOf(selectedMonth)
                records.filter { record ->
                    val parts = record.date.split("-")
                    val recordMonth = parts.getOrNull(1)?.toIntOrNull() ?: 0
                    recordMonth == monthIndex
                }
            }
            AttendanceRecordTable(filteredRecords, accentColor)
        }
    }
}

@Composable
fun DropdownYearSelector(
    selectedYear: Int,
    accentColor: Color,
    onYearSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }, colors = ButtonDefaults.buttonColors(accentColor)) {
            Text(selectedYear.toString(), color = Color.White)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (2023..2025).forEach { year ->
                DropdownMenuItem(
                    text = { Text(year.toString(), color = accentColor) },
                    onClick = {
                        onYearSelected(year)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DropdownMonthSelector(
    selectedMonth: String,
    months: List<String>,
    accentColor: Color,
    onMonthSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }, colors = ButtonDefaults.buttonColors(accentColor)) {
            Text(selectedMonth, color = Color.White)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            months.forEach { month ->
                DropdownMenuItem(
                    text = { Text(month, color = accentColor) },
                    onClick = {
                        onMonthSelected(month)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun AttendanceRecordTable(records: List<AttendanceRecord>, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Fecha", fontWeight = FontWeight.Bold, color = accentColor)
                Text("Hora", fontWeight = FontWeight.Bold, color = accentColor)
                Text("Tipo", fontWeight = FontWeight.Bold, color = accentColor)
            }

            Divider(Modifier.padding(vertical = 8.dp), color = accentColor.copy(alpha = 0.5f))

            LazyColumn {
                items(records) { record ->
                    val timeColor = getArrivalColor(record.time, record.type)

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(record.date, color = accentColor)
                        Text(record.time, color = timeColor, fontWeight = FontWeight.Bold)
                        Text(record.type, color = accentColor)
                    }
                }
            }
        }
    }
}

// 💡 Función que define el color según hora y tipo de turno
fun getArrivalColor(timeString: String, type: String): Color {
    return try {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val arrivalTime = sdf.parse(timeString)

        // Hora de referencia según tipo de turno
        val referenceTime = when (type.lowercase(Locale.getDefault())) {
            "mañana" -> sdf.parse("08:00")
            "tarde" -> sdf.parse("15:00")
            "noche" -> sdf.parse("22:00")
            else -> sdf.parse("08:00") // valor por defecto
        }

        val diffMinutes = ((arrivalTime.time - referenceTime.time) / (1000 * 60)).toInt()

        when {
            diffMinutes <= 0 -> Color(0xFF4CAF50) // Verde — a tiempo o antes
            diffMinutes in 1..5 -> Color(0xFFFFEB3B) // Amarillo — leve tardanza
            else -> Color(0xFFF44336) // Rojo — tardanza
        }
    } catch (e: Exception) {
        Color.Black
    }
}

