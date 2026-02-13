package fr.uge.booqin_android.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import fr.uge.booqin_android.model.Collection

interface CollectionService {
    @GET("collections/view")
    suspend fun getUserCollections(): Set<Collection>

    @GET("collections/view/{id}")
    suspend fun getCollection(@Path("id") id: Long): Collection

    @POST("collections/new")
    suspend fun createCollection(@Body collection: Collection): Collection
}
