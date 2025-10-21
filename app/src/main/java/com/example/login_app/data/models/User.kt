package com.example.login_app.data.models

// Esta clase representa un usuario en la aplicación.
data class User(
    val id: Int,          // Identificador único del usuario, generalmente asignado por la base de datos
    val username: String, // Nombre de usuario del usuario
    val email: String     // Correo electrónico del usuario
)
