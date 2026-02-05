package com.dev.phys.di

import android.content.Context
import com.dev.phys.BuildConfig
import com.dev.phys.data.api.ApiKeyInterceptor
import com.dev.phys.data.api.StockStatsApi
import com.dev.phys.data.repository.AuthRepository
import com.dev.phys.data.repository.AuthRepositoryImpl
import com.dev.phys.data.repository.ExchangeRepository
import com.dev.phys.data.repository.ExchangeRepositoryImpl
import com.dev.phys.data.repository.StockEventRepository
import com.dev.phys.data.repository.StockEventRepositoryImpl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val apiKeyInterceptor = ApiKeyInterceptor(BuildConfig.SSTATS_API_KEY)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level  = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.sstats.net/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()

    private val api: StockStatsApi = retrofit.create(StockStatsApi::class.java)

    val stockEventRepository: StockEventRepository = StockEventRepositoryImpl(api)
    val exchangeRepository: ExchangeRepository = ExchangeRepositoryImpl(api)
    val authRepository: AuthRepository = AuthRepositoryImpl()
}
