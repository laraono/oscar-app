package com.example.oscar_app.data

import com.example.oscar_app.models.LoginModel
import com.example.oscar_app.models.LoginRequestModel
import com.example.oscar_app.models.VotoModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface VotarAPI {

    @POST("auth/login")
    suspend fun login(@Body loginRequestModel: LoginRequestModel): Response<LoginModel>

    @POST("votar")
    suspend fun votar(
        @Header("token") token: String,
        @Body votoModel: VotoModel
    ): Response<Unit>

    @POST("auth/logout")
    suspend fun logout(@Header("token") token: String?): Response<String>

}
