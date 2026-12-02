package com.example.oscar_app.data

import com.example.oscar_app.models.LoginModel
import com.example.oscar_app.models.LoginRequestModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface VotarAPI {

    @POST("/auth/logar")
    suspend fun login(@Body loginRequestModel: LoginRequestModel): Response<LoginModel>

    @POST("/auth/logout")
    suspend fun logout(): Response<Unit>

}