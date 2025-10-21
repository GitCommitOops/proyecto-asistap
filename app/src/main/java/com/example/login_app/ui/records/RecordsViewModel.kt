package com.example.login_app.ui.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.login_app.data.RecordRepository
import com.example.login_app.data.models.AttendanceRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecordsViewModel(private val repository: RecordRepository) : ViewModel() {

    private val _records = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val records: StateFlow<List<AttendanceRecord>> = _records

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /**
     * Obtiene los registros de asistencia por usuario, año y opcionalmente mes.
     * Si el mes no se usa en el backend, puedes filtrarlo localmente en la UI.
     */
    fun fetchRecords(userId: Int, year: Int, month: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val data = repository.getRecords(userId, year)

                // 🔹 Si se proporciona un mes, filtramos localmente
                val filteredData = if (month != null && month in 1..12) {
                    data.filter { record ->
                        val parts = record.date.split("-")
                        val recordMonth = parts.getOrNull(1)?.toIntOrNull()
                        recordMonth == month
                    }
                } else {
                    data
                }

                _records.value = filteredData
            } catch (e: Exception) {
                e.printStackTrace()
                _records.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}

