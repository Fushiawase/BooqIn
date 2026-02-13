package fr.uge.booqin_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fr.uge.booqin_android.ui.theme.BookDetailScreen
import fr.uge.booqin_android.ui.theme.BookSearchScreen
import fr.uge.booqin_android.ui.theme.BooqIn_androidTheme
import fr.uge.booqin_android.ui.theme.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BooqIn_androidTheme {
                var isLoggedIn by remember { mutableStateOf(false) }
                var selectedIsbn by remember { mutableStateOf<String?>(null) }

                when {
                    !isLoggedIn -> {
                        LoginScreen(
                            onLoginSuccess = {
                                isLoggedIn = true
                            }
                        )
                    }
                    selectedIsbn == null -> {
                        BookSearchScreen { selectedIsbn = it }
                    }
                    else -> {
                        BookDetailScreen(isbn = selectedIsbn!!) { selectedIsbn = null }
                    }
                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BooqIn_androidTheme {
        Greeting("Android")
    }
}

