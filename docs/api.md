### API REST

## Swagger UI

Après démarrage de l’application, ouvrir `http://localhost:8080/swagger-ui.html`.
Le document brut est disponible sur `/v3/api-docs` (JSON) et `/v3/api-docs.yaml`.
Les chemins Swagger et OpenAPI sont publics. Les routes protégées nécessitent
un JWT valide : appeler d’abord `POST /api/auth/login`, puis cliquer sur
**Authorize** et coller la valeur de `accessToken` sans préfixe `Bearer`.
Swagger UI ajoutera l’en-tête `Authorization: Bearer …` pour les opérations
marquées comme protégées. Les contrôles de rôle et de tenant sont toujours
effectués par le serveur.

## Conventions

- Les corps et réponses sont des objets JSON.
- Les identifiants de tenant et d’utilisateur sont des UUID.
- Une route tenant-scoped vérifie le claim `tenantId` du JWT contre le paramètre
  de chemin. Les routes `/api/admin/**` sont transversales et exigent
  `SUPER_ADMIN`.
- Exemples ci-dessous : UUID, domaines et secrets fictifs. Ne pas utiliser de
  vrai mot de passe dans un environnement partagé.

## Routes

### `POST /api/tenants` — inscrire une entreprise

Authentification : aucune. Réponse `201` contenant le tenant et son premier
compte `OWNER`. Le mot de passe est encodé avant stockage et n’apparaît pas dans
la réponse.

```json
{
  "name": "Société Démo",
  "ownerName": "Camille Exemple",
  "ownerEmail": "camille@example.test",
  "ownerPassword": "ExempleFictif-2026"
}
```

Exemple de réponse :

```json
{
  "tenantId": "11111111-1111-4111-8111-111111111111",
  "tenantName": "Société Démo",
  "ownerId": "22222222-2222-4222-8222-222222222222",
  "ownerName": "Camille Exemple",
  "ownerEmail": "camille@example.test",
  "ownerStatus": "ACTIVE",
  "ownerRole": "OWNER",
  "ownerCreatedAt": "2026-01-15T10:30:00"
}
```

### `POST /api/auth/login` — obtenir un JWT

Authentification : aucune. Réponse `200`; le jeton expire après 900 secondes.

```json
{"email":"camille@example.test","password":"ExempleFictif-2026"}
```

```json
{"accessToken":"<jwt-fictif>","tokenType":"Bearer","expiresIn":900}
```

### `POST /api/tenants/{tenantId}/users` — créer un utilisateur

Authentification : JWT `OWNER` ou `ADMIN`; le claim `tenantId` doit correspondre
au chemin. `OWNER` peut demander `ADMIN` ou `USER`; `ADMIN` uniquement `USER`.
Si `role` est omis, le DTO initialise le rôle à `USER`. Le serveur refuse
`OWNER` et `SUPER_ADMIN` sur cette route. Réponse `201`; aucun mot de passe ni
hash n’est renvoyé.

```json
{"name":"Alex Démo","email":"alex@example.test","password":"ExempleFictif-2026","role":"USER"}
```

### `GET /api/tenants/{tenantId}/users` — lister les utilisateurs du tenant

Authentification : JWT `OWNER` ou `ADMIN`; `tenantId` doit correspondre au
claim du jeton. Réponse `200`, éventuellement une liste vide.

### Routes d’administration

Toutes les routes ci-dessous exigent un JWT avec le rôle `SUPER_ADMIN` et
agissent à l’échelle de la plateforme, sans restriction au tenant du jeton.

### CRUD des projets — `/api/admin/projects`

Ces routes sont utilisables directement depuis Swagger UI après connexion d’un
JWT `SUPER_ADMIN` via **Authorize**. Elles gèrent des projets globaux, sans
association ni filtre tenant. Le frontend expose la même gestion dans la
navigation **Projets** de la console SUPER_ADMIN.

| Méthode | Chemin | Résultat |
|---|---|---|
| `GET` | `/api/admin/projects` | `200`, liste globale (vide si aucun projet) |
| `GET` | `/api/admin/projects/{projectId}` | `200`, ou `404` si absent |
| `POST` | `/api/admin/projects` | `201`, projet créé |
| `PUT` | `/api/admin/projects/{projectId}` | `200`, ou `404` si absent |
| `DELETE` | `/api/admin/projects/{projectId}` | `204`, ou `404` si absent |

Les corps de création et de remplacement (PUT complet) ont le même schéma :
`name` est obligatoire, non blanc, et limité à 150 caractères. Le service
retire les espaces périphériques du nom. `description` est facultative et
sans longueur maximale applicative définie; une chaîne blanche est enregistrée
comme `null`. L’UUID et `createdAt` sont générés par le serveur. Les doublons
de nom ne sont pas interdits par le modèle actuel.

```json
{
  "name": "Programme Horizon",
  "description": "Coordination des initiatives de la plateforme."
}
```

Réponse `201`/`200` :

```json
{
  "id": "33333333-3333-4333-8333-333333333333",
  "name": "Programme Horizon",
  "description": "Coordination des initiatives de la plateforme.",
  "createdAt": "2026-12-11T09:30:00"
}
```

Une validation invalide donne `400`; l’absence ou l’expiration d’un jeton
donne `401`; un rôle différent de `SUPER_ADMIN` donne `403`. La suppression
est définitive. Swagger affiche les opérations, schémas, contraintes et
exemples pour essayer les cinq routes sans outil externe.

### CRUD des sites — `/api/admin/websites`

Routes réservées à `SUPER_ADMIN`, globales et indépendantes d’un tenant.

| Méthode | Chemin | Résultat |
|---|---|---|
| `GET` | `/api/admin/websites` | `200`, liste des sites |
| `GET` | `/api/admin/websites/{id}` | `200`, ou `404` si absent |
| `POST` | `/api/admin/websites` | `201`, site créé |
| `PUT` | `/api/admin/websites/{id}` | `200`, ou `404` si absent |
| `DELETE` | `/api/admin/websites/{id}` | `204`, `404` si absent, `409` s’il est utilisé |

Le seul champ modifiable est `name`, obligatoire, non blanc, 150 caractères
maximum; les espaces périphériques sont retirés. Les noms ne sont pas uniques.
Un site référencé par au moins un compte ne peut pas être supprimé (`409`);
supprimez ou rattachez d’abord ses comptes.

```json
{"name":"Site Démo"}
```

### CRUD des comptes — `/api/admin/accounts`

Routes réservées à `SUPER_ADMIN`, globales et indépendantes d’un tenant. Chaque
compte a un seul site obligatoire; un site peut être associé à plusieurs
comptes. `websiteId` doit référencer un site existant. Le compte expose aussi
un identifiant de connexion, `createdAt`, `lastModification` et
`passwordAvailable`. Les réponses CRUD n’incluent aucun secret. Toutes ces
routes restent réservées à `SUPER_ADMIN`.

| Méthode | Chemin | Résultat |
|---|---|---|
| `GET` | `/api/admin/accounts` | `200`, comptes avec site et dates |
| `GET` | `/api/admin/accounts/{id}` | `200`, ou `404` si absent |
| `POST` | `/api/admin/accounts/{id}/reveal-password` | `200`, révélation explicite sans cache; `409` pour un ancien secret indisponible |
| `POST` | `/api/admin/accounts` | `201`, compte créé |
| `PUT` | `/api/admin/accounts/{id}` | `200`, champs modifiables remplacés |
| `DELETE` | `/api/admin/accounts/{id}` | `204`, suppression définitive |

Le nom est obligatoire, non blanc, limité à 150 caractères et nettoyé des
espaces périphériques. L’identifiant est obligatoire et limité à 180 caractères.
Le mot de passe est requis à la création et doit comporter de 8 à 72 caractères;
il est chiffré en AES-GCM avant stockage. Lors d’un PUT, un champ `password`
absent ou blanc conserve le mot de passe existant; un secret fourni le remplace. Les
noms et identifiants ne sont pas soumis à une contrainte d’unicité dans le
modèle actuel. `createdAt` est fixé à la création; `lastModification` est
actualisé à chaque mise à jour.

```json
{
  "name": "Compte Démo",
  "identifier": "compte.demo",
  "password": "ExempleFictif-2026",
  "websiteId": "44444444-4444-4444-8444-444444444444"
}
```

Les réponses CRUD contiennent `id`, `name`, `identifier`, `passwordAvailable`,
`websiteId`, `websiteName`, `createdAt` et `lastModification`. L’indicateur
`passwordAvailable` précise uniquement si le secret est consultable par l’action
dédiée; il ne contient pas le mot de passe.

```json
{
  "id": "55555555-5555-4555-8555-555555555555",
  "name": "Compte Démo",
  "identifier": "compte.demo",
  "passwordAvailable": true,
  "websiteId": "44444444-4444-4444-8444-444444444444",
  "websiteName": "Site Démo",
  "createdAt": "2026-12-11T10:15:00",
  "lastModification": "2026-12-11T10:15:00"
}
```

Pour afficher un mot de passe disponible, solliciter explicitement
`POST /api/admin/accounts/55555555-5555-4555-8555-555555555555/reveal-password`.
La console demande confirmation avant cet appel. La route est réservée à
`SUPER_ADMIN`, désactive la mise en cache (`Cache-Control: no-store`) et renvoie
seulement ce corps sensible. Ne pas journaliser ni conserver cette réponse.

```json
{"password":"ExempleFictif-2026"}
```

Un compte avec un ancien hash BCrypt répond `409 Conflict`; il faut lui définir
un nouveau mot de passe via PUT. Un UUID inconnu répond `404`. Les réponses de
liste et fiche ne contiennent aucun secret.

Les comptes préexistants migrés sans identifiant ou avec un ancien hash restent
consultables. Pour permettre la révélation, un PUT doit renseigner un identifiant
et un nouveau mot de passe; l’ancien hash ne peut pas être converti.

Les deux groupes d’API nécessitent un JWT valide (`401`) et le rôle
`SUPER_ADMIN` (`403`). Un corps invalide ou UUID mal formé renvoie `400`; une
ressource ou un site référencé inexistant renvoie `404`. Le gestionnaire global
utilise le format JSON décrit dans la section des erreurs. Swagger UI affiche
les schémas et exemples; ces opérations peuvent aussi être essayées dans
l’interface web intégrée après connexion.

| Méthode et chemin | Comportement | Réponse de succès |
|---|---|---|
| `GET /api/admin/tenants` | Liste tous les tenants | `200`, liste |
| `GET /api/admin/tenants/{tenantId}` | Recherche un tenant par UUID | `200`, objet tenant |
| `PATCH /api/admin/tenants/{tenantId}/status` | Remplace son statut | `200`, objet tenant mis à jour |
| `GET /api/admin/tenants/{tenantId}/users` | Liste les utilisateurs associés à l’UUID | `200`, liste, éventuellement vide |
| `GET /api/admin/users/{userId}` | Recherche un utilisateur par UUID | `200`, objet utilisateur |

Corps du `PATCH` :

```json
{"status":"SUSPENDED"}
```

Les statuts de tenant acceptés par l’énumération sont `ACTIVE`, `SUSPENDED` et
`INACTIVE`. La route de liste d’utilisateurs d’un tenant ne vérifie pas que le
tenant existe : elle retourne la liste vide si aucun compte ne correspond.

## Validations et erreurs

Les annotations de validation du code produisent une réponse `400` sous cette
forme :

```json
{
  "message": "Les données envoyées sont invalides.",
  "errors": {"email": "L'adresse email n'est pas valide."}
}
```

Contraintes constatées :

| Donnée | Contraintes |
|---|---|
| Inscription : `name`, `ownerName` | obligatoires, maximum 150 caractères |
| Inscription : `ownerEmail` | obligatoire, format e-mail, maximum 180 caractères |
| Inscription : `ownerPassword` | obligatoire, de 8 à 72 caractères |
| Connexion : `email` | obligatoire, format e-mail, maximum 180 caractères |
| Connexion : `password` | obligatoire, maximum 72 caractères |
| Création utilisateur : `name` | obligatoire, maximum 150 caractères |
| Création utilisateur : `email` | obligatoire, format e-mail, maximum 180 caractères |
| Création utilisateur : `password` | obligatoire, de 8 à 72 caractères |
| Changement statut tenant : `status` | obligatoire, valeur d’énumération `TenantStatus` |

Erreurs renvoyées par le gestionnaire global :

| HTTP | Cas implémenté | Format usuel |
|---|---|---|
| `400` | validation ou `IllegalArgumentException` (notamment e-mail déjà utilisé) | `{"message":"…"}` ou objet validation ci-dessus |
| `401` | identifiants incorrects ou compte inactif | `{"message":"Identifiants incorrects"}` |
| `403` | rôle insuffisant ou refus d’accès métier traité par le gestionnaire | `{"message":"Accès interdit"}` |
| `404` | tenant ou utilisateur recherché absent | `{"message":"…"}` |
| `409` | conflit d’intégrité de données | `{"message":"Impossible d'enregistrer les données : un conflit existe."}` |
| `500` | exception non traitée par un handler plus spécifique | `{"message":"Une erreur interne est survenue. Veuillez réessayer plus tard."}` |

Le refus JWT/authentification effectué directement par Spring Security peut
produire ses réponses `401`/`403` de sécurité plutôt que le JSON du gestionnaire
global; le format dépend du filtre qui rejette la requête.
