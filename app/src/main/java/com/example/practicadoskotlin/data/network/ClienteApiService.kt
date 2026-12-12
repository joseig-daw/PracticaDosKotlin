import com.example.practicadoskotlin.data.modelo.ClienteDTO
import com.example.practicadoskotlin.data.modelo.LoginDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ClienteApiService {
    @POST("clientes")
    suspend fun registrar(@Body cliente: ClienteDTO): Response<ClienteDTO>

    @POST("clientes/login")
    suspend fun login(@Body login: LoginDTO): Response<ClienteDTO>

    @GET("clientes/{clienteId}")
    suspend fun getCliente(@Path("clienteId") clienteId: Int): Response<ClienteDTO>

    @PUT("clientes/{clienteId}")
    suspend fun actualizar(
        @Path("clienteId") clienteId: Int,
        @Body cliente: ClienteDTO
    ): Response<ClienteDTO>
}