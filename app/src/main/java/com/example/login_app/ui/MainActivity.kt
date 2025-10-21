package com.example.login_app.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.login_app.data.AuthService
import com.example.login_app.ui.biometric.FingerprintScreen
import com.example.login_app.ui.face.FaceCaptureViewModel
import com.example.login_app.ui.face.FaceComparinsonScreen
import com.example.login_app.ui.face.FaceComparinsonScreenLogin
import com.example.login_app.ui.face.FaceRegisterScreen
import com.example.login_app.ui.home.HomeScreen
import com.example.login_app.ui.homeuser.homeuser
import com.example.login_app.ui.login.LoginScreen
import com.example.login_app.ui.register.RegisterScreen
import com.example.login_app.ui.location.LocationCatchScreen
import com.example.login_app.ui.preloaded.PreloadedScreen
import com.example.login_app.ui.records.RecordsScreen
import com.example.login_app.ui.theme.LoginAppTheme
import com.example.login_app.ui.usuarios_registrados.UsuariosRegistradosScreen
import com.example.login_app.utils.SessionManager
import com.example.login_app.ui.usuarios_registrados.FormularioRegistro
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    // ViewModel para captura facial
    private val faceCaptureViewModel: FaceCaptureViewModel by viewModels()

    private lateinit var sessionManager: SessionManager

    private lateinit var apiService: AuthService

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, "Se necesita acceso a la cámara", Toast.LENGTH_LONG).show()
            }
        }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar y solicitar permisos de cámara
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // Inicializar Retrofit
        apiService = Retrofit.Builder()
            .baseUrl("https://tu-api.com/") // Cambiar por la URL real
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthService::class.java)

        // Inicializar SessionManager
        sessionManager = SessionManager(this)

        setContent {
            LoginAppTheme {
                val navController = rememberNavController()

                val startDestination = if (sessionManager.isLoggedIn()) {
                    when (sessionManager.getRole()) {
                        "admin" -> "HomeScreen"
                        else -> "homeuser"
                    }
                } else {
                    "login"
                }

                NavHost(navController = navController, startDestination = startDestination) {

                    composable("precargado") { PreloadedScreen() }

                    composable("login") { LoginScreen(navController, sessionManager) }

                    composable("register") { RegisterScreen(navController, sessionManager) }

                    composable("HomeScreen") {
                        HomeScreen(navController, sessionManager.getUsername())
                    }

                    composable("homeuser") {
                        homeuser(navController, sessionManager.getUsername())
                    }

                    composable("records") {
                        val context = LocalContext.current
                        RecordsScreen(context)
                    }


//                    composable("huella") {
//                        FingerprintScreen(
//                            onSuccess = {
//                                navController.navigate("location_catch") {
//                                    popUpTo("homeuser") { inclusive = false }
//                                }
//                            },
//                            onCancel = { navController.popBackStack() }
//                        )
//                    }

                    composable("location_catch") {
                        LocationCatchScreen(
                            context = this@MainActivity,
                            tipo = "General",
                            onLocationVerified = { success ->
                                if (success) {
                                    navController.navigate("records")
                                }
                            }
                        )
                    }

//                  agregado de la entrada--------------------------------
                    composable("location_catch/entrada") {
                        LocationCatchScreen(
                            context = this@MainActivity,
                            tipo = "Entrada",
                            onLocationVerified = { success ->
                                if (success) {
                                    navController.navigate("comparisonFace")
                                }
                            }
                        )
                    }
//                  agregado de la salida----------------------------------
                    composable("location_catch/salida") {
                        LocationCatchScreen(
                            context = this@MainActivity,
                            tipo = "Salida",
                            onLocationVerified = { success ->
                                if (success) {
                                    navController.navigate("comparisonFace")
                                }
                            }
                        )
                    }

                    composable("comparisonFace") {
                        FaceComparinsonScreen(
                            username = sessionManager.getUsername(),
                            onFaceVerified = { success ->
                                if (success) {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable("comparisonFaceLogin") {
                        FaceComparinsonScreenLogin(
                            username = sessionManager.getUsername(),
                            onFaceVerified = { success ->
                                if (success) {
                                    navController.navigate("home") {
                                        popUpTo("comparisonFace") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable("faceRegister") {
                        FaceRegisterScreen(
                            navController = navController,
                            onCancel = { navController.popBackStack() },
                            onSave = { bitmap ->
                                val userId =
                                    navController.previousBackStackEntry?.savedStateHandle?.get<String>(
                                        "userId"
                                    ) ?: ""
                                Log.d("FaceRegister", "Guardando facial para ID: $userId")
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("visualizar_usuario") {
                        UsuariosRegistradosScreen(navController)
                    }

                    composable("agregar_usuario") {
                        FormularioRegistro(
                            navController = navController,
                            onSave = {
                                Toast.makeText(
                                    navController.context,
                                    "Registro exitoso",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.popBackStack()
                            },
                            onCancel = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

