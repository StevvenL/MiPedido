package com.mipedido.android

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class ProductoDto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val stock: Int? = null
)

data class ItemPedidoRequest(
    val producto: Int,
    val cantidad: Int
)

data class CrearPedidoRequest(
    val items: List<ItemPedidoRequest>
)

interface PedidoApiService {
    @GET("api/productos/")
    suspend fun getProductos(
        @Header("Authorization") authHeader: String? = null
    ): List<ProductoDto>

    @POST("api/pedidos/")
    suspend fun crearPedido(
        @Header("Authorization") authHeader: String,
        @Body body: CrearPedidoRequest
    ): Map<String, Any>
}

object PedidoApiClient {
    // Reusa la misma BASE_URL que configuraste en tu MainActivity (127.0.0.1 con adb reverse)
    private const val BASE_URL = "http://127.0.0.1:8000/"

    val service: PedidoApiService by lazy {
        val client = OkHttpClient.Builder().build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PedidoApiService::class.java)
    }
}