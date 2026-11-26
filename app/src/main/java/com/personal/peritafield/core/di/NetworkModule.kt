package com.personal.peritafield.core.di

import com.personal.peritafield.BuildConfig
import com.personal.peritafield.core.network.AuthInterceptor
import com.personal.peritafield.core.network.InMemoryTokenProvider
import com.personal.peritafield.core.network.TokenProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    // Mientras no exista la feature de auth, el token vive en memoria.
    // TODO(auth): reemplazar por una implementación con DataStore cifrado (misma interfaz).
    @Binds
    @Singleton
    abstract fun bindTokenProvider(impl: InMemoryTokenProvider): TokenProvider

    companion object {
        @Provides
        @Singleton
        fun provideJson(): Json = Json {
            ignoreUnknownKeys = true   // la API puede agregar campos sin romper la app
            explicitNulls = false
            encodeDefaults = true
        }

        @Provides
        @Singleton
        fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient =
            OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)   // subir varias fotos con señal débil
                .build()
                // Sin HttpLoggingInterceptor a propósito: evitaría registrar tokens y evidencias.

        @Provides
        @Singleton
        fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
            Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
                .build()
    }
}
