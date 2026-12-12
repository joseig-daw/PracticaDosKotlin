package com.example.practicadoskotlin.data.network

import com.example.practicadoskotlin.data.modelo.CantidadRequest
import com.example.practicadoskotlin.data.modelo.DetallePedidoDTO
import com.example.practicadoskotlin.data.modelo.NuevaLineaRequest
import com.example.practicadoskotlin.data.modelo.PedidoDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PedidoApiService {
    @POST("pedidos/lineas")
    suspend fun anadirLinea(@Body linea: NuevaLineaRequest): Response<PedidoDTO>

    @GET("pedidos/cliente/{clienteId}")
    suspend fun getPedidosCliente(@Path("clienteId") clienteId: Int): Response<List<PedidoDTO>>

    @GET("pedidos/{pedidoId}/lineas")
    suspend fun getLineasPedido(@Path("pedidoId") pedidoId: Int): Response<DetallePedidoDTO>

    @PUT("pedidos/lineas/{lineaId}")
    suspend fun actualizarLinea(
        @Path("lineaId") lineaId: Int,
        @Body cantidad: CantidadRequest
    ): Response<Unit>

    @DELETE("pedidos/lineas/{lineaId}")
    suspend fun eliminarLinea(@Path("lineaId") lineaId: Int): Response<Unit>
}