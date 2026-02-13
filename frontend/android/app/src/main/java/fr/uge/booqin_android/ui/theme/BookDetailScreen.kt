package fr.uge.booqin_android.ui.theme

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import fr.uge.booqin_android.api.RetrofitClient
import fr.uge.booqin_android.model.Book

import kotlinx.coroutines.launch

@Composable
fun BookDetailScreen(isbn: String, onBack: () -> Unit) {
    var book by remember { mutableStateOf<Book?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(isbn) {
        coroutineScope.launch {
            try {
                book = RetrofitClient.api.getBookDetails(isbn)
            } catch (e: Exception) {
                Log.e("ERROR", "Erreur dans book detail : ${e.message}")
            }
            isLoading = false
        }
    }

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        book?.let {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )


                it.imageUrl?.let { url ->
                    Image(
                        painter = rememberAsyncImagePainter(url),
                        contentDescription = "Couverture du livre",
                        modifier = Modifier.size(200.dp)
                    )
                }

                if(it.authors.isNotEmpty()){
                    Text("Auteur(s) : ${it.authors.joinToString { author -> "${author.firstName} ${author.lastName}"}} ")
                }

                Text("Date de sortie : ${it.releaseDate}")

                it.synopsis?.takeIf { it.isNotBlank()}?.let { synopsis -> Text("Synopsis : ${it.synopsis}")}

                Button(onClick = { onBack() }, colors = ButtonDefaults.buttonColors(Color(0xFFd37400))) {
                    Text("Retour")
                }
            }
        }
    }
}

