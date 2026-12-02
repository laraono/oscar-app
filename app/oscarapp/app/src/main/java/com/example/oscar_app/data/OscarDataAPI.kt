package com.example.oscar_app.data

import com.example.oscar_app.models.Diretor
import com.example.oscar_app.models.Filme
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface OscarDataAPI {

    @GET("filme.json")
    suspend fun getFilmes(): Response<List<Filme>>

    @GET("diretor.json")
    suspend fun getDiretores(): Response<List<Diretor>>

    @GET("/{endereco}")
    suspend fun getFoto(@Path("endereco") endereco: String): Response<ResponseBody>

}