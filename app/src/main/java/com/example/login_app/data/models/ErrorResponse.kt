package com.example.login_app.data.models

// Esta clase representa la respuesta de error que el servidor envía cuando ocurre un problema con la solicitud.
data class ErrorResponse(
    val error: String?  // Mensaje de error que describe el problema que ocurrió en el servidor
)
