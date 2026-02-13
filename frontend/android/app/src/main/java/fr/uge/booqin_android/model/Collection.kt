package fr.uge.booqin_android.model

data class Collection(
    val id: Long,
    val title: String,
    val description: String,
    val books: List<Book>
)
