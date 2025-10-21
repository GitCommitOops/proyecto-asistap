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
//import com.example.login_app.ui.face.compareWithRegisteredFace
import com.example.login_app.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun FaceComparinsonScreen(
    onFaceVerified: (Boolean) -> Unit,  // Función para notificar si el rostro fue verificado
    username: String?, // Nombre de usuario para la comparación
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
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.CenterHorizontally)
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
                                    compareWithRegisteredFace(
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
                                    compareWithRegisteredFace(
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
//                captureState = "Capturando imagen en 3 segundos de ENTRADA..."  // Estado de captura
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
suspend fun compareWithRegisteredFace(
    newImage: Bitmap,  // Imagen capturada recientemente
    context: Context,  // Contexto para acceder a recursos y servicios
    viewModel: FaceCaptureViewModel,  // ViewModel que contiene el estado de la UI y lógica
    username: String?, // Nombre de usuario para la comparación
    tipo: String,
    onResult: (String) -> Unit  // Función callback que se ejecuta con el resultado de la comparación
) {
    // Ejecutamos la lógica en un hilo de trabajo separado para no bloquear el hilo principal
    withContext(Dispatchers.Default) {
        try {
            // Obtener la imagen registrada previamente desde el ViewModel
            val registeredImage = viewModel.getRegisteredFaceImage()

            // Si no existe una imagen registrada, informamos al usuario
            if (registeredImage == null) {
                withContext(Dispatchers.Main) {
                    onResult("No se encontró imagen registrada previamente")  // Resultado de error
                }
                return@withContext
            }

            // Inicializar el modelo FaceNet para la comparación de rostros
            val faceNetModel = FaceNetModel.create(context)
            // Compara la imagen registrada con la nueva imagen capturada
            val similarity = faceNetModel.compareImages(registeredImage, newImage)

            // Obtener la fecha y hora actual en la zona horaria de Perú
            val peruZoneId = ZoneId.of("America/Lima")
            val currentDateTime = LocalDateTime.now(peruZoneId)
            val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

            val currentDate = currentDateTime.format(dateFormatter)
            val currentTime = currentDateTime.format(timeFormatter)

            // Obtener el usuario actual desde SessionManager (puede ser el nombre de usuario guardado)
            val sessionManager = SessionManager(context)
            val currentUser = sessionManager.getUsername() ?: "Usuario Desconocido"
            val locationVerified = "Ubicación Verificada"

            // Ejecutar en el hilo principal para actualizar la UI con el resultado
            withContext(Dispatchers.Main) {
                val resultMessage = if (similarity > FaceNetModel.SIMILARITY_THRESHOLD) {
                    try {

                        // Si los rostros coinciden, registrar la asistencia
                        val sessionManager = SessionManager(context)
                        val referencedId = sessionManager.getReferencedId()
                        val referencedTable = sessionManager.getReferencedTable()

                        val attendanceRequest = AttendanceRequest(
                            referencedId = referencedId,
                            referencedTable = referencedTable,
                            fechaRegistro = currentDate,
                            horaRegistro = currentTime,
                            tipo = tipo,
                        )
//                        val attendanceRequest = AttendanceRequest(
//                            username = currentUser,
//                            fecha_registro = currentDate,
//                            hora_registro = currentTime
//                        )

                        // Realizar la solicitud para registrar la asistencia en el servidor (Django)
                        val response = RetrofitInstance.api.registerAttendance(attendanceRequest)

                        // Verificar si la solicitud fue exitosa
                        if (response.status == "success") {
                            """
                            ¡Rostros coinciden!
                             
                            Detalles del Registro:
                            ▸ Usuario: $currentUser
                            ▸ Fecha de Registro: $currentDate
                            ▸ Hora de Registro: $currentTime
                            ▸ Similaridad: ${String.format("%.2f", similarity)}
                             
                            Estado de Verificaciones:
                            ▸ Localización: ✅ $locationVerified
                            ▸ Reconocimiento Facial: ✅ Verificado
                             
                            Asistencia Registrada Exitosamente
                            """.trimIndent()
                        } else {
                            """
                            Error al registrar la asistencia
                             
                            Detalles del Intento:
                            ▸ Usuario: $currentUser
                            ▸ Fecha de Registro: $currentDate
                            ▸ Hora de Registro: $currentTime
                             
                            Por favor, intente nuevamente
                            """.trimIndent()
                        }
                    } catch (e: Exception) {
                        // Si ocurre un error al registrar la asistencia, mostrar mensaje de error
                        Log.e("Attendance", "Error al registrar asistencia", e)
                        """
                        Error al conectar con el servidor
                         
                        Detalles del Intento:
                        ▸ Usuario: $currentUser
                        ▸ Fecha de Registro: $currentDate
                        ▸ Hora de Registro: $currentTime
                         
                        Por favor, intente nuevamente
                        Error: ${e.message}
                        """.trimIndent()
                    }
                } else {
                    // Si los rostros no coinciden, mostrar mensaje correspondiente
                    """
                    Los rostros no coinciden
                    
                    Detalles del Intento:
                    ▸ Usuario: $currentUser
                    ▸ Fecha de Registro: $currentDate
                    ▸ Hora de Registro: $currentTime
                    ▸ Similaridad: ${String.format("%.2f", similarity)}
                    
                    Estado de Verificaciones:
                    ▸ Localización: ✅ $locationVerified
                    ▸ Reconocimiento Facial: ❌ No Verificado
                    
                    Por favor, intente nuevamente
                    """.trimIndent()
                }

                // Enviar el mensaje del resultado al callback
                onResult(resultMessage)

                // Si los rostros coinciden, registrar la asistencia en el ViewModel
                if (similarity > FaceNetModel.SIMILARITY_THRESHOLD) {
                    viewModel.registerAttendance(
                        currentUser,
                        similarity,
                        "$currentDate $currentTime",

                    )
                }
            }
        } catch (e: Exception) {
            // En caso de error en la comparación, capturamos la excepción
            val peruZoneId = ZoneId.of("America/Lima")
            val currentDateTime = LocalDateTime.now(peruZoneId)
            val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

            val currentDate = currentDateTime.format(dateFormatter)
            val currentTime = currentDateTime.format(timeFormatter)

            // Obtener el usuario actual desde SessionManager
            val sessionManager = SessionManager(context)
            val currentUser = sessionManager.getUsername() ?: "Usuario Desconocido"

            // Log de error
            Log.e("FaceComparison", "Error durante la comparación", e)

            // Notificar el error en la interfaz de usuario
            withContext(Dispatchers.Main) {
                onResult(""" 
                    Error en la comparación: ${e.message}
                    
                    Detalles del Error:
                    ▸ Usuario: $currentUser
                    ▸ Fecha de Registro: $currentDate
                    ▸ Hora de Registro: $currentTime
                    
                    Estado de Verificaciones:
                    ▸ Localización: ✅ Verificada
                    ▸ Reconocimiento Facial: ❌ Error en la verificación
                """.trimIndent())
            }
        }
    }
}

// Mantener la función imageProxyToBitmap como está
private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    // Obtener la rotación de la imagen
    val rotation = image.imageInfo.rotationDegrees

    // Decodificar el array de bytes en un bitmap
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

    // Crear una matriz para rotar la imagen si es necesario
    val matrix = Matrix()
    matrix.postRotate(rotation.toFloat())

    // Rotar el bitmap si es necesario y retornarlo
    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true
    )
}