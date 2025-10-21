package com.example.login_app.data

import com.example.login_app.data.models.AttendanceRecord
import com.example.login_app.data.models.AttendanceRequest
import com.example.login_app.data.models.AttendanceResponse
import com.example.login_app.data.models.AuthLoginRequest
import com.example.login_app.data.models.AuthRegisterRequest
import com.example.login_app.data.models.AuthResponse
import com.example.login_app.data.models.FaceApiResponse
import com.example.login_app.data.models.FaceEmbeddingLoginResponse
import com.example.login_app.data.models.FaceEmbeddingRequest
import com.example.login_app.data.models.UbicacionRequest
import com.example.login_app.data.models.FaceLoginRequest
import com.example.login_app.data.models.FaceLoginResponse
import com.example.login_app.data.models.Usuario
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Interfaz que define los métodos de la API relacionados con la autenticación y el registro de asistencia
interface AuthService {

    // Método para iniciar sesión
    // @Body recibe la solicitud de autenticación que contiene el nombre de usuario y la contraseña
    @POST("login.php")
    suspend fun login(@Body request: AuthLoginRequest): Response<AuthResponse>

    // Método para registrar un nuevo usuario
    // @Body recibe la solicitud de registro con el nombre de usuario, la contraseña y opcionalmente el email
    @POST("register.php")  // Endpoint para registro de nuevo usuario
    suspend fun register(@Body request: AuthRegisterRequest): AuthResponse

    // Método para registrar la asistencia de un usuario
    // @Header se utiliza para enviar el token de autorización (JWT) en los encabezados de la solicitud
    // @Body recibe la solicitud de asistencia que contiene la fecha y hora de registro
    @POST("attendance/")  // Endpoint para registrar la asistencia
    suspend fun attendance(
        @Header("Authorization") token: String,  // Token de autorización para validar la sesión
        @Body request: AttendanceRequest?         // Datos de la asistencia
    ): AuthResponse

    // Método para registrar la asistencia en otro endpoint
    // @Body recibe la solicitud de asistencia que contiene los detalles del registro
    @POST("register_attendance.php")  // Endpoint alternativo para registrar asistencia
    suspend fun registerAttendance(@Body attendanceRequest: AttendanceRequest): AttendanceResponse

//    @POST("user.php")  // Ruta para registrar usuarios
//    suspend fun registrarUsuario(@Body request: Usuario): Response<AuthResponse>

    @POST("user.php")  // Ruta para registrar usuarios
    suspend fun registrarUsuario(@Body request: Usuario): Response<AuthResponse>

    @POST("actualizar_facial.php")
    suspend fun actualizarRegistroFacial(@Body request: FaceEmbeddingRequest): Response<FaceApiResponse>  // Usamos la nueva clase

    //---------------------------------
    @POST("guardar_embedding.php")
    suspend fun guardarEmbedding(@Body request: FaceEmbeddingRequest): Response<SimpleResponse>

    @POST("ubicacion.php")
    suspend fun enviarUbicacion(@Body ubicacion: UbicacionRequest): Response<Unit>

    @POST("face_login.php") // o tu ruta en Django
    suspend fun loginWithFace(@Body body: FaceLoginRequest): FaceLoginResponse

    //    @POST("face_login.php")
//    suspend fun verifyEmbedding(@Body embedding: FloatArray): Response<FaceEmbeddingResponse>
//@POST("index/face_login.php")
//suspend fun verifyEmbedding(@Body requestBody: RequestBody): Response<FaceLoginResponse>
    @POST("face_login.php")
    suspend fun verifyEmbedding(@Body requestBody: RequestBody): Response<FaceEmbeddingLoginResponse>

    // Obtiene las asistencias de un usuario por año (opcional)
    @GET("get_attendance.php")
    suspend fun getAttendanceRecords(
        @Query("user_id") userId: Int,
        @Query("year") year: Int,
        @Query("month") month: Int? = null
    ): List<AttendanceRecord>

//    @GET("index/get_usuarios.php")
//    suspend fun getUsuarios(): List<User>
//}
}

    data class EmbeddingRequest(
        val user_id: Int,
        val embedding: String
    )

    data class SimpleResponse(
        val success: Boolean,
        val message: String? = null
    )







