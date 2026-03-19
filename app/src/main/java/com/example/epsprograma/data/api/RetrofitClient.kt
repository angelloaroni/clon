package com.example.epsprograma.data.api

import android.content.Context
import androidx.room.Room
import androidx.room.Room.databaseBuilder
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
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "EPS"
        ).fallbackToDestructiveMigration()
            .build()
    }
}