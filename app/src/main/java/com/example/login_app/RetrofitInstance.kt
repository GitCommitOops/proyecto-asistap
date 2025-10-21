package com.example.login_app

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.login_app.data.AuthService
import java.util.concurrent.TimeUnit


// Objeto Singleton que maneja la configuración de Retrofit para la aplicación
object RetrofitInstance {
    // La URL base de la API que se va a consumir
    // Consulta en la base de datos local, URL: http://192.168.18.48:8000/index
    private const val BASE_URL = "http://192.168.40.137/index/"

    // Configuración del interceptor de logs para registrar las solicitudes y respuestas HTTP
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Registra los detalles del cuerpo de la solicitud/respuesta
    }

    // Configuración del cliente HTTP de OkHttp
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor) // Añade el interceptor de logs
        .connectTimeout(50, TimeUnit.SECONDS) // Configura el tiempo de espera para la conexión
        .readTimeout(50, TimeUnit.SECONDS) // Configura el tiempo de espera para la lectura de la respuesta
        .writeTimeout(50, TimeUnit.SECONDS) // Configura el tiempo de espera para escribir la solicitud
        .retryOnConnectionFailure(true) // Permite reintentos en caso de fallos de conexión
        .build() // Construye el cliente OkHttp

    // Configura Retrofit para realizar las solicitudes HTTP a la API
    val api: AuthService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL) // Configura la URL base
            .client(client) // Configura el cliente OkHttp previamente creado
            .addConverterFactory(GsonConverterFactory.create()) // Usa Gson para convertir las respuestas JSON en objetos Kotlin
            .build() // Construye la instancia de Retrofit
            .create(AuthService::class.java) // Crea la instancia de AuthService para hacer las solicitudes
    }

}
