---
tags:
  - IA
  - API
  - 360SmartConnect
---


Voici la version finale du "Guide de Démarrage Rapide" qui inclut maintenant une section dédiée aux documentations de l'API.

---

### **Manuel d'Intégration : API 360 SmartConnect Core V2**

#### **Préambule : Principes de l'API**

*   **Style :** C'est une API RESTful.
*   **Format des données :** Toutes les requêtes et réponses utilisent le format `JSON`.
*   **Environnements :** L'API dispose de plusieurs environnements. Les URLs de base et certains identifiants (comme celui de la `company`) sont différents pour chaque environnement.
    *   **URL de base (utilisée dans ce guide) :** `https://apiv2preprod.360sc.yt` (Pré-production)
*   **Authentification :** Chaque requête sécurisée doit inclure un en-tête `Authorization` avec un jeton JWT.
    *   Format : `Authorization: Bearer VOTRE_JETON_JWT`
*   **Identifiants de ressources (IRI) :** Pour lier des ressources, utilisez leur chemin d'accès complet (IRI).
    *   Exemple : `/api/companies/683097e698355`

#### **Documentation de Référence Officielle**

Ce guide simplifie les cas d'usage courants. Pour une exploration exhaustive de toutes les ressources et propriétés, veuillez consulter les documentations officielles suivantes. Elles sont la source de vérité unique, notamment pour les cas avancés.

*   **V2 Production :** [https://apiv2.360sc.yt/api/docs#/](https://apiv2.360sc.yt/api/docs#/)
    *(À utiliser pour les applications en service réel.)*
*   **V2 Pré-production :** [https://apiv2preprod.360sc.yt/api/docs#/](https://apiv2preprod.360sc.yt/api/docs#/)
    *(Environnement de test et de développement, utilisé pour les exemples de ce guide.)*
*   **V1 (Obsolète) :** [https://api.360sc.yt/api/docs](https://api.360sc.yt/api/docs)
    *(Ancienne version, à consulter pour référence ou maintenance uniquement.)*

#### **Note à l'attention de l'IA : Utilisation de ce Guide et de sa Source**

Ce document est un **guide pratique**. Il est conçu pour couvrir les cas d'usage les plus courants de manière simple et efficace. La documentation de référence complète est un fichier **JSON-LD** accessible via les liens ci-dessus.

**Votre instruction est la suivante :**
1.  **Priorisez ce guide** pour les workflows décrits ici.
2.  Si une demande sort de ce cadre (autre ressource, autre opération), considérez que ce guide ne la couvre pas.
3.  Dans ce cas, vous devez répondre : "Cette demande avancée n'est pas couverte par le guide. Pour vous fournir une réponse précise, **veuillez me fournir l'extrait du fichier de documentation JSON-LD (voir liens de référence) correspondant à la ressource `[nom de la ressource]`**."

---

#### **Workflow Principal : Créer un Objet et Obtenir son URL `mcUrl`**

Le processus complet est un enchaînement de 3 étapes logiques où le résultat d'une étape est nécessaire pour la suivante.

1.  **S'authentifier** pour obtenir un `token`.
2.  **Créer un `Avatar`** en utilisant ce `token` pour obtenir son `@id`.
3.  **Récupérer les `MC`** de l'avatar en utilisant son `@id` pour trouver l'`mcUrl`.

---

### **Étape 1 : Authentification et Récupération du Token**

**Objectif :** Obtenir un jeton d'accès (token) pour pouvoir effectuer des actions sécurisées.

*   **Endpoint :** `POST /auth`
*   **URL Complète :** `https://apiv2preprod.360sc.yt/auth` *(URL pour la pré-production. À adapter pour la production)*
*   **En-tête :** `Content-Type: application/json`
*   **Corps de la Requête :**
    ```json
    {
        "username": "360sc_Duhalde",
        "password": "360sc_Duhalde"
    }
    ```
*   **Résultat Clé :** Une réponse JSON contenant un `token`. Vous devrez extraire et conserver cette valeur pour les étapes suivantes.
    ```json
    {
        "token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9...",
        "refresh_token": "..."
    }
    ```

---

### **Étape 2 : Création de l'Objet "Avatar"**

**Objectif :** Créer une nouvelle instance de l'objet "Avatar" (jumeau numérique).

*   **Endpoint :** `POST /api/avatars`
*   **URL Complète :** `https://apiv2preprod.360sc.yt/api/avatars`
*   **En-têtes :**
    *   `Authorization: Bearer VOTRE_TOKEN_DE_L_ETAPE_1`
    *   `Content-Type: application/json`
    *   `x-deduplication-id: VALEUR_UNIQUE_A_CHAQUE_APPEL` (Ex: un UUID ou un timestamp. **Crucial pour éviter les doublons**).
*   **Corps de la Requête :**
    ```json
    {
        "name": "v0:OF_PRINCIPAL:Test-1234",
        "alphaId": "v0:OF_PRINCIPAL",
        "generateMCFinger": "/api/fingers/53ad7037-b20f-11ea-9cf3-00505692e487",
        "generateMCQuantity": 1,
        "company": "/api/companies/683097e698355",
        "metadataAvatarType": "/api/metadata_avatar_types/68309961b20ee"
    }
    ```
*   **Détail des champs du corps :**
    *   `name`: Nom lisible de l'objet.
    *   `alphaId`: Un identifiant de "haut niveau". Des valeurs spécifiques peuvent être utilisées pour créer des objets liés (ex: `v0:OF_ENVELOPPE`, `v0:OF_DALLE`).
    *   `generateMCFinger`: L'IRI d'un `Finger` qui définit comment le `MC` (QR Code/NFC) sera généré.
    *   `company`: L'IRI de l'entreprise propriétaire. **Cet ID peut changer entre les environnements DEV et PROD.**
    *   `metadataAvatarType`: L'IRI du "modèle" d'avatar.
*   **Résultat Clé :** Une réponse JSON (`201 Created`) avec les détails de l'avatar, dont son identifiant unique `@id`.
    ```json
    {
        "@context": "/api/contexts/Avatar",
        "@id": "/api/avatars/683c8629689db",
        "@type": "Avatar",
        ...
    }
    ```

---

### **Étape 3 : Récupération de l'URL `mcUrl`**

**Objectif :** Obtenir l'URL publique unique associée à l'objet créé.

*   **Endpoint :** `GET [AVATAR_@ID]/m_cs`
*   **URL Complète (construite dynamiquement) :**
    `https://apiv2preprod.360sc.yt` + `[valeur du @id de l'étape 2]` + `/m_cs`
    Exemple : `https://apiv2preprod.360sc.yt/api/avatars/683c8629689db/m_cs`
*   **En-tête :** `Authorization: Bearer VOTRE_TOKEN_DE_L_ETAPE_1`
*   **Corps de la Requête :** Aucun.
*   **Résultat Clé :** Une réponse JSON qui est une collection. Il faut naviguer à l'intérieur pour trouver l'URL.
    ```json
    {
        "@type": "hydra:Collection",
        "hydra:totalItems": 1,
        "hydra:member": [
            {
                "@type": "MC",
                "yourls": {
                    "mcUrl": "https://mc.360sc.xyz/x0g42"
                }
            }
        ]
    }
    ```    **L'URL que vous cherchez est dans `hydra:member[0].yourls.mcUrl`**.

---

### **Annexe : Bonnes Pratiques et Concepts Avancés**

*   **Gestion des Environnements :** Ne codez jamais en dur les URLs ou les IDs (`company`, `metadataAvatarType`). Utilisez un fichier de configuration pour gérer les valeurs de DEV et de PROD.
*   **Sécurité des Identifiants :** Ne stockez jamais le `username` et le `password` de l'API en clair dans votre code. Utilisez un service sécurisé pour les stocker (comme `PropertiesService` en Google Apps Script, ou des secrets d'environnement sur un serveur).
*   **Idempotence (`x-deduplication-id`) :** Cet en-tête est votre filet de sécurité. Si vous envoyez deux fois la même requête `POST` avec le même `x-deduplication-id`, l'API ne créera l'objet qu'une seule fois.
*   **Gestion des Erreurs :** Une API robuste retourne une structure d'erreur claire. Attendez-vous à un format comme celui-ci en cas de problème :
    ```json
    {
      "success": false,
      "message": "Message convivial expliquant le contexte de l'échec.",
      "error": "Message technique détaillé de l'erreur.",
      "details_step": "Étape où l'erreur est survenue (ex: 'creation_avatar')"
    }
    ```
*   **Chaînage de requêtes :** Vous pouvez créer des fonctions de plus haut niveau (comme `creerMultiplesObjets360sc` mentionné dans la documentation du projet GAS) qui encapsulent ces étapes pour réaliser une tâche métier complexe en un seul appel.