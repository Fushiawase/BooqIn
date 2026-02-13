package fr.uge.booqin_android.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: BookService by lazy {
        retrofit.create(BookService::class.java)
    }

    val collectionApi: CollectionService by lazy {
        retrofit.create(CollectionService::class.java)
    }

    val authApi: AuthService by lazy {
        retrofit.create(AuthService::class.java)
    }

}
