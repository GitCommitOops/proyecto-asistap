package com.example.login_app.ui.face

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.models.AttendanceRequest
import com.example.login_app.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun FaceComparinsonScreenLogin(
    onFaceVerified: (Boolean) -> Unit,  // Función para notificar si el rostro fue verificado
    username: String?,  // Nombre de usuario para la comparación
    viewModel: FaceCaptureViewModel = viewModel()  // ViewModel que contiene el estado de la UI
) {
    // Estado para manejar la imagen capturada, el estado de la captura y el resultado de la comparación
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var captureState by remember { mutableStateOf("Esperando para capturar imagen") }
    var comparisonResult by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    // Obtener el estado del ViewModel (para acceder al estado de la UI y otras funciones)
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Componente de columna que organiza los elementos de la pantalla
    Column(
        modifier = Modifier
            .fillMaxSize()  // Ocupa toda la pantalla
            .padding(16.dp),  // Padding alrededor de los elementos
        horizontalAlignment = Alignment.CenterHorizontally,  // Alineación horizontal
        verticalArrangement = Arrangement.Center  // Alineación vertical
    ) {
        // Mostrar el estado actual de la captura (como "Esperando para capturar imagen")
        Text(text = captureState)

        Spacer(modifier = Modifier.height(16.dp))  // Espacio entre elementos

        // Configuración de la cámara para tomar una foto
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        val previewView = remember { PreviewView(context) }
        var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

        // Efecto lanzado cuando cambia el resultado de la comparación
        LaunchedEffect(comparisonResult) {
            // Si los rostros coinciden, esperamos 2 segundos y notificamos la verificación
            if (comparisonResult?.contains("¡Rostros coinciden!") == true) {
                delay(2000)  // Espera de 2 segundos
                onFaceVerified(true)  // Notifica que el rostro fue verificado
            }
        }

        // Configuración de la cámara y su vinculación al ciclo de vida
        LaunchedEffect(Unit) {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build()

            // Configurar la vista previa de la cámara
            preview.setSurfaceProvider(previewView.surfaceProvider)
            imageCapture = ImageCapture.Builder().build()  // Configurar la captura de imagen

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA  // Usar la cámara frontal

            // Vincular los casos de uso de la cámara al ciclo de vida de la actividad
            runCatching {
                cameraProvider.unbindAll()  // Desvincular antes de vincular de nuevo
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            }.onFailure { exc ->
                // Log de error si la vinculación falla
                Log.e("Camera", "Use case binding failed", exc)
            }
        }

        // Vista previa de la cámara
        AndroidView(
            factory = { previewView },
            modifier = Modifier.size(300.dp)  // Tamaño de la vista previa
        )

        Spacer(modifier = Modifier.height(16.dp))  // Espacio entre elementos

        // BOTÓN ENTRADA
        Button(onClick = {
            if (!isCapturing) {
                isCapturing = true
                captureState = "Capturando imagen en 3 segundos para ENTRADA..."
                coroutineScope.launch {
                    delay(3000)
                    imageCapture?.let { capture ->
                        val executor = ContextCompat.getMainExecutor(context)
                        capture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                            @RequiresApi(Build.VERSION_CODES.O)
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = imageProxyToBitmap(image)
                                coroutineScope.launch {
                                    compareWithRegisteredFaceLogin(
                                        newImage = bitmap,
                                        context = context,
                                        viewModel = viewModel,
                                        username = username,
                                        tipo = "entrada", // <-- envio ENTRADA
                                        onResult = { result ->
                                            comparisonResult = result
                                            captureState = "Procesando comparación..."
                                        }
                                    )
                                }
                                image.close()
                                isCapturing = false
                            }

                            override fun onError(exception: ImageCaptureException) {
                                Log.e("Camera", "Image capture failed", exception)
                                captureState = "Error al capturar imagen: ${exception.message}"
                                isCapturing = false
                            }
                        })
                    } ?: run {
                        captureState = "Error: imageCapture es null"
                        isCapturing = false
                    }
                }
            }
        }) {
            Text(text = "Entrada")
        }

        // BOTÓN SALIDA
        Button(onClick = {
            if (!isCapturing) {
                isCapturing = true
                captureState = "Capturando imagen en 3 segundos para SALIDA..."
                coroutineScope.launch {
                    delay(3000)
                    imageCapture?.let { capture ->
                        val executor = ContextCompat.getMainExecutor(context)
                        capture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                            @RequiresApi(Build.VERSION_CODES.O)
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = imageProxyToBitmap(image)
                                coroutineScope.launch {
                                    compareWithRegisteredFaceLogin(
                                        newImage = bitmap,
                                        context = context,
                                        viewModel = viewModel,
                                        username = username,
                                        tipo = "salida", // <-- envio SALIDA
                                        onResult = { result ->
                                            comparisonResult = result
                                            captureState = "Procesando comparación..."
                                        }
                                    )
                                }
                                image.close()
                                isCapturing = false
                            }

                            override fun onError(exception: ImageCaptureException) {
                                Log.e("Camera", "Image capture failed", exception)
                                captureState = "Error al capturar imagen: ${exception.message}"
                                isCapturing = false
                            }
                        })
                    } ?: run {
                        captureState = "Error: imageCapture es null"
                        isCapturing = false
                    }
                }
            }
        }) {
            Text(text = "Salida")
        }
    }

        // Botón para capturar y comparar la imagen
//        Button(onClick = {
//            if (!isCapturing) {  // Si no se está capturando, iniciar la captura
//                isCapturing = true
//                captureState = "Capturando imagen en 3 segundos..."  // Estado de captura
//                coroutineScope.launch {
//                    delay(3000)  // Esperar 3 segundos antes de capturar la imagen
//                    imageCapture?.let { capture ->
//                        val executor = ContextCompat.getMainExecutor(context)
//                        capture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
//                            @RequiresApi(Build.VERSION_CODES.O)
//                            override fun onCaptureSuccess(image: ImageProxy) {
//                                // Convertir la imagen capturada a Bitmap
//                                val bitmap = imageProxyToBitmap(image)
//                                coroutineScope.launch {
//                                    // Comparar la imagen con la registrada
//                                    compareWithRegisteredFace(
//                                        newImage = bitmap,
//                                        context = context,
//                                        viewModel = viewModel,
//                                        username = username,
//                                        tipo = "entrada",
//                                        onResult = { result ->
//                                            comparisonResult = result  // Actualizar el resultado de la comparación
//                                            captureState = "Procesando comparación..."  // Estado mientras se procesa
//                                        }
//                                    )
//                                }
//                                image.close()  // Cerrar la imagen después de procesarla
//                                isCapturing = false
//                            }
//
//                            override fun onError(exception: ImageCaptureException) {
//                                // Log de error si la captura falla
//                                Log.e("Camera", "Image capture failed", exception)
//                                captureState = "Error al capturar imagen: ${exception.message}"
//                                isCapturing = false
//                            }
//                        })
//                    }
//                }
//            }
//        }) {
//            Text(text = "Capturar y Comparar")  // Texto del botón
//        }

        Spacer(modifier = Modifier.height(16.dp))  // Espacio entre elementos

        // Mostrar la imagen capturada si existe
        imageBitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Imagen Capturada",
                modifier = Modifier.size(200.dp)  // Tamaño de la imagen mostrada
            )
        }

        Spacer(modifier = Modifier.height(16.dp))  // Espacio entre elementos

        // Mostrar el resultado de la comparación si existe
        comparisonResult?.let {
            Text(
                text = it,  // Mostrar el resultado de la comparación
                style = MaterialTheme.typography.bodyLarge,
                color = if (it.contains("Rostros coinciden")) Color.Green else Color.Red,  // Color dependiendo del resultado
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center  // Alineación centrada
            )
        }
    }

@RequiresApi(Build.VERSION_CODES.O)
suspend fun compareWithRegisteredFaceLogin(
    newImage: Bitmap,
    context: Context,
    viewModel: FaceCaptureViewModel,
    username: String?, // Ya no se usará, pero puedes dejarlo si deseas
    tipo: String,
    onResult: (String) -> Unit
) {
    withContext(Dispatchers.Default) {
        try {
            // Inicializa el modelo FaceNet
            val faceNetModel = FaceNetModel.create(context)

            // Calcula el embedding del rostro capturado
            val embedding = faceNetModel.getEmbedding(newImage)
            Log.d("FaceDebug", "Embedding sample: ${embedding.take(5).joinToString()}")  // 👈 Muestra parte del embedding

            // Enviar embedding al backend para verificar si hay coincidencia
//            val response = RetrofitInstance.api.verifyEmbedding(embedding)
            val jsonObject = JSONObject().apply {
                put("embedding", JSONArray(embedding.toList()))
            }

            val mediaType = "application/json".toMediaType()
            val requestBody = jsonObject.toString().toRequestBody(mediaType)



            val response = RetrofitInstance.api.verifyEmbedding(requestBody)
            Log.d("FaceDebug", "Response: ${response.body()}")

            // Obtener fecha y hora actuales
            val zoneId = ZoneId.of("America/Lima")
            val now = LocalDateTime.now(zoneId)
            val fecha = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val hora = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))

            withContext(Dispatchers.Main) {
                if (response.isSuccessful && response.body()?.matched == true) {
                    val matchedUser = response.body()!!.username ?: "Desconocido"
                    val similarity = response.body()!!.similarity?.toFloat() ?: 0.0f

                    // Guardar sesión localmente
                    val sessionManager = SessionManager(context)
                    sessionManager.saveUsername(matchedUser)

                    // También podrías guardar token o más datos si el backend los provee

                    // Registrar asistencia si deseas
                    val referencedId = sessionManager.getReferencedId()
                    val referencedTable = sessionManager.getReferencedTable()

                    val attendanceRequest = AttendanceRequest(
                        referencedId = referencedId,
                        referencedTable = referencedTable,
                        fechaRegistro = fecha,
                        horaRegistro = hora,
                        tipo = tipo,
                    )
                    val attendanceResponse = RetrofitInstance.api.registerAttendance(attendanceRequest)

                    if (attendanceResponse.status == "success") {
                        onResult("""
                            ¡Inicio de sesión exitoso!
                            
                            ▸ Usuario: $matchedUser
                            ▸ Fecha: $fecha
                            ▸ Hora: $hora
                            ▸ Similaridad: ${String.format("%.2f", similarity)}
                            
                            Bienvenido/a.
                        """.trimIndent())

                        // También podrías llamar a una función como onLoginSuccess()
                        viewModel.registerAttendance(matchedUser, similarity, "$fecha $hora")
                    } else {
                        onResult("Error al registrar asistencia: ${attendanceResponse.status}")
                    }
                } else {
                    onResult("""
                        No se encontró coincidencia facial
                        
                        Fecha: $fecha
                        Hora: $hora
                        Intenta nuevamente.
                    """.trimIndent())
                }
            }
        } catch (e: Exception) {
            Log.e("FaceLogin", "Error completo", e)
            withContext(Dispatchers.Main) {
                onResult("Error al verificar rostro: ${e.message}")
            }
        }
    }
}


// Mantener la función imageProxyToBitmap como está
// 1. Mejora la conversión de ImageProxy a Bitmap
private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining()).also { buffer.get(it) }
    val options = BitmapFactory.Options().apply {
        inPreferredConfig = Bitmap.Config.ARGB_8888  // Máxima calidad
    }
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        ?: throw RuntimeException("Error al decodificar bitmap")

    // Rotación correcta
    val matrix = Matrix().apply {
        postRotate(image.imageInfo.rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
