package fr.uge.booqin_android.api

import fr.uge.booqin_android.model.Book
import fr.uge.booqin_android.model.PageResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BookService {
    @GET("api/v1/books/search")
    suspend fun searchBooks(
        @Query("title") title: String?,
        @Query("author") author: String?,
        @Query("dateMin") dateMin: String?,
        @Query("dateMax") dateMax: String?,
        @Query("page") page:
        Int = 0,
        @Query("size") size: Int = 10
    ): PageResponse<Book>


    @GET("api/v1/books/{isbn}")
    suspend fun getBookDetails(@Path("isbn") isbn: String): Book
}
