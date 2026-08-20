package com.countryexplorer.app.data.remote

import com.countryexplorer.app.data.model.Country
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

/**
 * Retrofit API interface for the REST Countries API.
 */
interface CountryApiService {

    /**
     * Fetches a specific country using its Alpha-2 code.
     * Endpoint: v5/codes.alpha_2/{code}
     */
    @GET("v5/codes.alpha_2/{code}")
    suspend fun getCountryByAlpha2(
        @Path("code") code: String
    ): Response<Country>

    /**
     * Fetches all countries.
     */
    @GET("v5/all")
    suspend fun getAllCountries(): Response<List<Country>>
}

/**
 * Singleton factory and client configuration for CountryApiService.
 */
object CountryApiClient {

    private const val BASE_URL = "https://api.restcountries.com/countries/"
    private const val AUTH_TOKEN = "rc_live_demo"

    /**
     * OkHttp Interceptor that attaches the Bearer Authorization header to all outgoing requests.
     */
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $AUTH_TOKEN")
            .header("Accept", "application/json")
            .build()
        chain.proceed(authenticatedRequest)
    }

    /**
     * Logging interceptor for debugging network communication.
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * OkHttpClient instance configured with timeouts and interceptors.
     */
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    /**
     * Retrofit singleton instance.
     */
    val apiService: CountryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CountryApiService::class.java)
    }
}
