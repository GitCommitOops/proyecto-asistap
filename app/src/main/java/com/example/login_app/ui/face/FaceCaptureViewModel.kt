package com.example.login_app.ui.face

import android.graphics.Bitmap
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import java.io.IOException

class FaceCaptureViewModel(application: Application) : AndroidViewModel(application) {
    // Context seguro (applicationContext)

    private val context = getApplication<Application>().applicationContext

    // Estados (sin duplicados)
    private val _uiState = MutableStateFlow<FaceCaptureState>(FaceCaptureState.Initial)
    val uiState: StateFlow<FaceCaptureState> = _uiState

    private val _isSaveEnabled = MutableStateFlow(false)
    val isSaveEnabled: StateFlow<Boolean> = _isSaveEnabled


    // Variable para almacenar el embedding actual (añade esto)
    private var currentEmbedding: FloatArray? = null

    private var faceNetModel: FaceNetModel? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                faceNetModel = FaceNetModel.create(context)
            } catch (e: Exception) {
                Log.e("FaceCaptureViewModel", "Error al inicializar FaceNetModel: ${e.message}")
            }
        }
    }

    companion object {
        private const val FACES_DIR = "AssistaApp/faces"
        private const val TEMP_DIR = "AssistaApp/facetemp"
        private const val ATTENDANCE_DIR = "AssistaApp/attendance"
    }

    fun captureImage(bitmap: Bitmap) {
        saveCapturedImage(bitmap, FACES_DIR)
    }

    fun getRegisteredFaceImage(): Bitmap? {
        val dir = File(context.getExternalFilesDir(null), FACES_DIR)
        val files = dir.listFiles()
        return files?.firstOrNull()?.let { file ->
            BitmapFactory.decodeFile(file.absolutePath)
        }
    }

    fun captureTempImage(bitmap: Bitmap) {
        saveCapturedImage(bitmap, TEMP_DIR)
    }

    fun deleteTempImage() {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = File(context.getExternalFilesDir(null), TEMP_DIR)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    /**
     * Redimensiona un Bitmap al tamaño especificado.
     */
    private fun resizeBitmap(bitmap: Bitmap, width: Int, height: Int): Bitmap {
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    /**
     * Obtiene el embedding del rostro asegurándose de reducir el tamaño de la imagen antes.
     */
    fun getFaceEmbedding(bitmap: Bitmap): FloatArray {
        return if (faceNetModel?.isModelReady?.value == true) {
            // Redimensionar la imagen antes de pasarla al modelo
            val resizedBitmap = resizeBitmap(bitmap, 112, 112)
            faceNetModel?.getEmbedding(resizedBitmap) ?: FloatArray(128) { 0.0f }
        } else {
            Log.e("FaceCaptureViewModel", "El modelo aún no está listo")
            FloatArray(128) { 0.0f }
        }
    }
    fun embeddingToString(embeddingArray: FloatArray): String {
        return embeddingArray.joinToString(separator = ",") { it.toString() }
    }

    fun registerAttendance(userId: String, similarity: Float, timestamp: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val attendanceRecord = """
                    Usuario: $userId
                    Fecha y Hora: $timestamp
                    Similaridad: ${String.format("%.2f", similarity)}
                    --------------------------------
                """.trimIndent()

                val dir = File(context.getExternalFilesDir(null), ATTENDANCE_DIR)
                if (!dir.exists()) {
                    dir.mkdirs()
                }

                val file = File(dir, "attendance_log.txt")
                file.appendText(attendanceRecord + "\n")

                withContext(Dispatchers.Main) {
                    _uiState.value = FaceCaptureState.Success(
                        image = null,
                        fileName = file.absolutePath,
                        currentUser = userId,
                        currentDateTime = timestamp
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.value = FaceCaptureState.Error("Error al registrar asistencia: ${e.message}")
                }
            }
        }
    }

    /**
     * Guarda la imagen capturada y la redimensiona antes de almacenarla.
     */
    private fun saveCapturedImage(bitmap: Bitmap, directory: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. Redimensionar imagen
                val resizedBitmap = resizeBitmap(bitmap, 112, 112)

                // 2. Generar embedding (con verificación explícita)
                currentEmbedding = faceNetModel?.getEmbedding(resizedBitmap).also {
                    Log.d("FaceCapture", "Embedding generado: ${it?.size} dimensiones")
                } ?: run {
                    Log.e("FaceCapture", "Error: Embedding es null")
                    throw IllegalStateException("No se pudo generar el embedding")
                }

                // 3. Guardar imagen
                val dir = File(context.getExternalFilesDir(null), directory).apply { mkdirs() }
                val file = File(dir, "captured_face_${System.currentTimeMillis()}.jpg").apply {
                    FileOutputStream(this).use { outputStream ->
                        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                    }
                }

                // 4. Actualización atómica de estados
                withContext(Dispatchers.Main) {
                    _uiState.value = FaceCaptureState.Success(resizedBitmap, file.absolutePath)
                    _isSaveEnabled.value = true // Activación explícita
                    Log.d("FaceCapture", "Estados actualizados - isSaveEnabled: ${_isSaveEnabled.value}")
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.value = FaceCaptureState.Error("Error: ${e.localizedMessage}")
                    _isSaveEnabled.value = false
                    Log.e("FaceCapture", "Error en saveCapturedImage: ${e.stackTraceToString()}")
                }
            }
        }
    }
}



//-------------------- CODIGO ANTIGUO ------------------------

//class FaceCaptureViewModel(private val context: Context) : ViewModel() {
//    private val _uiState = MutableStateFlow<FaceCaptureState>(FaceCaptureState.Initial)
//    val uiState: StateFlow<FaceCaptureState> = _uiState
//
//    // Estado para controlar si se puede guardar (añade esto)
//    private val _isSaveEnabled = MutableStateFlow(false)
//    val isSaveEnabled: StateFlow<Boolean> = _isSaveEnabled
//
//    // Variable para almacenar el embedding actual (añade esto)
//    private var currentEmbedding: FloatArray? = null
//
//    private var faceNetModel: FaceNetModel? = null
//
//    init {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                faceNetModel = FaceNetModel.create(context)
//            } catch (e: Exception) {
//                Log.e("FaceCaptureViewModel", "Error al inicializar FaceNetModel: ${e.message}")
//            }
//        }
//    }
//
//    companion object {
//        private const val FACES_DIR = "AssistaApp/faces"
//        private const val TEMP_DIR = "AssistaApp/facetemp"
//        private const val ATTENDANCE_DIR = "AssistaApp/attendance"
//    }
//
//    fun captureImage(bitmap: Bitmap) {
//        saveCapturedImage(bitmap, FACES_DIR)
//    }
//
//    fun getRegisteredFaceImage(): Bitmap? {
//        val dir = File(context.getExternalFilesDir(null), FACES_DIR)
//        val files = dir.listFiles()
//        return files?.firstOrNull()?.let { file ->
//            BitmapFactory.decodeFile(file.absolutePath)
//        }
//    }
//
//    fun captureTempImage(bitmap: Bitmap) {
//        saveCapturedImage(bitmap, TEMP_DIR)
//    }
//
//    fun deleteTempImage() {
//        viewModelScope.launch(Dispatchers.IO) {
//            val dir = File(context.getExternalFilesDir(null), TEMP_DIR)
//            if (dir.exists()) {
//                dir.listFiles()?.forEach { it.delete() }
//            }
//        }
//    }
//
//    /**
//     * Redimensiona un Bitmap al tamaño especificado.
//     */
//    private fun resizeBitmap(bitmap: Bitmap, width: Int, height: Int): Bitmap {
//        return Bitmap.createScaledBitmap(bitmap, width, height, true)
//    }
//
//    /**
//     * Obtiene el embedding del rostro asegurándose de reducir el tamaño de la imagen antes.
//     */
//    fun getFaceEmbedding(bitmap: Bitmap): FloatArray {
//        return if (faceNetModel?.isModelReady?.value == true) {
//            // Redimensionar la imagen antes de pasarla al modelo
//            val resizedBitmap = resizeBitmap(bitmap, 112, 112)
//            faceNetModel?.getEmbedding(resizedBitmap) ?: FloatArray(128) { 0.0f }
//        } else {
//            Log.e("FaceCaptureViewModel", "El modelo aún no está listo")
//            FloatArray(128) { 0.0f }
//        }
//    }
//    fun embeddingToString(embeddingArray: FloatArray): String {
//        return embeddingArray.joinToString(separator = ",") { it.toString() }
//    }
//
//    fun registerAttendance(userId: String, similarity: Float, timestamp: String) {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val attendanceRecord = """
//                    Usuario: $userId
//                    Fecha y Hora: $timestamp
//                    Similaridad: ${String.format("%.2f", similarity)}
//                    --------------------------------
//                """.trimIndent()
//
//                val dir = File(context.getExternalFilesDir(null), ATTENDANCE_DIR)
//                if (!dir.exists()) {
//                    dir.mkdirs()
//                }
//
//                val file = File(dir, "attendance_log.txt")
//                file.appendText(attendanceRecord + "\n")
//
//                withContext(Dispatchers.Main) {
//                    _uiState.value = FaceCaptureState.Success(
//                        image = null,
//                        fileName = file.absolutePath,
//                        currentUser = userId,
//                        currentDateTime = timestamp
//                    )
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    _uiState.value = FaceCaptureState.Error("Error al registrar asistencia: ${e.message}")
//                }
//            }
//        }
//    }
//
//    /**
//     * Guarda la imagen capturada y la redimensiona antes de almacenarla.
//     */
//    private fun saveCapturedImage(bitmap: Bitmap, directory: String) {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                // 1. Redimensionar imagen
//                val resizedBitmap = resizeBitmap(bitmap, 112, 112)
//
//                // 2. Generar embedding (con verificación explícita)
//                currentEmbedding = faceNetModel?.getEmbedding(resizedBitmap).also {
//                    Log.d("FaceCapture", "Embedding generado: ${it?.size} dimensiones")
//                } ?: run {
//                    Log.e("FaceCapture", "Error: Embedding es null")
//                    throw IllegalStateException("No se pudo generar el embedding")
//                }
//
//                // 3. Guardar imagen
//                val dir = File(context.getExternalFilesDir(null), directory).apply { mkdirs() }
//                val file = File(dir, "captured_face_${System.currentTimeMillis()}.jpg").apply {
//                    FileOutputStream(this).use { outputStream ->
//                        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
//                    }
//                }
//
//                // 4. Actualización atómica de estados
//                withContext(Dispatchers.Main) {
//                    _uiState.value = FaceCaptureState.Success(resizedBitmap, file.absolutePath)
//                    _isSaveEnabled.value = true // Activación explícita
//                    Log.d("FaceCapture", "Estados actualizados - isSaveEnabled: ${_isSaveEnabled.value}")
//                }
//
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    _uiState.value = FaceCaptureState.Error("Error: ${e.localizedMessage}")
//                    _isSaveEnabled.value = false
//                    Log.e("FaceCapture", "Error en saveCapturedImage: ${e.stackTraceToString()}")
//                }
//            }
//        }
//    }
//}
