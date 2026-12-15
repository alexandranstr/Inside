package com.alexandranstr.inside

import android.content.Context
import androidx.room.Room
import com.alexandranstr.inside.data.local.InsideDatabase
import com.alexandranstr.inside.data.remote.InsideApi
import com.alexandranstr.inside.repository.AnalysisRepository
import com.alexandranstr.inside.repository.AuthRepository
import com.alexandranstr.inside.repository.ProductRepository
import com.alexandranstr.inside.repository.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(context: Context) {

    private val database: InsideDatabase =
        Room.databaseBuilder(context, InsideDatabase::class.java, "inside.db").build()

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            },
        )
        .build()

    private val api: InsideApi = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(InsideApi::class.java)

    val authRepository = AuthRepository(FirebaseAuth.getInstance())
    val profileRepository = ProfileRepository(database.profileDao(), authRepository)
    val productRepository = ProductRepository(database.productDao(), authRepository)
    val analysisRepository = AnalysisRepository(api)
}
