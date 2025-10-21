package com.example.login_app.data.models

// Esta clase representa la solicitud de autenticación, que se envía al servidor para iniciar sesión o registrar un usuario
// Para Login
data class AuthLoginRequest(
    val username: String,
    val password: String
)

// Para Registro
data class AuthRegisterRequest(
    val username: String,
    val password: String,
    val email: String
)

