package com.example.login_app.data.models

data class AttendanceRecordResponse(
    val success: Boolean,
    val year: Int,
    val records: List<AttendanceRecord>
)

data class AttendanceRecord(
    val id: Int,
    val user_id: Int,
    val date: String,
    val time: String,
    val type: String // Entrada / Salida
)
