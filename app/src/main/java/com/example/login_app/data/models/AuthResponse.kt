package com.example.login_app.data.models

// Esta clase representa la respuesta de autenticación que el servidor envía después de que el usuario intenta iniciar sesión o registrarse
data class AuthResponse(
    val success: Boolean? = null,  // Nuevo campo para coincidir con la respuesta
    val id: Int? = null,          // Nuevo campo para el ID
    val access: String? = null,   // Token JWT (opcional si no siempre viene)
    val refresh: String? = null,  // Token de refresco (opcional)
    val username: String? = null,
    val rol: String? = null,
    val error: String? = null,
    val user_id: Int? = null,     // Puedes usar id o user_id, pero mantén consistencia
    val referencedId: Int? = null,         // ID referenciado (por ejemplo, de la tabla correspondiente)
    val referencedTable: String? = null
)


//data class AuthResponse(
//    val access: String? = null,  // Token JWT de acceso que se utiliza para realizar solicitudes autenticadas
//    val refresh: String? = null, // Token de refresco que se puede usar para obtener un nuevo token de acceso cuando el anterior expire
//    val username: String? = null, // Nombre de usuario del usuario autenticado
//    val rol: String? = null, // <-- Aquí agregamos el rol del usuario (admin, usuario, etc.)
//    val error: String? = null, // Mensaje de error en caso de que la autenticación o registro falle
//    val user_id: Int? = null // ID del usuario autenticado
//)

