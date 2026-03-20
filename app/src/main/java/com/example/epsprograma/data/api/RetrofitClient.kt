package com.example.epsprograma.data.api

//cambie cosasss
//cambie como se crea la base de datos, porq los cambios q estaban en github hacian
//q no se pudiera abrir la interfa
import android.content.Context
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.epsprograma.data.model.AppDatabase

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:5000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
    fun getDatabase(context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }
}