package kh.edu.rupp.taskmanagement.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val BASE_URL = "https://task-management-db.vercel.app/"

// your own database on the server: put your own GUID here, never a friend's
private const val DB_NAME = "2056ce44-fb68-4fb5-a13e-4177c1c56aca"

object RetrofitClient {
    private val json = Json {
        // a field the server adds later is skipped, not a crash
        ignoreUnknownKeys = true
        // the place fields are sent even while they are null, so every task on the server has them
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        // set once here, so the four functions in TaskApi never repeat it
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("X-DB-NAME", DB_NAME)
                .build()
            chain.proceed(request)
        }
        // one line in Logcat for each call: the method, the URL, the status code and the time
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    val api: TaskApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TaskApi::class.java)
}
