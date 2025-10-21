package com.example.login_app.ui.login

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.login_app.data.AuthRepository
import com.example.login_app.ui.login.UbicacionWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(
        val token: String,
        val username: String,
        val rol: String,
        val referencedId: Int,
        val referencedTable: String
    ) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    application: Application,
    private val repository: AuthRepository
) : AndroidViewModel(application) {

    private val appContext = getApplication<Application>()

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val context = application.applicationContext




    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                repository.login(username, password).fold(
                    onSuccess = { response ->
                        val sharedPref = context.getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("access_token", response.access)
                            putInt("user_id", response.referencedId ?: -1)
                            apply()
                        }
                        iniciarCapturaUbicacion()

                        _loginState.value = LoginState.Success(
                            token = response.access ?: "",
                            username = response.username ?: "",
                            rol = response.rol ?: "",
                            referencedId = response.referencedId ?: 0,
                            referencedTable = response.referencedTable ?: ""
                        )
                    },
                    onFailure = { exception ->
                        _loginState.value = LoginState.Error(exception.message ?: "Error desconocido")
                    }
                )
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Error desconocido")
                Log.e("LoginError", "Error en login: ${e.message}")
            }


        }
    }

    fun iniciarCapturaUbicacion() {
        val workRequest = PeriodicWorkRequestBuilder<UbicacionWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ubicacion_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    fun detenerCapturaUbicacion() {
        WorkManager.getInstance(context).cancelUniqueWork("ubicacion_worker")
    }
}

class LoginViewModelFactory(
    private val application: Application,
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


//
//import android.util.Log
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import androidx.lifecycle.viewModelScope
//import com.example.login_app.data.AuthRepository
//import com.example.login_app.data.models.AuthResponse
//import com.example.login_app.utils.SessionManager
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.launch
//import android.app.Application
//import androidx.work.*
//
//sealed class LoginState {
//    object Idle : LoginState() // Asegúrate de tener este estado si lo usas al inicio
//    object Loading : LoginState()
//    data class Success(
//        val token: String,
//        val username: String,
//        val rol: String, // <-- AÑADIDO: rol del usuario
//        val referencedId: Int,  // <-- Agregado: ID referenciado
//        val referencedTable: String  // <-- Agregado: Tabla referenciada
//    ) : LoginState()
//    data class Error(val message: String) : LoginState()
//}
//
//// ViewModel encargado de la lógica de negocio del login
//class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
//
//    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
//    val loginState: StateFlow<LoginState> = _loginState
//
//    // Función para realizar el login
//    fun login(username: String, password: String) {
//        viewModelScope.launch {
//            _loginState.value = LoginState.Loading
//            try {
//                repository.login(username, password).fold(
//                    onSuccess = { response ->
//                        _loginState.value = LoginState.Success(
//                            token = response.access ?: "",
//                            username = response.username ?: "",
//                            rol = response.rol ?: "", // <-- AÑADIDO: obtiene el rol de la respuesta
//                            referencedId = response.referencedId ?: 0,  // Usa 0 si el id referenciado es null
//                            referencedTable = response.referencedTable ?: ""  // Usa "" si la tabla referenciada es null
//                        )
//                    },
//                    onFailure = { exception ->
//                        _loginState.value = LoginState.Error(
//                            exception.message ?: "Error desconocido"
//                        )
//                    }
//                )
//            } catch (e: Exception) {
//                _loginState.value = LoginState.Error(e.message ?: "Error desconocido")
//                Log.e("LoginError", "Error en login: ${e.message}")
//            }
//        }
//    }
//}
//
//// Factory para instanciar el ViewModel
//class LoginViewModelFactory(
//    private val repository: AuthRepository
//) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return LoginViewModel(repository) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}
