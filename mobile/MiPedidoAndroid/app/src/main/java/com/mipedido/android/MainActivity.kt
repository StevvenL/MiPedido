package com.mipedido.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.mipedido.android.ui.theme.MiPedidoAndroidTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// --- Modelos y API para Login y Logout ---
data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val token: String)

interface AuthApi {
    @POST("api/login/")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/logout/")
    suspend fun logout(@Header("Authorization") token: String)
}

object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8000/"

    val api: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiPedidoAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val session = remember { SessionManager(context) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var token by remember { mutableStateOf(session.getToken()) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MiPedido",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (token != null) "Bienvenido a tu sesión" else "Inicia sesión para hacer tu pedido",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (token != null) {
            Text(
                text = "Sesión iniciada correctamente",
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val authHeader = session.getAuthHeader()
                    scope.launch {
                        try {
                            if (authHeader != null) {
                                RetrofitClient.api.logout(authHeader)
                            }
                        } catch (_: Exception) {
                            // Si falla la red, igual limpiamos la sesión local
                        }
                        session.clearSession()
                        token = null
                        password = ""
                    }
                }
            ) {
                Text("Cerrar sesión")
            }
        } else {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    cargando = true
                    mensajeError = null
                    scope.launch {
                        try {
                            val response = RetrofitClient.api.login(
                                LoginRequest(username.trim(), password)
                            )
                            session.saveToken(response.token)
                            token = response.token
                        } catch (e: Exception) {
                            mensajeError = "Error al iniciar sesión: ${e.localizedMessage}"
                        } finally {
                            cargando = false
                        }
                    }
                },
                enabled = !cargando && username.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (cargando) "Ingresando..." else "Ingresar")
            }

            if (mensajeError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensajeError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}