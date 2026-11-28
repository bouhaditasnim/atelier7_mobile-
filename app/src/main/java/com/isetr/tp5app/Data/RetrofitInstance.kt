package com.isetr.tp5app.Data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    private const val bUrl="http://10.0.2.2:8082/"
    private const val lUrl = "http://192.168.1.5:8082/"

    //api distant
    private const val BASE_URL = "https://gestionetudiantsnew-copy-production.up.railway.app/"

    val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit by lazy{
        Retrofit.Builder()
            .baseUrl(bUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()
    }

    val api: EtudiantApi by lazy{
        retrofit.create(EtudiantApi::class.java)
    }
}