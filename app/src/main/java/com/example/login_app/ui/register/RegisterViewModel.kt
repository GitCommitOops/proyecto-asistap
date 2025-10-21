package com.example.login_app.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.login_app.data.AuthRepository
import com.example.login_app.data.models.AuthResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Definición de los diferentes estados posibles para el registro de un usuario
sealed class RegisterState {
    object Idle : RegisterState() // Estado inicial cuando no se ha iniciado ninguna acción
    object Loading : RegisterState() // Estado cuando la solicitud de registro está en proceso
    data class Success(val response: AuthResponse) : RegisterState() // Estado cuando el registro es exitoso, incluye la respuesta de autenticación
    data class Error(val message: String) : RegisterState() // Estado cuando ocurre un error, incluye el mensaje de error
}

// ViewModel que gestiona el registro del usuario
class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {
    // Estado interno que representa el estado actual del registro
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    // Exposición del estado como StateFlow para que la UI observe los cambios
    val registerState: StateFlow<RegisterState> = _registerState

    // Función para manejar el registro del usuario
    fun register(username: String, password: String, email: String, onResult: (AuthResponse?, String?) -> Unit) {
        // Lanza la tarea de registro de manera asíncrona
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading // Cambia el estado a "Loading" antes de la solicitud
            // Llama al repositorio para hacer el registro
            repository.register(username, password, email).fold(
                onSuccess = { response ->
                    // Si la solicitud es exitosa, cambia el estado a "Success" y pasa la respuesta
                    _registerState.value = RegisterState.Success(response)
                    onResult(response, null) // Pasa la respuesta y un valor nulo de error
                },
                onFailure = { exception ->
                    // Si hay un error, cambia el estado a "Error" y pasa el mensaje de error
                    _registerState.value = RegisterState.Error(exception.message ?: "Error desconocido")
                    onResult(null, exception.message) // Pasa un valor nulo de respuesta y el mensaje de error
                }
            )
        }
    }
}

// Factory para crear instancias del ViewModel y proporcionarle el repositorio
class RegisterViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    // Método necesario para crear el ViewModel
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verifica que el modelo sea del tipo RegisterViewModel
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(repository) as T // Crea el ViewModel con el repositorio
        }
        // Si el modelo no es el esperado, lanza una excepción
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
