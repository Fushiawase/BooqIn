package fr.uge.booqin_android.ui.theme

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import fr.uge.booqin_android.api.RetrofitClient
import fr.uge.booqin_android.model.User

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit = {}) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Connexion ou Inscription", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nom d'utilisateur") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Button(onClick = {
                coroutineScope.launch {
                    try {
                        val user = User(username, password)
                        val response = RetrofitClient.authApi.login(user)
                        if (response.isSuccessful) {
                            Toast.makeText(context, "Connexion réussie", Toast.LENGTH_SHORT).show()
                            onLoginSuccess()
                        } else {
                            Log.e("LOGIN", "Code : ${response.code()}, Message : ${response.message()}")
                            val errorBody = response.errorBody()?.string()
                            Log.e("LOGIN", "Erreur body : $errorBody")
                            Toast.makeText(context, "Erreur de connexion : ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("LOGIN", "Exception : ${e.message}", e)
                        Toast.makeText(context, "Exception : ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }) {
                Text("Se connecter")
            }


            Spacer(modifier = Modifier.width(16.dp))

            Button(onClick = {
                coroutineScope.launch {
                    try {
                        val user = User(username, password)
                        val response = RetrofitClient.authApi.register(user)
                        if (response.isSuccessful) {
                            Toast.makeText(context, "Inscription réussie", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Erreur d'inscription", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erreur : ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }) {
                Text("S'inscrire")
            }
        }
    }
}
