package com.example.workshop.auth

/**
 * EXEMPLE PRATIQUE D'AUTHENTIFICATION 360SmartConnect
 * 
 * Ce fichier montre comment implémenter l'authentification 360SmartConnect
 * de manière simple et réutilisable dans toute application Android.
 */

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// =============================================================================
// MODÈLES DE DONNÉES
// =============================================================================

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val username: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val token: String
)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val token: String) : AuthState()
    data class Error(val message: String, val code: Int = 0) : AuthState()
}

// =============================================================================
// API INTERFACE
// =============================================================================

interface Auth360SmartConnectApi {
    @POST("/auth")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}

// =============================================================================
// REPOSITORY D'AUTHENTIFICATION
// =============================================================================

class SmartConnect360AuthRepository {
    companion object {
        // Endpoints 360SmartConnect
        const val DEV_ENDPOINT = "https://apiv2preprod.360sc.yt/"
        const val PROD_ENDPOINT = "https://apiv2.360sc.yt/"
        
        // Credentials par défaut (développement uniquement)
        const val DEV_USERNAME = "360sc_Duhalde"
        const val DEV_PASSWORD = "360sc_Duhalde"
    }
    
    private val api: Auth360SmartConnectApi by lazy {
        Retrofit.Builder()
            .baseUrl(DEV_ENDPOINT) // Changer selon environnement
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(Auth360SmartConnectApi::class.java)
    }
    
    /**
     * Authentification sur la plateforme 360SmartConnect
     */
    suspend fun authenticate(username: String, password: String): AuthState {
        return try {
            Log.d("360SmartConnect", "Tentative de connexion pour: $username")
            
            val request = LoginRequest(username, password)
            val response = api.login(request)
            
            Log.d("360SmartConnect", "Connexion réussie - Token: ${response.token.take(10)}...")
            AuthState.Success(response.token)
            
        } catch (e: HttpException) {
            val errorMessage = when (e.code()) {
                401 -> "Identifiants incorrects"
                403 -> "Accès refusé - permissions insuffisantes"
                404 -> "Service d'authentification non trouvé"
                500 -> "Erreur serveur - réessayer plus tard"
                else -> "Erreur HTTP ${e.code()}: ${e.message()}"
            }
            
            Log.e("360SmartConnect", "Erreur HTTP ${e.code()}: $errorMessage")
            AuthState.Error(errorMessage, e.code())
            
        } catch (e: Exception) {
            Log.e("360SmartConnect", "Erreur de connexion", e)
            AuthState.Error("Erreur de connexion: ${e.localizedMessage}")
        }
    }
    
    /**
     * Test de connexion avec les identifiants par défaut
     */
    suspend fun testAuthentication(): AuthState {
        return authenticate(DEV_USERNAME, DEV_PASSWORD)
    }
}

// =============================================================================
// VIEWMODEL
// =============================================================================

class Auth360ViewModel : ViewModel() {
    private val authRepository = SmartConnect360AuthRepository()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    var storedToken: String? = null
        private set
    
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Username et password requis")
            return
        }
        
        _authState.value = AuthState.Loading
        
        viewModelScope.launch {
            val result = authRepository.authenticate(username, password)
            _authState.value = result
            
            // Stocker le token si succès
            if (result is AuthState.Success) {
                storedToken = result.token
                Log.d("360SmartConnect", "Token stocké pour utilisation future")
            }
        }
    }
    
    fun testLogin() {
        _authState.value = AuthState.Loading
        
        viewModelScope.launch {
            val result = authRepository.testAuthentication()
            _authState.value = result
            
            if (result is AuthState.Success) {
                storedToken = result.token
            }
        }
    }
    
    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Idle
        }
    }
    
    fun logout() {
        storedToken = null
        _authState.value = AuthState.Idle
    }
}

// =============================================================================
// INTERFACE UTILISATEUR COMPOSE
// =============================================================================

@Composable
fun SmartConnect360LoginScreen(
    viewModel: Auth360ViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val authState by viewModel.authState.collectAsState()
    var username by remember { mutableStateOf(SmartConnect360AuthRepository.DEV_USERNAME) }
    var password by remember { mutableStateOf(SmartConnect360AuthRepository.DEV_PASSWORD) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        
        // Titre
        Text(
            text = "360SmartConnect",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Champ Username
        OutlinedTextField(
            value = username,
            onValueChange = { 
                username = it
                viewModel.clearError()
            },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Champ Password
        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it
                viewModel.clearError()
            },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Boutons de connexion
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bouton Login
            Button(
                onClick = { viewModel.login(username, password) },
                enabled = authState !is AuthState.Loading,
                modifier = Modifier.weight(1f)
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Login")
                }
            }
            
            // Bouton Test
            OutlinedButton(
                onClick = { viewModel.testLogin() },
                enabled = authState !is AuthState.Loading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Test Dev")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Affichage des résultats
        when (authState) {
            is AuthState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "✅ Connexion Réussie",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Token: ${authState.token.take(20)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.logout() }
                        ) {
                            Text("Logout")
                        }
                    }
                }
            }
            
            is AuthState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "❌ Erreur de Connexion",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (authState.code != 0) {
                                "Code ${authState.code}: ${authState.message}"
                            } else {
                                authState.message
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            else -> {
                // État idle ou loading - afficher les credentials par défaut
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "ℹ️ Identifiants de Test",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Username: ${SmartConnect360AuthRepository.DEV_USERNAME}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Password: ${SmartConnect360AuthRepository.DEV_PASSWORD}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Endpoint: ${SmartConnect360AuthRepository.DEV_ENDPOINT}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// UTILISATION SIMPLE
// =============================================================================

/**
 * EXEMPLE D'UTILISATION SIMPLE :
 * 
 * 1. Copier ce fichier dans votre projet
 * 2. Ajouter les dépendances Retrofit + Moshi
 * 3. Utiliser SmartConnect360LoginScreen() dans votre Composable
 * 4. Le token JWT sera automatiquement géré
 * 
 * @Composable
 * fun MyApp() {
 *     SmartConnect360LoginScreen()
 * }
 */

object SmartConnect360Helper {
    /**
     * Test rapide de l'authentification
     */
    suspend fun quickTest(): Boolean {
        val repository = SmartConnect360AuthRepository()
        val result = repository.testAuthentication()
        
        return when (result) {
            is AuthState.Success -> {
                println("✅ Test réussi - Token: ${result.token.take(10)}...")
                true
            }
            is AuthState.Error -> {
                println("❌ Test échoué - ${result.message}")
                false
            }
            else -> false
        }
    }
    
    /**
     * Test avec credentials personnalisés
     */
    suspend fun testWithCredentials(username: String, password: String): String? {
        val repository = SmartConnect360AuthRepository()
        val result = repository.authenticate(username, password)
        
        return when (result) {
            is AuthState.Success -> result.token
            is AuthState.Error -> {
                Log.e("360SmartConnect", result.message)
                null
            }
            else -> null
        }
    }
}