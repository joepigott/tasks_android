package com.example.taskscheduler

import android.content.Context
import android.content.SharedPreferences
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerUrlInterceptor @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val savedUrl = sharedPreferences.getString("SERVER_URL", null)

        if (savedUrl.isNullOrEmpty()) {
            return chain.proceed(originalRequest)
        }

        val newHttpUrl = savedUrl.toHttpUrlOrNull() ?: return chain.proceed(originalRequest)
        val newUrl = originalRequest.url.newBuilder()
            .scheme(newHttpUrl.scheme)
            .host(newHttpUrl.host)
            .port(newHttpUrl.port)
            .build()

        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()

        return chain.proceed(newRequest)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            classDiscriminator = "type"
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(serverUrlInterceptor: ServerUrlInterceptor, loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(serverUrlInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl("https://placeholder.com")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): TaskApiService {
        return retrofit.create(TaskApiService::class.java)
    }
}

interface TaskApiService {
    @POST("api/tasks")
    suspend fun post(@Body task: NaiveNetworkTask)

    @PUT("api/tasks")
    suspend fun put(@Body task: UpdateTask)

    @GET("api/tasks")
    suspend fun get(): ServerResponse

    @DELETE("api/tasks/{id}")
    suspend fun delete(@Path("id") id: Int)

    @POST("api/tasks/enable")
    suspend fun enable()

    @POST("api/tasks/disable")
    suspend fun disable()

    @GET("api/tasks/active")
    suspend fun active(): NetworkTask

    @GET("api/tasks/status")
    suspend fun status(): Boolean

    @GET("api/tasks/priority")
    suspend fun getPriority(): PriorityAlgorithm

    @PUT("api/tasks/priority")
    suspend fun setPriority(@Body priority: PriorityAlgorithm)

    @PUT("api/tasks/complete/{id}")
    suspend fun complete(@Path("id") id: Int)

    @DELETE("api/tasks/complete/{id}")
    suspend fun deleteCompleted(@Path("id") id: Int)
}

@Serializable
data class ServerResponse(
    val tasks: List<NetworkTask>,
    val completed: List<NetworkTask>,
    val priority: PriorityAlgorithm,
    val enabled: Boolean,
)

@Serializable
data class NetworkTask(
    val id: Int,
    val title: String,
    val deadline: String,
    val duration: List<Int>,
    val priority: PriorityLevel
)

@Serializable
enum class PriorityLevel {
    Urgent, High, Normal, Low
}

@Serializable
data class NaiveNetworkTask(
    val title: String,
    val deadline: String,
    val duration: List<Int>,
    val priority: PriorityLevel
)

@Serializable
data class UpdateTask(
    val id: Int,
    val title: String? = null,
    val deadline: String? = null,
    val duration: List<Int>? = null,
    val priority: PriorityLevel? = null,
)

@Serializable
sealed class PriorityAlgorithm {
    @Serializable
    @SerialName("FIFO")
    object FIFO : PriorityAlgorithm() {
        override fun toString(): String {
            return "FIFO"
        }
    }

    @Serializable
    @SerialName("Deadline")
    object Deadline : PriorityAlgorithm() {
        override fun toString(): String {
            return "Deadline"
        }
    }

    @Serializable
    @SerialName("Shortest")
    object Shortest : PriorityAlgorithm() {
        override fun toString(): String {
            return "Shortest"
        }
    }

    @Serializable
    @SerialName("Longest")
    object Longest : PriorityAlgorithm() {
        override fun toString(): String {
            return "Longest"
        }
    }

    @Serializable
    @SerialName("HighestPriority")
    object Highest : PriorityAlgorithm() {
        override fun toString(): String {
            return "Highest Priority"
        }
    }

    @Serializable
    @SerialName("LowestPriority")
    object Lowest : PriorityAlgorithm() {
        override fun toString(): String {
            return "Lowest Priority"
        }
    }

    @Serializable
    @SerialName("ShortestWithUrgency")
    data class ShortestUrgency(
        val deadline_weight: Int,
        val duration_weight: Int,
    ) : PriorityAlgorithm() {
        override fun toString(): String {
            return "Shortest w/ Urgency"
        }
    }
}