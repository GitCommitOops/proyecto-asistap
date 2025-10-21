package com.example.login_app.ui.face

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import android.widget.Toast
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.login_app.RetrofitInstance
import com.example.login_app.data.models.FaceEmbeddingRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.app.Application

@Composable
fun FaceRegisterScreen(
    navController: NavController,
    onCancel: () -> Unit,
    onSave: (Bitmap) -> Unit,
    viewModel: FaceCaptureViewModel = viewModel(
        factory = FaceCaptureViewModelFactory(
            LocalContext.current.applicationContext as Application
        )
    )
    //viewModel: FaceCaptureViewModel = viewModel(factory = FaceCaptureViewModelFactory(LocalContext.current))
)


{
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var captureState by remember { mutableStateOf("Esperando para capturar imagen") }
    var fileName by remember { mutableStateOf("") }
    var isCapturing by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val userId = remember {
        navController.previousBackStackEntry?.savedStateHandle?.get<String>("userId") ?: ""
    }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_FRONT_CAMERA) }

    fun handleSave(bitmap: Bitmap) {
        coroutineScope.launch {
            try {
                val embeddingString = viewModel.embeddingToString(
                    viewModel.getFaceEmbedding(bitmap)
                )

                if (userId.isBlank()) {
                    Toast.makeText(context, "ID de usuario no válido", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val response = RetrofitInstance.api.actualizarRegistroFacial(
                    FaceEmbeddingRequest(
                        id = userId.toInt(),
                        registro_facial = embeddingString
                    )
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(context, "Registro facial guardado", Toast.LENGTH_SHORT).show()
                    onSave(bitmap) // Llama al callback original
                    navController.popBackStack() // Regresa a la pantalla anterior
                } else {
                    val errorMsg = response.body()?.message ?: "Error desconocido"
                    Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }




    when (uiState) {
        is FaceCaptureState.Success -> {
            captureState = "Foto registrada exitosamente"
            imageBitmap = (uiState as FaceCaptureState.Success).image
            fileName = (uiState as FaceCaptureState.Success).fileName
        }
        is FaceCaptureState.Error -> {
            captureState = "Error al capturar imagen: ${(uiState as FaceCaptureState.Error).message}"
        }
        else -> {
            captureState = "Esperando para capturar imagen"
        }
    }

    LaunchedEffect(Unit) {
        Log.d("FaceRegister", "ID de usuario recibido: $userId")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(text = captureState)
        Spacer(modifier = Modifier.height(16.dp))

        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        val previewView = remember { PreviewView(context) }
        var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

        LaunchedEffect(cameraSelector) {
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                imageCapture = ImageCapture.Builder().build()

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (exc: Exception) {
                    Log.e("Camera", "Use case binding failed", exc)
                }
            }, ContextCompat.getMainExecutor(context))
        }

        AndroidView(
            factory = { previewView },
            modifier = Modifier.size(300.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                if (!isCapturing) {
                    isCapturing = true
                    captureState = "Capturando imagen en 3 segundos..."
                    coroutineScope.launch {
                        delay(3000)
                        imageCapture?.let { capture ->
                            val executor = ContextCompat.getMainExecutor(context)
                            capture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bitmap = imageProxyToBitmap(image)
                                    imageBitmap = bitmap // Asignar primero el bitmap para mostrarlo
                                    viewModel.captureImage(bitmap)

                                    val embeddingArray = viewModel.getFaceEmbedding(bitmap)
                                    val embeddingString = viewModel.embeddingToString(embeddingArray)

                                    val savedStateHandle = navController.previousBackStackEntry?.savedStateHandle
                                    savedStateHandle?.set("faceEmbedding", embeddingString)

                                    image.close()
                                    isCapturing = false
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    Log.e("Camera", "Image capture failed", exception)
                                    captureState = "Error al capturar imagen: ${exception.message}"
                                    isCapturing = false
                                }
                            })
                        }
                    }
                }
            }) {
                Text(text = "Capturar Imagen")
            }

            Button(onClick = {
                cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }
            }) {
                Text("Cambiar Cámara")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        imageBitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = "Imagen Capturada")
        }

        if (fileName.isNotEmpty()) {
            Text(text = "Imagen almacenada como: $fileName")
        }



        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                imageBitmap?.let { bitmap ->
                    handleSave(bitmap)  // Llamada directa a handleSave
                } ?: run {
                    Toast.makeText(context, "No hay imagen capturada", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.padding(8.dp)  // Opcional: ajusta el padding según necesites
        ) {
            Text("Guardar Registro Facial")
        }

//        Button(
//            onClick = {
//                imageBitmap?.let { bitmap ->
//                    val embeddingArray = viewModel.getFaceEmbedding(bitmap)
//                    val embeddingString = viewModel.embeddingToString(embeddingArray)
//                    val userId = navController.previousBackStackEntry?.savedStateHandle?.get<String>("id") ?: ""
//
//                    val faceRequest = FaceEmbeddingRequest(
//                        id = userId,
//                        registro_facial = embeddingString
//                    )
//
//                    coroutineScope.launch {
//                        try {
//                            val response = RetrofitInstance.api.actualizarRegistroFacial(faceRequest)
//                            if (response.isSuccessful) {
//                                Toast.makeText(context, "Registro facial actualizado", Toast.LENGTH_SHORT).show()
//                                navController.popBackStack()
//                            } else {
//                                Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
//                            }
//                        } catch (e: Exception) {
//                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
//                        }
//                    }
//                } ?: run {
//                    Toast.makeText(context, "No hay imagen capturada", Toast.LENGTH_SHORT).show()
//                }
//            },
//            enabled = true // <<-- Botón siempre activo
//        ) {
//            Text("Guardar")
//        }

//        Button(onClick = {
//            imageBitmap?.let { bitmap ->
//                coroutineScope.launch {
//                    try {
//                        val embeddingString = viewModel.embeddingToString(
//                            viewModel.getFaceEmbedding(bitmap)
//                        )
//
////                        // Verificar ID válido
////                        if (userId.isBlank()) {
////                            Toast.makeText(context, "ID de usuario no válido", Toast.LENGTH_SHORT).show()
////                            return@launch
////                        }
//
////                        val response = RetrofitInstance.api.actualizarRegistroFacial(
////                            FaceEmbeddingRequest(
////                                id = userId.toInt(),  // Convertir a Int
////                                registro_facial = embeddingString
////                            )
////                        )
//                        // 2. Usar un ID estático para pruebas (ej: 123)
//                        val staticUserId = 123
//
//                        // 3. Llamar a la API
//                        val response = RetrofitInstance.api.guardarEmbedding(
//                            FaceEmbeddingRequest(
//                                id = staticUserId,
//                                registro_facial = embeddingString
//                            )
//                        )
//
//                        if (response.isSuccessful && response.body()?.success == true) {
//                            Toast.makeText(context, "Rostro registrado con éxito", Toast.LENGTH_SHORT).show()
//                            navController.popBackStack()
//                        } else {
//                            val errorMsg = response.body()?.message ?: "Error desconocido"
//                            Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
//                        }
//                    } catch (e: Exception) {
//                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }
//        }) {
//            Text("Guardar Registro Facial")
//        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { onCancel() }) {
            Text("Cancelar")
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer = image.planes[0].buffer

    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    val rotation = image.imageInfo.rotationDegrees
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

    val matrix = Matrix()
    matrix.postRotate(rotation.toFloat())

    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)


}