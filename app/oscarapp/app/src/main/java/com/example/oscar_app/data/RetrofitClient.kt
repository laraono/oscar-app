package com.example.oscar_app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // hostname -I | awk '{print $1}'
    private const val LOCAL_URL = "http://10.201.242.105:3001/"
    private const val REMOTE_URL = "http://200.236.3.97/"


    val voteApi: VotarAPI by lazy {
        Retrofit.Builder()
            .baseUrl(LOCAL_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VotarAPI::class.java)
    }

    val oscarDataAPI: OscarDataAPI by lazy {
        Retrofit.Builder()
            .baseUrl(REMOTE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OscarDataAPI::class.java)
    }
}