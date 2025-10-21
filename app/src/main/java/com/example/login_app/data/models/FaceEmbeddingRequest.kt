package com.example.login_app.data.models

data class FaceEmbeddingRequest(
    val id: Int,            // Asegúrate de que coincida con lo que espera tu backend
    val registro_facial: String  // El embedding facial como String
)

//data class FaceEmbeddingRequest(
//    val id: String,             // ID del usuario registrado
//    val registro_facial: String // Embedding facial
//)