package com.example.ekkles.core.network

import com.example.ekkles.data.dto.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface EkklesApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun cadastrar(@Body request: CadastroRequest): Response<LoginResponse>

    @POST("api/igrejas")
    suspend fun criarIgreja(@Body request: CriarIgrejaRequest): Response<IgrejaResponse>

    @POST("api/igrejas/entrar")
    suspend fun entrarIgreja(@Body request: EntrarIgrejaRequest): Response<IgrejaResponse>
}