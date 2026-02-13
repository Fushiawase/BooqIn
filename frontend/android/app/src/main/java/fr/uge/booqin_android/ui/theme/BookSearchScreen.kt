package fr.uge.booqin_android.ui.theme

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.uge.booqin_android.api.RetrofitClient
import fr.uge.booqin_android.model.Book
import kotlinx.coroutines.launch
@Composable
fun BookSearchScreen(onBookSelected: (String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var dateMin by remember { mutableStateOf("") }
    var dateMax by remember { mutableStateOf("") }
    var books by remember { mutableStateOf(emptyList<Book>()) }
    var page by remember { mutableStateOf(0) }
    var totalPages by remember { mutableStateOf(1) }
    val coroutineScope = rememberCoroutineScope()

    fun fetchBooks() {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.api.searchBooks(title, author, dateMin, dateMax, page, 10)
                books = response.content
                totalPages = response.totalPages
            } catch (e: Exception) {
                Log.e("ERROR", "Erreur API dans search: ${e.message}")
            }
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Rechercher un Livre", style = MaterialTheme.typography.headlineMedium)

        TextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Titre") }
        )

        TextField(
            value = author,
            onValueChange = { author = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Auteur") }
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextField(
                value = dateMin,
                onValueChange = { dateMin = it },
                modifier = Modifier.weight(1f),
                label = { Text("Date min (YYYY-MM-DD)") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            TextField(
                value = dateMax,
                onValueChange = { dateMax = it },
                modifier = Modifier.weight(1f),
                label = { Text("Date max (YYYY-MM-DD)") }
            )
        }

        Button(onClick = {
            page = 0 // Réinitialisation à la première page
            fetchBooks()
        }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Rechercher")
        }

        Column(modifier = Modifier.padding(top = 16.dp)) {
            books.forEach { book ->
                Button(onClick = { onBookSelected(book.isbn) }, modifier = Modifier.fillMaxWidth()) {
                    Text(book.name)
                }
            }
        }

        // PAGINATION
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = { if (page > 0) { page--; fetchBooks() } }, enabled = page > 0) {
                Text("← Précédent")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text("Page ${page + 1}")

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = {
                    if (page + 1 < totalPages) {
                        page++
                        fetchBooks()
                    }
                },
                enabled = page + 1 < totalPages
            ) {
                Text("Suivant →")
            }
        }
    }
}
