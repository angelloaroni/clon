package com.example.epsprograma.data.api

import android.content.Context
import com.example.epsprograma.data.model.AppDatabase
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val BASE_URL = "http://10.0.2.2:5000/"
    private var apiService: ApiService? = null

    fun getApi(context: Context): ApiService {
        if (apiService == null) {
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(context))
                .build()

            apiService = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
        return apiService!!
    }

    // Mantengo esta propiedad para compatibilidad, pero lo ideal es usar getApi(context)
    val api: ApiService by lazy {
        throw IllegalStateException("Usa getApi(context) para inicializar con el Interceptor de seguridad")
    }

    fun getDatabase(context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }
}