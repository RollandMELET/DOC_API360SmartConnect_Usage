---
tags:
  - AppScript
  - 360SmartConnect
  - API
---
# Ressources : 
doc de l'API : 
https://apiv2preprod.360sc.yt/api/docs#


# Création d'Objets :


## Objectif : 
Creer un objet et recupérer l'url de l'objet

Pour cela il faut  

## 1 - Recupérer le le TOKEN de connexion

faire une requéte POST à l'URL : 
```url
 https://apiv2preprod.360sc.yt/auth
```
pour la preprod

passer dans le body 
```
{
    "username": "360sc_Duhalde",
    "password": "360sc_Duhalde"
}

```

### cURL pour tester
```
curl -X POST \
  https://apiv2preprod.360sc.yt/auth \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "360sc_Duhalde",
    "password": "360sc_Duhalde"
}'
```

#### reponse : 
``` Json
{"token":"eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJpYXQiOjE3NDg3OTQxNDIsImV4cCI6MTc0ODc5Nzc0Miwicm9sZXMiOltdLCJ1c2VybmFtZSI6IjM2MHNjX0R1aGFsZGUiLCJ1c2VyX2lkIjoxMzk0LCJlbWFpbCI6ImFkbWluLUR1aGFsZGVAMzYwc2MuaW8iLCJjb21wYW55X2lkIjoiNjgzMDk3ZTY5ODM1NSIsImNvbXBhbnlfbmFtZSI6IkR1aGFsZGUiLCJpc19hbm9ueW1vdXMiOmZhbHNlLCJjb21wYW55X2lkX2ZhY3R1cmF0aW9uIjoiZHVoYWxkZSIsImNvbXBhbnlfY2F0ZWdvcmllcyI6WzFdfQ.QwIu5esafYagLyhiquc_NYCUIwErUuzHOX_ZtaQhwxFiRrnkZh-1K-oeVnR7ZHCC8YgiEcxTIwYBhYHKWhiawWpCIlII1W5dF9dWXikmkRRJwlasLU55HfOtc0CS-NtqYZPv7agN7MuPIQpa8WSlXJJiB3WZsoVd_yKGzT0pKzQpdSaqREevdL7VJ59tBQf1R-AXJQQCICfUG3xY8up47u8kbIowqbjIgfXWaHhXE3ruecD9A6KB4tCUZ74sJV1toBYDn0hON-G-aZKHFPUhb_x64zTbzVwwB7XOtUz8T3Zmliv9rsl6x23nCff0J42seIOsF0CRBLAcweWSxL-EcLFEO5MywCsyA2MvrB2PNZZiyj92TWN1T9_IaL5ay9L_ZocEOO2XQzIWKJy5oo-k3SV8yvZyzodXMSWjckodCRE7gbyqFd14_io_Wze0wsEeauqq6gQBttAs4dWkYNOX-I2q0hhnsiA2UeHMwwKbngxKj4JLg6Pyqyug_zzKgQU6UTo2ZkoK3jVJu6sjugTaEUDVHwUFIpxQ_9k6RnsMiu8FqIi66XqLLBuI0TVrsS4jyrVFzMtWB3bRWf7C-9xQqFLAm47v6Ls4ec0pp3pVtOLol3qpdAWnoQzvqOPhPjbYVhjvQmWgP6ambxYBDPjq4s1I8tcSePcUTpx-4Eu0p5I","refresh_token":"3de088916d23ba0c9203ec6995f78c2dd90a3fd7054d33d19e6b6e49077753774271242905ea14458c8c6afabd84ea9f5f6eaedfb78d6de76fc3be1e3496074f"}
```

```json
{"token":"eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJpYXQiOjE3NDg3OTg2ODcsImV4cCI6MTc0ODgwMjI4Nywicm9sZXMiOltdLCJ1c2VybmFtZSI6IjM2MHNjX0R1aGFsZGUiLCJ1c2VyX2lkIjoxMzk0LCJlbWFpbCI6ImFkbWluLUR1aGFsZGVAMzYwc2MuaW8iLCJjb21wYW55X2lkIjoiNjgzMDk3ZTY5ODM1NSIsImNvbXBhbnlfbmFtZSI6IkR1aGFsZGUiLCJpc19hbm9ueW1vdXMiOmZhbHNlLCJjb21wYW55X2lkX2ZhY3R1cmF0aW9uIjoiZHVoYWxkZSIsImNvbXBhbnlfY2F0ZWdvcmllcyI6WzFdfQ.RlIjjIZQiuwnn3Qhts22qu40KtZ2RCXrbwmeY8O3jJh6MLiWGJjN3wEXSQDO4pPnj_6c5Da6A-HyUc-2lxzZ6SHeSo-FLjMRk7TxYnNqCfF7-DpENcnJxX6evWnViNddtWNxhYAf8wkTSzcNNSz-_ENOjlrd1bzSZAECvvsj3_U993xpoo6GFsWh6s1Me_B6lL7bTfhWNZd7kLXtjnYJelpTL5QcH-OKqSg0cAPuX87fgTmMAB3TJ-tn0rhNE5tp4OU18D6rLoXE1ypYdXNqTKH_iliE5tKHdMnZfq2NVk2gNyR-pQx6XIPf-lYAngY0jUlhwcVpoDmlbyLN2h1AXV_dqrCpAHyN1l3LPLUU1DCi6nsn06h8UI1TbwlXAU0AnTdR9wI13_jwYYAEjeaZlSpFsLMetZ6-QRjflYsl_3qNSBakHCYVOE7s-SAyeYTvIog_zukTxLfpBqqHWUX8WwW3oLJPXtf3b8HO50me4ARD2WNcnefxn107OYFpiH6gGA_2cbOa54IjdTKcIsi34vd3MuYQdWB4eDeIen1Wjo2Ctw8tELmb2Xw6NE8q_GM18t4VDE0gixEdXPy7ktYaFt4yTg7Twd5aa8KWVyhqeA6_g6CXUK7ikm_lj5WMVYwhKU2phAh0pqRYSHdi7MBfjYHNYrH6ndkJe3vqQODbI48","refresh_token":"5ea5a6aec19fc78dc631f3c533fa1f2691cefc24e58fb59838961e7f9d22fc62c545dd585bbe2551efffe858c8552e03f4ddd86de296a0ffcf9dc492a62ea115"}
```




## 2 - Faire un requete POST pour creer l'objet

faire une requéte POST  à l'URL : 
```url
https://apiv2preprod.360sc.yt/api/avatars
```
pour la preprod

```
Header : 
Authorization: Bearer <token>
x-deduplication-id: <autoincrement> ou <random>

Body: 
{
    "name": "v0:OF_PRINCIPAL:Test",
    "alphaId": "v0:OF_PRINCIPAL",
    "generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
    "generateMCQuantity": 1,
    "company": "/api/companies/683097e698355",
    "metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"
}
```

### cURL pour tester

J'ai creer un fichier "creer_avatar.sh" pour tester 
le voici  ⬇️ : 

```
#!/bin/bash

  

# --- Déclaration des Variables ---

  

# 1. Votre Token d'authentification (REMPLACEZ CECI PAR VOTRE VRAI TOKEN)

TOKEN="eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJpYXQiOjE3NDg3OTQxNDIsImV4cCI6MTc0ODc5Nzc0Miwicm9sZXMiOltdLCJ1c2VybmFtZSI6IjM2MHNjX0R1aGFsZGUiLCJ1c2VyX2lkIjoxMzk0LCJlbWFpbCI6ImFkbWluLUR1aGFsZGVAMzYwc2MuaW8iLCJjb21wYW55X2lkIjoiNjgzMDk3ZTY5ODM1NSIsImNvbXBhbnlfbmFtZSI6IkR1aGFsZGUiLCJpc19hbm9ueW1vdXMiOmZhbHNlLCJjb21wYW55X2lkX2ZhY3R1cmF0aW9uIjoiZHVoYWxkZSIsImNvbXBhbnlfY2F0ZWdvcmllcyI6WzFdfQ.QwIu5esafYagLyhiquc_NYCUIwErUuzHOX_ZtaQhwxFiRrnkZh-1K-oeVnR7ZHCC8YgiEcxTIwYBhYHKWhiawWpCIlII1W5dF9dWXikmkRRJwlasLU55HfOtc0CS-NtqYZPv7agN7MuPIQpa8WSlXJJiB3WZsoVd_yKGzT0pKzQpdSaqREevdL7VJ59tBQf1R-AXJQQCICfUG3xY8up47u8kbIowqbjIgfXWaHhXE3ruecD9A6KB4tCUZ74sJV1toBYDn0hON-G-aZKHFPUhb_x64zTbzVwwB7XOtUz8T3Zmliv9rsl6x23nCff0J42seIOsF0CRBLAcweWSxL-EcLFEO5MywCsyA2MvrB2PNZZiyj92TWN1T9_IaL5ay9L_ZocEOO2XQzIWKJy5oo-k3SV8yvZyzodXMSWjckodCRE7gbyqFd14_io_Wze0wsEeauqq6gQBttAs4dWkYNOX-I2q0hhnsiA2UeHMwwKbngxKj4JLg6Pyqyug_zzKgQU6UTo2ZkoK3jVJu6sjugTaEUDVHwUFIpxQ_9k6RnsMiu8FqIi66XqLLBuI0TVrsS4jyrVFzMtWB3bRWf7C-9xQqFLAm47v6Ls4ec0pp3pVtOLol3qpdAWnoQzvqOPhPjbYVhjvQmWgP6ambxYBDPjq4s1I8tcSePcUTpx-4Eu0p5I"

  

# 2. URL de l'endpoint de l'API

API_URL="https://apiv2preprod.360sc.yt/api/avatars"

  

# 3. ID de déduplication (généré dynamiquement)

DEDUPLICATION_ID="test-avatar-$(date +%s)-$$" # Ajout de $$ pour plus d'unicité (PID du shell)

  

# 4. Corps de la requête JSON

# Utiliser des guillemets simples pour le JSON global facilite la gestion des guillemets doubles à l'intérieur.

# Ou, si votre JSON devient complexe, le stocker dans un fichier et utiliser -d @fichier.json est une bonne option.

JSON_PAYLOAD='{

"name": "v0:OF_PRINCIPAL:TestBash",

"alphaId": "v0:OF_PRINCIPAL",

"generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",

"generateMCQuantity": 1,

"company": "/api/companies/683097e698355",

"metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"

}'

  

# --- Exécution de la commande cURL ---

  

echo "Envoi de la requête à : ${API_URL}"

echo "Avec le token : ${TOKEN:0:20}..." # Affiche les 20 premiers caractères du token pour vérification

echo "Avec l'ID de déduplication : ${DEDUPLICATION_ID}"

echo "Avec le payload : ${JSON_PAYLOAD}"

  

curl -X POST \

"${API_URL}" \

-H "Authorization: Bearer ${TOKEN}" \

-H "Content-Type: application/json" \

-H "x-deduplication-id: ${DEDUPLICATION_ID}" \

-d "${JSON_PAYLOAD}"

  

echo # Ajoute une nouvelle ligne à la fin pour une meilleure lisibilité du prompt suivant
```

**Rendez le script exécutable :** 
Ouvrez votre Terminal, naviguez jusqu'au répertoire où vous avez enregistré le fichier, et tapez :
    
    ```
    chmod +x creer_avatar.sh
    ```


 **Exécutez le script :**
    
    ```
    ./creer_avatar.sh
    ```

#### reponse : 
```
{"@context":"\/api\/contexts\/Avatar",
"@id":"\/api\/avatars\/683c8629689db",
"@type":"Avatar",
"id":"683c8629689db",
"name":"v0:OF_PRINCIPAL:TestBash",
"enabled":true,
"enabledDate":"2025-06-01T16:56:12+00:00",
"creationDate":"2025-06-01T16:56:12+00:00",
"alphaId":"v0:OF_PRINCIPAL",
"identifiers":[],
"private":false,
"customFields":[]}
```

## 3 - recupérer l'URL de l'objet

faire une requéte GET  à l'URL : 
```url
https://apiv2preprod.360sc.yt
```
pour la preprod
```

GET [create-avatar-response].@id/m_cs

Header : 
Authorization: Bearer <token>
```

Script pour tester
```
#!/bin/bash

# --- Déclaration des Variables ---

# 1. Votre Token d'authentification (REMPLACEZ CECI PAR VOTRE VRAI TOKEN)
TOKEN="VOTRE_TOKEN_ACTUEL" # Le même token que pour la création

# 2. L'identifiant de l'avatar obtenu lors de la création
# Important: Prenez la valeur du champ "@id" de la réponse de création.
AVATAR_AT_ID="/api/avatars/683c8629689db" # << ASSUREZ-VOUS QUE C'EST LE BON ID DE VOTRE TEST

# 3. URL de base de l'API
API_BASE_URL="https://apiv2preprod.360sc.yt"

# 4. Suffixe spécifique
SUFFIX_PATH="/m_cs"

# 5. Construction de l'URL complète
FULL_URL="${API_BASE_URL}${AVATAR_AT_ID}${SUFFIX_PATH}"

# --- Exécution de la commande cURL ---

echo "Envoi de la requête GET à : ${FULL_URL}"
echo "Avec le token : ${TOKEN:0:20}..."

curl -X GET \
  "${FULL_URL}" \
  -H "Authorization: Bearer ${TOKEN}"

echo # Nouvelle ligne pour la lisibilité
```



### réponses
```
rollandmelet@MacBook-Pro-de-Rolland GAS-CreationObejt360sc % ./recup_url.sh
Envoi de la requête GET à : https://apiv2preprod.360sc.yt/api/avatars/683c8629689db/m_cs
Avec le token : eyJ0eXAiOiJKV1QiLCJh...
{"@context":"\/api\/contexts\/MC","@id":"\/api\/avatars\/683c8629689db\/m_cs","@type":"hydra:Collection","hydra:totalItems":1,"hydra:member":[{"@id":"\/api\/m_cs\/683c86296937d","@type":"MC","id":"683c86296937d","name":"Duhalde - 92072ec9-3c64-450e-8db7-274c9fffa14d","avatar":"\/api\/avatars\/683c8629689db","yourls":{"@id":"\/api\/yourls\/683c86296a0c1","@type":"Yourls","id":"683c86296a0c1","short":"x0g42","mc":"\/api\/m_cs\/683c86296937d","mcUrl":"https:\/\/mc.360sc.xyz\/x0g42","finger":"\/api\/fingers\/53ad7037-b20f-11ea-9cf3-00505692e487","routeParameters":[],"creationDate":"2025-06-01T16:56:12+00:00","isActive":true},"creationDate":"2025-06-01T16:56:12+00:00","pairedUp":true,"enabled":true,"tracked":false}]}
rollandmelet@MacBook-Pro-de-Rolland GAS-CreationObejt360sc % 
```

en version plus propre : 
```
{
    "@context": "/api/contexts/MC",
    "@id": "/api/avatars/683c8629689db/m_cs", // L'URL que vous avez interrogée
    "@type": "hydra:Collection",             // Indique que la réponse est une collection d'éléments
    "hydra:totalItems": 1,                   // Il y a 1 élément dans cette collection
    "hydra:member": [                        // Voici le tableau des membres (éléments) de la collection
        {                                    // C'est le premier (et unique) membre
            "@id": "/api/m_cs/683c86296937d",
            "@type": "MC",
            "id": "683c86296937d",
            "name": "Duhalde - 92072ec9-3c64-450e-8db7-274c9fffa14d",
            "avatar": "/api/avatars/683c8629689db", // Lien vers l'avatar parent
            "yourls": {                          // Cet objet est très intéressant ! "yourls" fait souvent référence à un service de raccourcissement d'URL.
                "@id": "/api/yourls/683c86296a0c1",
                "@type": "Yourls",
                "id": "683c86296a0c1",
                "short": "x0g42",                    // Le code court de l'URL
                "mc": "/api/m_cs/683c86296937d",
                "mcUrl": "https://mc.360sc.xyz/x0g42", // <<< VOILÀ L'URL QUE VOUS CHERCHEZ PROBABLEMENT !
                "finger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
                "routeParameters": [],
                "creationDate": "2025-06-01T16:56:12+00:00",
                "isActive": true
            },
            "creationDate": "2025-06-01T16:56:12+00:00",
            "pairedUp": true,
            "enabled": true,
            "tracked": false
        }
    ]
}

```

le resultat recherché est : 
"mcUrl": "https://mc.360sc.xyz/x0g42",

# en resumé : 

Absolument ! Voici une synthèse des étapes que nous avons suivies en utilisant `cURL` pour créer un objet "Avatar" sur la plateforme 360SC et ensuite récupérer une URL spécifique associée à cet avatar :

**Objectif Général :** Créer un nouvel "Avatar" et obtenir son URL "mcUrl" via l'API de 360SC.

---

**Étape 1 : Authentification et Récupération du Token d'Accès**

*   **Objectif :** Obtenir un jeton (token) d'authentification pour pouvoir effectuer des actions sécurisées sur l'API.
*   **Action :** Envoyer une requête `POST` à l'endpoint d'authentification.
    *   **URL :** `https://apiv2preprod.360sc.yt/auth`
    *   **Méthode HTTP :** `POST`
    *   **En-tête important :** `Content-Type: application/json` (pour indiquer que nous envoyons du JSON).
    *   **Corps de la requête (Payload) :** Un objet JSON contenant les identifiants.
        ```json
        {
            "username": "360sc_Duhalde",
            "password": "360sc_Duhalde"
        }
        ```
*   **Résultat Clé :** Une réponse JSON contenant un `token` (le jeton d'accès JWT) et un `refresh_token`.
    *   **Utilisation :** Le `token` obtenu ici est indispensable pour toutes les requêtes suivantes nécessitant une authentification.

---

**Étape 2 : Création de l'Objet "Avatar"**

*   **Objectif :** Créer une nouvelle instance de l'objet "Avatar" sur la plateforme.
*   **Action :** Envoyer une requête `POST` à l'endpoint de création des avatars, en utilisant le token obtenu à l'étape 1.
    *   **URL :** `https://apiv2preprod.360sc.yt/api/avatars`
    *   **Méthode HTTP :** `POST`
    *   **En-têtes importants :**
        *   `Authorization: Bearer VOTRE_TOKEN` (où `VOTRE_TOKEN` est le jeton de l'étape 1).
        *   `Content-Type: application/json`.
        *   `x-deduplication-id: VALEUR_UNIQUE` (pour éviter la création de doublons accidentels, par exemple `test-avatar-TIMESTAMP`).
    *   **Corps de la requête (Payload) :** Un objet JSON décrivant les propriétés du nouvel avatar.
        ```json
        {
            "name": "v0:OF_PRINCIPAL:TestBash", // Ou un autre nom de test
            "alphaId": "v0:OF_PRINCIPAL",
            "generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
            "generateMCQuantity": 1,
            "company": "/api/companies/683097e698355",
            "metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"
        }
        ```
*   **Résultat Clé :** Une réponse JSON confirmant la création de l'avatar (souvent avec un code HTTP `201 Created`). Cette réponse contient les détails de l'avatar créé, et surtout son identifiant unique, notamment le champ `@id` (par exemple, `/api/avatars/683c8629689db`).
    *   **Utilisation :** L'identifiant `@id` de l'avatar est nécessaire pour l'étape suivante.

---

**Étape 3 : Récupération de l'URL "mcUrl" associée à l'Avatar**

*   **Objectif :** Obtenir une URL spécifique (nommée `mcUrl`) qui est liée à l'avatar que nous venons de créer.
*   **Action :** Envoyer une requête `GET` à un endpoint construit dynamiquement en utilisant l'identifiant `@id` de l'avatar créé à l'étape 2 et le token de l'étape 1.
    *   **Construction de l'URL :**
        1.  Prendre l'URL de base : `https://apiv2preprod.360sc.yt`
        2.  Ajouter la valeur du champ `@id` de la réponse de l'étape 2 (ex: `/api/avatars/683c8629689db`).
        3.  Ajouter le suffixe `/m_cs`.
        4.  URL finale : `https://apiv2preprod.360sc.yt/api/avatars/683c8629689db/m_cs`
    *   **Méthode HTTP :** `GET`
    *   **En-têtes importants :**
        *   `Authorization: Bearer VOTRE_TOKEN` (toujours le même token de l'étape 1, tant qu'il est valide).
*   **Résultat Clé :** Une réponse JSON. À l'intérieur de cette réponse, nous avons trouvé l'URL désirée en naviguant dans la structure :
    `responseBody['hydra:member']['yourls']['mcUrl']`
    (par exemple, `https://mc.360sc.xyz/x0g42`).

---

**Résumé des Principes Clés Démontrés :**

1.  **Authentification basée sur un Token :** Nécessité d'un premier appel pour obtenir un token, qui est ensuite utilisé pour les appels suivants.
2.  **Méthodes HTTP :** Utilisation de `POST` pour créer des ressources (authentification, création d'avatar) et de `GET` pour récupérer des informations sur une ressource existante.
3.  **En-têtes HTTP :** Cruciaux pour spécifier le type de contenu (`Content-Type`), l'autorisation (`Authorization`), et d'autres méta-informations (`x-deduplication-id`).
4.  **Payloads JSON :** Les données envoyées au serveur (pour la création) et reçues du serveur sont au format JSON.
5.  **Chaînage des Requêtes :** La sortie d'une requête (le token, l'ID de l'avatar) devient une entrée nécessaire pour la requête suivante.
6.  **Navigation dans les Réponses JSON :** Il faut comprendre la structure de la réponse JSON pour extraire les informations pertinentes.

Ce processus est typique des interactions avec de nombreuses API RESTful. Chaque étape a été testée individuellement avec `cURL`, ce qui nous donne une grande confiance pour maintenant traduire cette logique en Google Apps Script.