import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login_app.data.models.Usuario
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class ListaUsuarioViewModel : ViewModel() {

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun cargarUsuarios() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                val url = URL("http://192.168.40.137/index/get_usuarios.php")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val response = connection.inputStream.bufferedReader().use(BufferedReader::readText)

                // 🔍 Imprime la respuesta cruda para depurar
                Log.d("ListaUsuarioViewModel", "Respuesta del servidor: $response")

                if (response.isNotBlank()) {
                    val gson = Gson()
                    val tipoLista = object : TypeToken<List<Usuario>>() {}.type
                    val listaUsuarios: List<Usuario> = gson.fromJson(response, tipoLista)
                    _usuarios.value = listaUsuarios
                    Log.d("ListaUsuarioViewModel", "Usuarios parseados: ${listaUsuarios.size}")
                } else {
                    Log.w("ListaUsuarioViewModel", "La respuesta está vacía.")
                    _usuarios.value = emptyList()
                }

            } catch (e: Exception) {
                Log.e("ListaUsuarioViewModel", "Error al obtener usuarios", e)
                _usuarios.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}



//class ListaUsuarioViewModel : ViewModel() {
//
//    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
//    val usuarios: StateFlow<List<Usuario>> = _usuarios
//
//    private val _isLoading = MutableStateFlow(false)
//    val isLoading: StateFlow<Boolean> = _isLoading
//
//    fun cargarUsuarios() {
//        viewModelScope.launch {
//            _isLoading.value = true
//            try {
//                val response = RetrofitInstance.api.obtenerUsuarios()
//                _usuarios.value = response
//            } catch (e: Exception) {
//                // Manejo de errores
//            }
//            _isLoading.value = false
//        }
//    }
//}