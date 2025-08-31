# 🔐 Guide d'Authentification 360SmartConnect

## 📋 **Vue d'Ensemble**

Ce document détaille la méthode d'authentification utilisée dans l'application Duhalde URRATS Workshop pour se connecter à la plateforme 360SmartConnect.

---

## 🏗️ **Architecture d'Authentification**

### **Flux d'Authentification Complet**
```
LoginScreen → LoginViewModel → AuthRepository → 360SmartConnect API → Token JWT → MainActivity
```

### **Composants Clés**
- **LoginActivity.kt** : Point d'entrée principal
- **LoginScreen.kt** : Interface utilisateur Compose
- **LoginViewModel.kt** : Logique métier et état
- **AuthRepository.kt** : Communication API
- **TokenProvider** : Gestion des tokens JWT

---

## 🔧 **Configuration API**

### **Endpoints 360SmartConnect**
```properties
# Environment Development
API_ENTRYPOINT_V2=https://apiv2preprod.360sc.yt
API_ENTRYPOINT_V1=https://apipreprod.360sc.yt

# Environment Production  
API_ENTRYPOINT_V2=https://apiv2.360sc.yt
API_ENTRYPOINT_V1=https://api.360sc.yt
```

### **Endpoint d'Authentification**
```
POST {API_ENTRYPOINT_V2}/auth
Content-Type: application/json
```

---

## 📝 **Modèles de Données**

### **LoginRequest.kt**
```kotlin
@JsonClass(generateAdapter = true)
data class LoginRequest(
    val username: String,
    val password: String
)
```

### **LoginResponse.kt**
```kotlin
@JsonClass(generateAdapter = true)
data class LoginResponse(
    val token: String  // Token JWT pour authentification
)
```

### **États UI (LoginUiState.kt)**
```kotlin
sealed class LoginUiState {
    object Idle : LoginUiState()           // État initial
    object Loading : LoginUiState()        // Chargement en cours
    data class Success(val token: String) : LoginUiState()  // Connexion réussie
    data class Error(val message: String, val code: Int) : LoginUiState()  // Erreur
}
```

---

## 🌐 **Implémentation API (AuthRepository.kt)**

### **Configuration Retrofit**
```kotlin
interface AuthApi {
    @POST("/auth")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}

class AuthRepository {
    private val api: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_ENTRYPOINT_V2)  // Endpoint V2
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}
```

### **Méthode de Connexion**
```kotlin
suspend fun login(request: LoginRequest): Result<LoginResponse> = try {
    val response = api.login(request)
    Result.Success(response)
} catch (e: HttpException) {
    Log.e("AuthRepository", "HTTP error: ${e.code()}", e)
    Result.Error("Network error: ${e.message()}", e.code())
} catch (e: Exception) {
    Log.e("AuthRepository", "Error logging in", e)
    Result.Error("Network error: ${e.localizedMessage}")
}
```

---

## 🎯 **Logique Métier (LoginViewModel.kt)**

### **Processus de Connexion**
```kotlin
fun login() {
    // 1. Validation des champs
    if (username.isBlank() || password.isBlank()) {
        _uiState.value = LoginUiState.Error("Champs requis", 0)
        return
    }
    
    // 2. Changement d'état vers Loading
    _uiState.value = LoginUiState.Loading
    
    // 3. Appel API asynchrone
    viewModelScope.launch {
        when (val result = authRepository.login(LoginRequest(username, password))) {
            is Result.Success -> {
                // Sauvegarder identifiants
                credentialsRepository.saveCredentials(username, password)
                
                // Stocker token JWT
                tokenProvider.setToken(result.data.token)
                
                // Succès de connexion
                _uiState.value = LoginUiState.Success(result.data.token)
            }
            is Result.Error -> {
                _uiState.value = LoginUiState.Error(result.message, result.code)
            }
        }
    }
}
```

### **Gestion des Identifiants Sauvegardés**
```kotlin
fun loadSavedCredentials() {
    val savedUsername = credentialsRepository.getSavedUsername()
    val savedPassword = credentialsRepository.getSavedPassword()
    
    if (savedUsername != null && savedPassword != null) {
        username = savedUsername
        password = savedPassword
    }
}
```

---

## 🖥️ **Interface Utilisateur (LoginScreen.kt)**

### **Identifiants par Défaut (Mode Dev)**
```kotlin
val defaultUsername = if (BuildConfig.FLAVOR == "dev") {
    "360sc_Duhalde"  // Username dev
} else {
    ""
}

val defaultPassword = if (BuildConfig.FLAVOR == "dev") {
    "360sc_Duhalde"  // Password dev
} else {
    ""
}
```

### **Champs de Saisie**
```kotlin
// Champ Username
OutlinedTextField(
    value = username,
    onValueChange = { username = it },
    label = { Text("Nom d'utilisateur") },
    singleLine = true,
    modifier = Modifier.fillMaxWidth()
)

// Champ Password avec visibilité toggle
OutlinedTextField(
    value = password,
    onValueChange = { password = it },
    label = { Text("Mot de passe") },
    visualTransformation = if (passwordVisible) 
        VisualTransformation.None 
    else 
        PasswordVisualTransformation(),
    trailingIcon = {
        IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
                imageVector = if (passwordVisible) 
                    Icons.Filled.VisibilityOff 
                else 
                    Icons.Filled.Visibility,
                contentDescription = "Toggle password visibility"
            )
        }
    }
)
```

### **Gestion des Erreurs**
```kotlin
if (uiState is LoginUiState.Error) {
    Text(
        text = when ((uiState as LoginUiState.Error).code) {
            401 -> "Identifiants incorrects"
            403 -> "Accès refusé"
            404 -> "Service non trouvé"
            500 -> "Erreur serveur"
            else -> "Erreur inconnue: ${uiState.message}-${uiState.code}"
        },
        color = MaterialTheme.colorScheme.error
    )
}
```

---

## 🔑 **Gestion des Tokens JWT**

### **Stockage du Token**
```kotlin
// Après connexion réussie
tokenProvider.setToken(result.data.token)
```

### **Utilisation du Token**
Le token JWT est utilisé pour toutes les requêtes API ultérieures via des intercepteurs Retrofit qui ajoutent automatiquement :
```
Authorization: Bearer {jwt_token}
```

---

## 🧪 **Test de l'Authentification**

### **Credentials de Test (Environnement Dev)**
```
Username: 360sc_Duhalde
Password: 360sc_Duhalde
Endpoint: https://apiv2preprod.360sc.yt/auth
```

### **Test avec cURL**
```bash
curl -X POST https://apiv2preprod.360sc.yt/auth \
  -H "Content-Type: application/json" \
  -d '{
    "username": "360sc_Duhalde",
    "password": "360sc_Duhalde"
  }'
```

### **Réponse Attendue**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## 🚀 **Intégration dans une Nouvelle Application**

### **1. Ajouter les Dépendances**
```kotlin
// build.gradle.kts (app)
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-moshi:2.9.0")
implementation("com.squareup.moshi:moshi-kotlin:1.14.0")
implementation("com.squareup.moshi:moshi-kotlin-codegen:1.14.0")
```

### **2. Configurer les Endpoints**
```properties
# app/env.dev.properties
API_ENTRYPOINT_V2=https://apiv2preprod.360sc.yt
```

### **3. Implémenter les Modèles**
Copier les classes :
- `LoginRequest.kt`
- `LoginResponse.kt`
- `LoginUiState.kt`

### **4. Créer le Repository**
```kotlin
class AuthRepository {
    private val api = Retrofit.Builder()
        .baseUrl("https://apiv2preprod.360sc.yt/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(AuthApi::class.java)
    
    suspend fun login(username: String, password: String): LoginResponse {
        return api.login(LoginRequest(username, password))
    }
}
```

### **5. Implémenter l'UI**
Utiliser Jetpack Compose avec le pattern MVVM comme dans `LoginScreen.kt`

---

## 🔒 **Sécurité**

### **Bonnes Pratiques Implémentées**
- **Tokens JWT** : Authentification stateless
- **HTTPS** : Communication chiffrée
- **Sauvegarde locale** : Identifiants chiffrés (CredentialsRepository)
- **Gestion d'erreurs** : Messages adaptés selon code HTTP
- **Validation côté client** : Champs obligatoires

### **Recommandations**
- ✅ Utiliser HTTPS uniquement
- ✅ Implémenter refresh token si disponible
- ✅ Nettoyer les credentials en mémoire après usage
- ✅ Gérer l'expiration des tokens
- ✅ Implémenter retry logic pour les erreurs réseau

---

## 📊 **Workflow Complet**

```mermaid
sequenceDiagram
    participant U as User
    participant LS as LoginScreen
    participant VM as LoginViewModel
    participant AR as AuthRepository
    participant API as 360SmartConnect
    
    U->>LS: Saisit credentials
    LS->>VM: login()
    VM->>AR: login(request)
    AR->>API: POST /auth
    API-->>AR: JWT token
    AR-->>VM: Success(token)
    VM->>VM: Save credentials
    VM->>VM: Store token
    VM-->>LS: Success state
    LS->>LS: Navigate to MainActivity
```

---

## 🛠️ **Dépannage**

### **Erreurs Communes**

| Code | Message | Solution |
|------|---------|----------|
| 401 | Unauthorized | Vérifier username/password |
| 403 | Forbidden | Vérifier permissions utilisateur |
| 404 | Not Found | Vérifier endpoint API |
| 500 | Server Error | Contacter admin 360SmartConnect |

### **Debug**
```kotlin
// Activer logs détaillés
Log.d("Auth", "Request: $request")
Log.d("Auth", "Response: $response")
Log.d("Auth", "Token: ${response.token}")
```

---

**Cette documentation permet de reproduire intégralement l'authentification 360SmartConnect dans toute nouvelle application Android.** 🚀