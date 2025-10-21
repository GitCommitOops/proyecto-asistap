package com.example.login_app.data.models

//Esta clase representa la solicitud para registrar la asistencia de un usuario
//data class AttendanceRequest(
//    val username: String, // Nombre de usuario del que está registrando la asistencia
//    val fecha_registro: String, // Fecha en la que se registra la asistencia
//    val hora_registro: String // Hora en la que se registra la asistencia
//)

data class AttendanceRequest(
    val id: Int? = null,  // Puedes dejarlo nulo si lo autogenera el backend
    val referencedId: Int,               // ID del usuario o admin
    val referencedTable: String,         // "usuarios" o "admin" por ejemplo
    val fechaRegistro: String,
    val horaRegistro: String,
    val tipo: String
)
