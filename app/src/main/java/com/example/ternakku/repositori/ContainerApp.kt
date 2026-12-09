package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.ServiceApiKatalog
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("ternak_prefs", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) = prefs.edit().putString("token", value).apply()

    fun clear() = prefs.edit().remove("token").apply()
}

interface ContainerApp {
    val repositoryKatalog: RepositoryKatalog
    val tokenStore: TokenStore
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Emulator -> 10.0.2.2 ; HP asli -> IP laptop, contoh "http://192.168.1.10:3000/"
    private val baseUrl = "http://10.0.2.2:3000/"

    override val tokenStore = TokenStore(context)

    private val json = Json { ignoreUnknownKeys = true }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val builder = chain.request().newBuilder()
            tokenStore.token?.let { builder.addHeader("Authorization", "Bearer $it") }
            chain.proceed(builder.build())
        }
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val service: ServiceApiKatalog by lazy { retrofit.create(ServiceApiKatalog::class.java) }

    override val repositoryKatalog: RepositoryKatalog by lazy { JaringanRepositoryKatalog(service) }
}

class AplikasiKatalog : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}