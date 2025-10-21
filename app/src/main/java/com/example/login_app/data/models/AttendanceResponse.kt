package com.example.login_app.data.models

// Esta clase representa la respuesta que se recibe después de registrar la asistencia
data class AttendanceResponse(
    val status: String, // Estado de la solicitud de registro de asistencia (por ejemplo, "Éxito" o "Error")
    val message: String // Mensaje asociado al estado (por ejemplo, "Asistencia registrada correctamente" o un mensaje de error)
)
