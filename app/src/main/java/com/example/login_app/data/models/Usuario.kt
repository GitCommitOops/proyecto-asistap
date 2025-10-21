package com.example.login_app.data.models
//RAMA ACTUALIZADA
data class Usuario(
    val id: Int,  // El cliente no envía este valor (lo asigna el servidor)
    val foto: String = "",
    val nombre: String,
    val apellidos: String,
    val edad: String,  // O Int según tu necesidad
    val celular: String,
    val horario: String,
    val correo: String,
    val contraseña: String,  // Se envía en texto plano (el servidor hace hash)
    val fechaNacimiento: String, // Formato: "YYYY-MM-DD"
    val equipo: String,
    val registro_facial: String = ""
)
data class RegistroResponse(
    val success: Boolean,
    val id: Int?,  // Asegúrate que se llama igual que en el JSON
    val message: String? = null  // Opcional para errores
)



//data class Usuario(
//    val id: String = "",  // ← Agregado aquí (puede ser String o Int según tu BD)
//    val nombre: String,
//    val apellidos: String,
//    val fechaNacimiento: String,
//    val edad: String,
//    val celular: String,
//    val horario: String,
//    val correo: String,
//    val contraseña: String,
//    val equipo: String,
//    val foto: String = "",
//    val registro_facial: String = ""
//)


//
//data class Usuario(
//    val nombre: String,
//    val apellidos: String,
//    val fechaNacimiento: String,  // Cambiado de fecha_nacimiento
//    val edad: String,
//    val celular: String,
//    val horario: String,
//    val correo: String,
//    val contraseña: String,
//    val equipo: String,
//    val foto: String = "",                // Valor por defecto
//    val registro_facial: String = ""      // Valor por defecto
//)