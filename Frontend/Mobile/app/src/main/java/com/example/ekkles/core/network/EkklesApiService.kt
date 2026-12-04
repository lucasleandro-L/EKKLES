package com.example.ekkles.core.network

import com.example.ekkles.data.dto.*
import retrofit2.Response
import retrofit2.http.*

interface EkklesApiService {

    // --- AUTH ---
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun cadastrar(@Body request: CadastroRequest): Response<LoginResponse>

    // --- IGREJAS ---
    @POST("api/igrejas")
    suspend fun criarIgreja(@Body request: CriarIgrejaRequest): Response<IgrejaResponse>

    @POST("api/igrejas/entrar")
    suspend fun entrarIgreja(@Body request: EntrarIgrejaRequest): Response<IgrejaResponse>

    // --- MEMBROS ---
    @GET("api/v1/membros")
    suspend fun listarMembros(
        @Query("departamentoId") departamentoId: Long? = null,
        @Query("status") status: String? = null
    ): Response<List<MembroResponseDto>>

    // --- DEPARTAMENTOS ---
    @GET("api/v1/departamentos")
    suspend fun listarDepartamentos(): Response<List<DepartamentoResponseDto>>

    @POST("api/v1/departamentos")
    suspend fun criarDepartamento(@Body request: DepartamentoRequestDto): Response<DepartamentoResponseDto>

    @DELETE("api/v1/departamentos/{id}")
    suspend fun excluirDepartamento(@Path("id") id: Long): Response<Unit>

    // --- VÍNCULO MEMBRO <-> DEPARTAMENTO ---
    @GET("api/departamentos/{departamentoId}/membros/disponiveis")
    suspend fun listarMembrosDisponiveis(
        @Path("departamentoId") departamentoId: Long,
        @Query("liderMembroId") liderMembroId: Long
    ): Response<List<MembroResumoDto>>

    @POST("api/departamentos/{departamentoId}/membros")
    suspend fun adicionarMembroDepartamento(
        @Path("departamentoId") departamentoId: Long,
        @Body request: AdicionarMembroDepartamentoRequestDto
    ): Response<Unit>

    @DELETE("api/departamentos/{departamentoId}/membros/{membroId}")
    suspend fun removerMembroDepartamento(
        @Path("departamentoId") departamentoId: Long,
        @Path("membroId") membroId: Long,
        @Query("liderMembroId") liderMembroId: Long
    ): Response<Unit>

    // --- EVENTOS ---
    @GET("api/eventos")
    suspend fun listarEventos(
        @Query("membroId") membroId: Long? = null,
        @Query("apenasMeusDepartamentos") apenasMeusDepartamentos: Boolean = false
    ): Response<List<EventoResponseDto>>

    @POST("api/eventos")
    suspend fun criarEvento(@Body request: EventoRequestDto): Response<EventoResponseDto>

    @POST("api/eventos/{eventoId}/inscrever")
    suspend fun inscreverEvento(
        @Path("eventoId") eventoId: Long,
        @Query("membroId") membroId: Long
    ): Response<Unit>

    @DELETE("api/eventos/{eventoId}/inscrever")
    suspend fun cancelarInscricaoEvento(
        @Path("eventoId") eventoId: Long,
        @Query("membroId") membroId: Long
    ): Response<Unit>

    @GET("api/eventos/{eventoId}/inscritos")
    suspend fun listarInscritosEvento(
        @Path("eventoId") eventoId: Long
    ): Response<List<InscritoResumoResponseDto>>
}