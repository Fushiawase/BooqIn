package fr.uge.booqin_android.model

data class Book(
    val isbn: String,
    val name: String,
    val authors: List<Author>,
    val releaseDate: String,
    val synopsis: String?,
    val imageUrl: String?
)