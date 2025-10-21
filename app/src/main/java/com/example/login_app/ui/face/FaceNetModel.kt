package com.example.login_app.ui.face

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.sqrt
import android.graphics.Color

class FaceNetModel private constructor(context: Context) {
    private val interpreter: Interpreter

    private val _isModelReady = MutableStateFlow(false)
    val isModelReady: StateFlow<Boolean> = _isModelReady

    init {
        try {
            val options = Interpreter.Options().apply {
                setNumThreads(2)
                setUseXNNPACK(true)  // 👈 ¡Esta es la línea clave!
                setUseNNAPI(false)
            }
            interpreter = Interpreter(loadModelFile(context, "mobile_face_net.tflite"), options)
            _isModelReady.value = true
            Log.d("FaceNetModel", "✅ Modelo cargado con XNNPACK desactivado")
        } catch (e: Exception) {
            Log.e("FaceNetModel", "❌ Error al cargar el modelo: ${e.message}")
            throw RuntimeException("No se pudo cargar el modelo")
        }
    }

    // 🔹 Convertir embedding a String
    fun embeddingToString(embedding: FloatArray): String {
        return embedding.joinToString(",")  // Convierte el embedding a string separado por comas
    }

    // 🔹 Extraer el embedding de una imagen
    fun getEmbedding(bitmap: Bitmap): FloatArray {
        return try {
            // 1. Validación inicial del bitmap
            if (bitmap.isRecycled) {
                throw IllegalStateException("El bitmap recibido ya está reciclado")
            }

            Log.d("FaceNetDebug", "Procesando bitmap - Recycled: ${bitmap.isRecycled}, Config: ${bitmap.config}")

            val inputSize = 112
            val batchSize = 2
            val inputBuffer = ByteBuffer.allocateDirect(batchSize * inputSize * inputSize * 3 * 4)
            inputBuffer.order(ByteOrder.nativeOrder())

            // 2. Crear bitmap redimensionado
            val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)

            try {
                // 3. Procesar píxeles
                repeat(batchSize) {
                    for (y in 0 until inputSize) {
                        for (x in 0 until inputSize) {
                            try {
                                val pixel = resized.getPixel(x, y)
                                inputBuffer.putFloat((Color.red(pixel) - 127.5f) / 128.0f)
                                inputBuffer.putFloat((Color.green(pixel) - 127.5f) / 128.0f)
                                inputBuffer.putFloat((Color.blue(pixel) - 127.5f) / 128.0f)
                            } catch (e: Exception) {
                                throw RuntimeException("Error procesando píxel en ($x, $y)", e)
                            }
                        }
                    }
                }

                // 4. Ejecutar modelo
                val outputArray = Array(2) { FloatArray(192) }
                try {
                    interpreter.run(inputBuffer, outputArray)
                    outputArray[0] // Retornar el primer embedding
                } catch (e: Exception) {
                    throw RuntimeException("Error ejecutando el modelo TensorFlow Lite", e)
                }

            } finally {
                // 5. Liberar recursos del bitmap redimensionado
                if (!resized.isRecycled) {
                    resized.recycle()
                    Log.d("FaceNetDebug", "Bitmap redimensionado reciclado")
                }
            }

        } catch (e: Exception) {
            Log.e("FaceNetError", "Error en getEmbedding: ${e.message}")
            throw e // Relanzar la excepción para manejo superior
        }
    }


    // 🔹 Comparar dos imágenes faciales y calcular similitud
    fun compareImages(image1: Bitmap, image2: Bitmap): Float {
        val embedding1 = getEmbedding(image1)
        val embedding2 = getEmbedding(image2)
        return calculateCosineSimilarity(embedding1, embedding2)
    }

    // 🔹 Normalizar imagen para el modelo
    private fun preprocessImage(bitmap: Bitmap, outputArray: Array<Array<FloatArray>>) {
        for (y in 0 until 112) {
            for (x in 0 until 112) {
                val pixel = bitmap.getPixel(x, y)
                // Normalizar valores de píxeles a [-1, 1]
                outputArray[y][x][0] = ((pixel shr 16 and 0xFF) - 127.5f) / 127.5f  // R
                outputArray[y][x][1] = ((pixel shr 8 and 0xFF) - 127.5f) / 127.5f   // G
                outputArray[y][x][2] = ((pixel and 0xFF) - 127.5f) / 127.5f         // B
            }
        }
    }
    // 🔹 Calcular similitud coseno entre dos embeddings
    private fun calculateCosineSimilarity(embedding1: FloatArray, embedding2: FloatArray): Float {
        var dotProduct = 0f
        var norm1 = 0f
        var norm2 = 0f

        for (i in embedding1.indices) {
            dotProduct += embedding1[i] * embedding2[i]
            norm1 += embedding1[i] * embedding1[i]
            norm2 += embedding2[i] * embedding2[i]
        }

        norm1 = sqrt(norm1)
        norm2 = sqrt(norm2)

        return if (norm1 != 0f && norm2 != 0f) {
            dotProduct / (norm1 * norm2)  // Devolver el valor de similitud
        } else {
            Log.e("FaceNetModel", "⚠️ Error: División entre cero en cálculo de similitud.")
            0f
        }
    }

    companion object {
        // Umbral de similitud facial. Rango de 0.0 a 1.0
        // Cuanto más alto el valor, mayor precisión se requiere para que dos rostros coincidan.
        const val SIMILARITY_THRESHOLD = 0.3f

        fun create(context: Context): FaceNetModel {
            return FaceNetModel(context)
        }

        private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
            val fileDescriptor = context.assets.openFd(modelName)
            val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
            val fileChannel = inputStream.channel
            val startOffset = fileDescriptor.startOffset
            val declaredLength = fileDescriptor.declaredLength
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        }
    }
}
