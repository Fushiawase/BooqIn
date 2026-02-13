package fr.uge.booqin_android.api

import fr.uge.booqin_android.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("api/v1/login")
    suspend fun login(@Body user: User): Response<Unit>

    @POST("auth/register")
    suspend fun register(@Body user: User): Response<Unit>
}
