package com.example.login_app.data

import com.example.login_app.RetrofitInstance
import com.example.login_app.data.models.AttendanceRecord

class RecordRepository(api1: AuthService) {

    private val api = RetrofitInstance.api  // ApiService configurado en RetrofitInstance

    suspend fun getRecords(userId: Int, year: Int, month: Int? = null): List<AttendanceRecord> {
        return try {
            api.getAttendanceRecords(userId, year, month)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}