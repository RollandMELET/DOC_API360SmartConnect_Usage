---
tags:
  - 360SmartConnect
  - API
  - Documentation
---
Parfait, je vais intégrer ces précisions importantes et ajouter le nouveau chapitre. Voici la documentation mise à jour :

---

## 0. Introduction et Objectif Global

Ce document décrit le processus d'interaction avec l'API 360SmartConnect (par exemple, `apiv2preprod.360sc.yt` pour l'environnement de développement/pré-production) pour :
1.  S'authentifier et obtenir un jeton (token) d'accès.
2.  Créer un nouvel objet de type "Avatar".
3.  Récupérer une URL spécifique (`mcUrl`) associée à l'avatar nouvellement créé.

Ce guide est structuré pour une compréhension progressive, allant des concepts de base aux détails techniques.

**Public Cible :**
*   **Débutants :** Pour comprendre le flux et reproduire les étapes.
*   **Experts :** Pour une référence rapide des endpoints, paramètres et structures.
*   **Agents IA (Coder Agents) :** Pour une analyse structurée des requêtes, réponses et dépendances de données.

**Environnements :**
Il est crucial de noter qu'il existe différentes URL et potentiellement différents identifiants (comme l'ID de compagnie) selon l'environnement :
*   **Développement/Pré-production :** `https://apiv2preprod.360sc.yt` (utilisé dans les exemples de ce document)
*   **Production :** Une URL distincte (non spécifiée ici, à obtenir de l'administrateur système)

**Ressource Officielle de l'API :**
Pour des informations exhaustives, consultez la documentation officielle (adaptez le lien si nécessaire pour l'environnement de production) :
[https://apiv2preprod.360sc.yt/api/docs#](https://apiv2preprod.360sc.yt/api/docs#)

---

## 1. Concepts Clés (Pour Débutants et IA)

Avant de plonger dans les étapes, comprenons quelques termes :

*   **API (Application Programming Interface) :** Une interface qui permet à différents logiciels de communiquer entre eux.
*   **REST (Representational State Transfer) :** Un style d'architecture pour concevoir des API.
*   **HTTP (HyperText Transfer Protocol) :** Le protocole utilisé pour la communication.
    *   **Méthodes HTTP :** `POST` (créer/mettre à jour), `GET` (récupérer).
*   **URL (Uniform Resource Locator) :** L'adresse d'une ressource (ex: `https://apiv2preprod.360sc.yt/auth`).
*   **Endpoint :** Une URL spécifique d'une API (ex: `/auth`, `/api/avatars`).
*   **Headers (En-têtes) :** Informations supplémentaires avec une requête/réponse (ex: `Content-Type`, `Authorization`).
*   **Body (Corps) :** Données principales envoyées/reçues, souvent en JSON.
*   **JSON (JavaScript Object Notation) :** Format d'échange de données.
*   **Token (Jeton) :** Chaîne sécurisée pour authentification/autorisation.
*   **cURL :** Outil en ligne de commande pour tester les API.
*   **Environnements (Dev/Prod) :** Systèmes distincts pour le développement/test (Dev, Pré-production) et l'utilisation réelle (Production). Les configurations (URL, certains ID) peuvent varier.

---

## 2. Vue d'Ensemble du Processus (Pour Tous)

Le processus complet se déroule en trois étapes séquentielles :

1.  **Authentification :**
    *   **Action :** Envoyer vos identifiants.
    *   **Résultat :** Recevoir un `token` d'accès.
2.  **Création de l'Objet "Avatar" :**
    *   **Action :** Envoyer les détails de l'avatar, en utilisant le `token`.
    *   **Résultat :** Recevoir l'identifiant unique (`@id`) de l'avatar créé.
3.  **Récupération de l'URL de l'Objet :**
    *   **Action :** Interroger un endpoint spécifique lié à l'avatar (avec son `@id` et le `token`).
    *   **Résultat :** Recevoir des données contenant l'URL `mcUrl`.

**Dépendances des Données :**
*   Le `token` (Étape 1) est requis pour les Étapes 2 et 3.
*   L'`@id` de l'avatar (Étape 2) est requis pour l'Étape 3.

---

## 3. Guide Détaillé des Étapes (Pour Débutants et Référence)

### Étape 1 : Récupérer le Token de Connexion

**Objectif :** Obtenir un `token` d'authentification.

**A. Configuration de la Requête :**

*   **Méthode HTTP :** `POST`
*   **URL de l'Endpoint :**
    ```url
    https://apiv2preprod.360sc.yt/auth
    ```
    *(URL pour l'environnement de développement/pré-production)*
*   **En-têtes (Headers) :**
    *   `Content-Type: application/json`
*   **Corps de la Requête (Body - Format JSON) :**
    ```json
    {
        "username": "360sc_Duhalde",
        "password": "360sc_Duhalde"
    }
    ```

**B. Exemple avec cURL :**
```bash
curl -X POST \
  https://apiv2preprod.360sc.yt/auth \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "360sc_Duhalde",
    "password": "360sc_Duhalde"
}'
```

**C. Réponse Attendue (Format JSON) :**
```json
{
    "token": "eyJ0eXAiOiJKV1QiLCJhbG...Eu0p5I",
    "refresh_token": "3de088916d23ba0c92...ea115"
}
```
**Action :** Copiez la valeur du champ `token`.

---

### Étape 2 : Créer l'Objet "Avatar"

**Objectif :** Créer une nouvelle instance d'un objet "Avatar".

**Prérequis :** `token` valide de l'Étape 1.

**A. Configuration de la Requête :**

*   **Méthode HTTP :** `POST`
*   **URL de l'Endpoint :**
    ```url
    https://apiv2preprod.360sc.yt/api/avatars
    ```
    *(URL pour l'environnement de développement/pré-production)*
*   **En-têtes (Headers) :**
    *   `Authorization: Bearer <VOTRE_TOKEN>`
    *   `Content-Type: application/json`
    *   `x-deduplication-id: <VALEUR_UNIQUE>`
        *(Une valeur aléatoire ou incrémentale qui doit être **différente à chaque appel** pour éviter la prise en compte multiple d'un appel à l'API. Ex: `test-avatar-$(date +%s)-$$`)*
*   **Corps de la Requête (Body - Format JSON) :**
    ```json
    {
        "name": "v0:OF_PRINCIPAL:Test", // Nom de l'objet dans la plateforme 360SmartConnect
        "alphaId": "v0:OF_PRINCIPAL", // Propriété "haut niveau" de l'objet. Pour Duhalde, valeurs possibles: "v0:OF_ENVELOPPE", "v0:OF_DALLE", "v0:OF_TOIT", "v0:OF_ELEC", "v0:OF_PRINCIPAL"
        "generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
        "generateMCQuantity": 1,
        "company": "/api/companies/683097e698355", // Identifiant de l'entreprise dans 360SmartConnect. Peut différer entre Dev/Prod. Pour Duhalde en Dev: "/api/companies/683097e698355"
        "metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"
    }
    ```

**B. Exemple avec cURL (Script `creer_avatar.sh`) :**
```bash
#!/bin/bash

TOKEN="VOTRE_TOKEN_OBTENU_A_L_ETAPE_1"
API_URL="https://apiv2preprod.360sc.yt/api/avatars" # Adaptez si environnement de Prod
DEDUPLICATION_ID="test-avatar-$(date +%s)-$$"

JSON_PAYLOAD='{
    "name": "v0:OF_PRINCIPAL:TestBash",
    "alphaId": "v0:OF_PRINCIPAL",
    "generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
    "generateMCQuantity": 1,
    "company": "/api/companies/683097e698355", # ID Duhalde en Dev
    "metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"
}'

curl -X POST \
  "${API_URL}" \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "Content-Type: application/json" \
  -H "x-deduplication-id: ${DEDUPLICATION_ID}" \
  -d "${JSON_PAYLOAD}"
echo
```

**C. Réponse Attendue (Format JSON) :**
```json
{
    "@context": "/api/contexts/Avatar",
    "@id": "/api/avatars/683c8629689db", // Identifiant unique de l'avatar créé
    "@type": "Avatar",
    "id": "683c8629689db",
    "name": "v0:OF_PRINCIPAL:TestBash",
    // ... autres champs
}
```
**Action :** Copiez la valeur du champ `@id`.

---

### Étape 3 : Récupérer l'URL de l'Objet (`mcUrl`)

**Objectif :** Obtenir l'URL `mcUrl` associée à l'avatar créé.

**Prérequis :** `token` (Étape 1), `@id` de l'avatar (Étape 2).

**A. Configuration de la Requête :**

*   **Méthode HTTP :** `GET`
*   **URL de l'Endpoint :** Construite dynamiquement :
    `[URL_BASE_API]` + `[AVATAR_AT_ID]` + `/m_cs`
    Exemple (Dev) : `https://apiv2preprod.360sc.yt/api/avatars/683c8629689db/m_cs`
*   **En-têtes (Headers) :**
    *   `Authorization: Bearer <VOTRE_TOKEN>`
*   **Corps de la Requête (Body) :** Aucun.

**B. Exemple avec cURL (Script `recup_url.sh`) :**
```bash
#!/bin/bash

TOKEN="VOTRE_TOKEN_OBTENU_A_L_ETAPE_1"
AVATAR_AT_ID="/api/avatars/ID_DE_L_AVATAR_OBTENU_A_L_ETAPE_2"

API_BASE_URL="https://apiv2preprod.360sc.yt" # Adaptez si environnement de Prod
SUFFIX_PATH="/m_cs"
FULL_URL="${API_BASE_URL}${AVATAR_AT_ID}${SUFFIX_PATH}"

curl -X GET \
  "${FULL_URL}" \
  -H "Authorization: Bearer ${TOKEN}"
echo
```

**C. Réponse Attendue (Format JSON) :**
```json
{
    "@context": "/api/contexts/MC",
    "@id": "/api/avatars/683c8629689db/m_cs",
    "@type": "hydra:Collection",
    "hydra:totalItems": 1,
    "hydra:member": [
        {
            // ... autres champs
            "yourls": {
                // ... autres champs
                "mcUrl": "https://mc.360sc.xyz/x0g42", // <<< C'EST L'URL RECHERCHÉE !
                // ... autres champs
            }
            // ... autres champs
        }
    ]
}
```
**Résultat Final :** La valeur du champ `mcUrl`.

---

## 4. Tableau Récapitulatif des Variables et Paramètres (Pour Experts et IA)

| Nom de Variable (Conceptuel) | Valeur Exemple / Type        | Origine / Source                                    | Description                                                                                                                                                                   | Utilisé dans Étape(s) |
| :--------------------------- | :--------------------------- | :-------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------- |
| **URLs de Base et Endpoints** |                              |                                                     |                                                                                                                                                                               |                       |
| `API_BASE_URL`               | `https://apiv2preprod.360sc.yt` | Documentation API                                   | URL de base de l'API. **Varie selon l'environnement** (Dev/Pré-production vs. Production). L'exemple est pour Dev/Pré-prod.                                                  | 1, 2, 3               |
| `AUTH_ENDPOINT`              | `/auth`                      | Documentation API                                   | Chemin pour l'authentification.                                                                                                                                               | 1                     |
| `AVATARS_ENDPOINT`           | `/api/avatars`               | Documentation API                                   | Chemin pour la gestion des avatars.                                                                                                                                           | 2                     |
| `MCS_SUFFIX_PATH`            | `/m_cs`                      | Documentation API                                   | Suffixe pour obtenir les informations MC de l'avatar.                                                                                                                         | 3                     |
| **Identifiants d'Authentification (Entrée)** |                              |                                                     |                                                                                                                                                                               |                       |
| `USERNAME`                   | `"360sc_Duhalde"`            | Fourni par l'utilisateur/administrateur             | Nom d'utilisateur pour l'authentification.                                                                                                                                    | 1 (Body)              |
| `PASSWORD`                   | `"360sc_Duhalde"`            | Fourni par l'utilisateur/administrateur             | Mot de passe pour l'authentification.                                                                                                                                         | 1 (Body)              |
| **Token d'Authentification (Sortie/Entrée)** |                              |                                                     |                                                                                                                                                                               |                       |
| `ACCESS_TOKEN`               | `eyJ0eXAi...` (JWT)          | Réponse de l'Étape 1 (champ `token`)                | Jeton d'accès Bearer.                                                                                                                                                         | 2 (Header), 3 (Header)|
| **En-têtes HTTP Communs**    |                              |                                                     |                                                                                                                                                                               |                       |
| `Content-Type`               | `application/json`           | Standard HTTP                                       | Indique que le corps de la requête est en JSON.                                                                                                                               | 1 (Header), 2 (Header)|
| `Authorization`              | `Bearer <ACCESS_TOKEN>`      | Construit avec `ACCESS_TOKEN`                       | En-tête d'authentification.                                                                                                                                                   | 2 (Header), 3 (Header)|
| **Paramètres de Création d'Avatar (Entrée)** |                              |                                                     |                                                                                                                                                                               |                       |
| `x-deduplication-id`         | `test-avatar-...` (String)   | Généré par le client (unique par requête)           | Valeur aléatoire ou incrémentale, **différente à chaque appel**, pour éviter la prise en compte multiple d'une requête et prévenir la création de doublons.                       | 2 (Header)            |
| `avatar.name`                | `"v0:OF_PRINCIPAL:Test"`     | Défini par l'utilisateur/application                | Nom de l'objet tel qu'il apparaîtra dans la plateforme 360SmartConnect.                                                                                                       | 2 (Body)              |
| `avatar.alphaId`             | `"v0:OF_PRINCIPAL"`          | Défini par l'utilisateur/application                | Propriété "haut niveau" de l'objet. Pour Duhalde, exemples: `v0:OF_ENVELOPPE` (Enveloppe), `v0:OF_DALLE` (Dalle), `v0:OF_TOIT` (Toit), `v0:OF_ELEC` (Elec), `v0:OF_PRINCIPAL` (Objet principal). | 2 (Body)              |
| `avatar.generateMCFinger`    | `"/api/fingers/..."`         | ID de ressource existante (Finger)                  | Référence à une empreinte (finger).                                                                                                                                           | 2 (Body)              |
| `avatar.generateMCQuantity`  | `1` (Integer)                | Défini par l'utilisateur/application                | Quantité à générer.                                                                                                                                                           | 2 (Body)              |
| `avatar.company`             | `"/api/companies/..."`       | ID de ressource existante (Company)                 | Identifiant de l'entreprise dans 360SmartConnect. **Peut différer entre Dev/Prod**. Pour Duhalde en Dev : `"/api/companies/683097e698355"`.                                    | 2 (Body)              |
| `avatar.metadataAvatarType`  | `"/api/metadata_avatar_types/..."` | ID de ressource existante (MetadataAvatarType)    | Référence à un type de métadonnées d'avatar.                                                                                                                                  | 2 (Body)              |
| **Identifiants d'Avatar (Sortie/Entrée)** |                              |                                                     |                                                                                                                                                                               |                       |
| `AVATAR_RESOURCE_ID`         | `"/api/avatars/..."`         | Réponse de l'Étape 2 (champ `@id`)                  | Identifiant unique de la ressource Avatar.                                                                                                                                    | 3 (URL Path)          |
| **URL Cible (Sortie)**       |                              |                                                     |                                                                                                                                                                               |                       |
| `FINAL_MC_URL`               | `https://mc.360sc.xyz/...`   | Réponse de l'Étape 3 (`hydra:member[0].yourls.mcUrl`) | L'URL finale recherchée.                                                                                                                                                      | (Résultat final)      |

---

## 5. Pour les Experts et l'Automatisation (IA)

**Points Clés pour l'Implémentation :**

1.  **Gestion des Tokens :** Durée de vie limitée, prévoir refresh ou ré-authentification. Stockage sécurisé.
2.  **Gestion des Erreurs :** Vérifier codes HTTP (`200`, `201`, `400`, `401`, `403`, `404`, `409`, `5xx`). Analyser corps des erreurs.
3.  **Idempotence (`x-deduplication-id`) :** Essentiel pour les `POST` pour éviter doublons. Doit être unique à chaque *tentative* d'appel.
4.  **Extraction de Données JSON :** Utiliser des parseurs robustes.
5.  **Configuration d'Environnement :** Paramétrer `API_BASE_URL` et autres ID spécifiques à l'environnement (comme `avatar.company`). Gérer identifiants de connexion de manière sécurisée.
6.  **Journalisation (Logging) :** Pour débogage.

---

## 6. Synthèse : Le Processus Complet comme une Opération Unique

Si l'on considère l'enchaînement des trois étapes comme une seule fonction ou un seul service logique, voici les paramètres d'entrée principaux requis et la sortie principale attendue.

**Objectif :** À partir des identifiants de l'utilisateur et des détails de l'avatar à créer, obtenir l'`mcUrl` finale.

**Paramètres d'Entrée Externes Requis :**

1.  `TARGET_API_BASE_URL` (String) : L'URL de base de l'API pour l'environnement cible (ex: `https://apiv2preprod.360sc.yt` pour Dev, ou l'URL de Prod).
2.  `USER_CREDENTIALS` (Object/Struct) :
    *   `username` (String) : Nom d'utilisateur pour l'authentification.
    *   `password` (String) : Mot de passe pour l'authentification.
3.  `AVATAR_DETAILS` (Object/Struct) :
    *   `name` (String) : Nom de l'avatar (pour `avatar.name`).
    *   `alphaId` (String) : Identifiant Alpha de l'avatar (pour `avatar.alphaId`).
    *   `companyId` (String) : Chemin de l'API vers la ressource entreprise (pour `avatar.company`, ex: `"/api/companies/683097e698355"`). **Important : cet ID peut varier selon l'environnement.**
    *   `fingerIdPath` (String) : Chemin de l'API vers la ressource "finger" (pour `avatar.generateMCFinger`).
    *   `metadataTypeIdPath` (String) : Chemin de l'API vers la ressource "metadata avatar type" (pour `avatar.metadataAvatarType`).
    *   `quantity` (Integer, optionnel, défaut à 1) : Pour `avatar.generateMCQuantity`.
4.  `DEDUPLICATION_ID_PROVIDER` (Function/String, optionnel mais recommandé) : Un moyen de fournir un `x-deduplication-id` unique pour la requête de création d'avatar. Si c'est une chaîne, elle doit être unique. Si c'est une fonction, elle doit retourner une chaîne unique à chaque appel.

**Processus Interne (Logique de la "Fonction") :**

1.  **Étape 1 (Authentification) :**
    *   Utiliser `TARGET_API_BASE_URL` + `/auth` et `USER_CREDENTIALS`.
    *   Récupérer `ACCESS_TOKEN`.
    *   Gérer les erreurs d'authentification.
2.  **Étape 2 (Création de l'Avatar) :**
    *   Utiliser `TARGET_API_BASE_URL` + `/api/avatars`, `ACCESS_TOKEN`, les `AVATAR_DETAILS` et un `x-deduplication-id` unique fourni par `DEDUPLICATION_ID_PROVIDER`.
    *   Construire le payload JSON avec `name`, `alphaId`, `companyId` (attention à sa validité dans l'environnement cible), `fingerIdPath`, `metadataTypeIdPath`, `quantity`.
    *   Récupérer `AVATAR_RESOURCE_ID` (le champ `@id` de la réponse).
    *   Gérer les erreurs de création.
3.  **Étape 3 (Récupération de l'URL) :**
    *   Construire l'URL : `TARGET_API_BASE_URL` + `AVATAR_RESOURCE_ID` + `/m_cs`.
    *   Utiliser `ACCESS_TOKEN`.
    *   Extraire `FINAL_MC_URL` depuis la réponse (chemin : `hydra:member[0].yourls.mcUrl`).
    *   Gérer les erreurs de récupération.

**Sortie Principale :**

*   `FINAL_MC_URL` (String) : L'URL `mcUrl` de l'objet créé.

**Sorties Intermédiaires Possibles (Optionnel, pour débogage ou usage avancé) :**

*   `ACCESS_TOKEN` (String)
*   `AVATAR_RESOURCE_ID` (String)
*   Statut de chaque étape.

Cette vue d'ensemble permet de concevoir un module ou une fonction encapsulant toute la logique, simplifiant son utilisation par d'autres parties d'une application.

---