package com.example.login_app.ui.usuarios_registrados



import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.EmbeddingRequest
import com.example.login_app.data.models.FaceEmbeddingRequest
import com.example.login_app.data.models.Usuario
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UsuarioRegistroViewModel : ViewModel() {
    // Estados del formulario
    var nombre by mutableStateOf("")
    var apellidos by mutableStateOf("")
    var fechaNacimiento by mutableStateOf("")
    var edad by mutableStateOf("")
    var celular by mutableStateOf("")
    var contraseña by mutableStateOf("")
    var correo by mutableStateOf("")
    var horario by mutableStateOf("")
    var equipo by mutableStateOf("")

    // Estados de UI
    var passwordVisible by mutableStateOf(false)
    var expandedHorario by mutableStateOf(false)
    var expandedEquipo by mutableStateOf(false)
    var datosGuardados by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var faceEmbedding by mutableStateOf<String?>(null)
    var idUsuario by mutableStateOf("")
        private set

    // Constantes
    val horarios = listOf("Mañana", "Tarde")
    val equipos = listOf("Diseño Gráfico", "Marketing", "Ciberseguridad")
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun formatDateToMySQL(date: String): String {
        return try {
            val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val parsedDate = inputFormat.parse(date)
            outputFormat.format(parsedDate)
        } catch (e: Exception) {
            ""
        }
    }

    fun registrarUsuario(navController: NavHostController, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                isLoading = true
                datosGuardados = false // Resetear al iniciar

                // Validación básica de campos requeridos
                if (nombre.isBlank() || apellidos.isBlank() || correo.isBlank()) {
                    errorMessage = "Complete los campos obligatorios"
                    return@launch
                }

                val fechaMySQL = formatDateToMySQL(fechaNacimiento).takeIf { it.isNotEmpty() }
                    ?: throw Exception("Formato de fecha inválido")

                val usuario = Usuario(
                    id = 0,
                    foto = "",
                    nombre = nombre,
                    apellidos = apellidos,
                    edad = edad,
                    celular = celular,
                    horario = horario,
                    correo = correo,
                    contraseña = contraseña,
                    fechaNacimiento = fechaMySQL,
                    equipo = equipo,
                    registro_facial = faceEmbedding ?: ""
                )

                val response = RetrofitInstance.api.registrarUsuario(usuario)

                if (response.isSuccessful) {
                    val authResponse = response.body()

                    if (authResponse?.success == true) {
                        val userId = authResponse.id ?: throw Exception("ID no recibido")

                        Log.d("REGISTRO", "Registro exitoso. ID: $userId")

                        // Guardar estado IMPORTANTE
                        idUsuario = userId.toString()
                        datosGuardados = true
                        onSuccess()

                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            key = "id",
                            value = userId.toString()
                        )

                        // Navegación o callback
                        onSuccess()
                    } else {
                        throw Exception(authResponse?.error ?: "Error en el registro")
                    }
                } else {
                    throw Exception("Error HTTP: ${response.code()}")
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
                datosGuardados = false
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun guardarEmbedding(userId: Int, embedding: String): Boolean {
        return try {
            val response = RetrofitInstance.api.guardarEmbedding(
                FaceEmbeddingRequest(userId, embedding)
            )
            response.isSuccessful && response.body()?.success == true
        } catch (e: Exception) {
            false
        }
    }

}