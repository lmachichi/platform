# Règles métier et écarts constatés

Ce relevé se fonde sur les méthodes exécutées, pas uniquement sur les
commentaires existants.

## Règles implémentées

- Une inscription publique crée une entreprise et son premier compte `OWNER`
  dans une transaction. Le tenant et le compte commencent avec le statut
  `ACTIVE`; le mot de passe est encodé par l’encodeur BCrypt configuré.
- Les adresses e-mail créées sont nettoyées des espaces périphériques et
  converties en minuscules. La vérification d’unicité est globale à la
  plateforme (`existsByEmail`), malgré certains commentaires qui évoquent une
  unicité au niveau du tenant.
- La création d’utilisateur requiert un créateur `OWNER` ou `ADMIN`. Un `OWNER`
  peut demander `ADMIN` ou `USER`; un `ADMIN` peut demander `USER`. La création
  de `OWNER` et `SUPER_ADMIN` est refusée dans ce parcours. Le rôle initialisé
  dans le DTO est `USER`.
- Les routes utilisateur vérifient l’égalité du claim JWT `tenantId` et de
  l’UUID du chemin. Les routes d’administration sont réservées par annotation à
  `SUPER_ADMIN` et ont une portée plateforme.
- La connexion refuse les comptes dont le statut est différent de `ACTIVE` et
  utilise le même message que pour un mot de passe incorrect.
- Les réponses utilisateur exposent les champs explicitement copiés vers les
  DTO; elles n’exposent pas `passwordHash`.
- Les projets sont des ressources globales de la plateforme, sans tenant ni
  contrôle de périmètre tenant. Leur CRUD `/api/admin/projects` est réservé au
  rôle `SUPER_ADMIN`.
- Le nom du projet est requis, non blanc et limité à 150 caractères; le service
  le nettoie des espaces périphériques. La description est facultative; une
  valeur blanche devient `null`. Le modèle ne limite pas sa longueur côté
  application et n’impose pas l’unicité des noms.
- L’UUID et `createdAt` sont générés à la création. Le remplacement PUT conserve
  ces valeurs et remplace le nom et la description. La suppression est
  définitive. La table `projects` est gérée par Hibernate au démarrage selon
  `spring.jpa.hibernate.ddl-auto` de la configuration active.
- Les sites (`websites`) et comptes (`accounts`) sont des ressources globales,
  gérées uniquement par `SUPER_ADMIN`, sans rattachement au tenant courant.
- Un compte possède exactement un site obligatoire (`website_id` non nullable);
  un site peut être associé à plusieurs comptes. La création et le changement
  d’association vérifient que le site existe.
- Le nom du site et du compte est obligatoire, non blanc et limité à 150
  caractères; les espaces périphériques sont retirés. Les noms ne sont pas
  uniques. Pour les nouveaux comptes et les mises à jour, l’identifiant est
  requis et limité à 180 caractères; son unicité n’est pas imposée. Une
  migration peut laisser ces champs vides sur des comptes historiques jusqu’à
  leur régularisation.
- Le mot de passe du compte est requis à sa création et doit avoir de 8 à 72
  caractères. Il est stocké chiffré en AES-GCM. Les réponses CRUD ne contiennent
  jamais le secret; seule une route de révélation distincte, appelée après
  confirmation dans la console, peut le restituer au `SUPER_ADMIN`. Sa réponse
  est marquée `Cache-Control: no-store`. Une clé dédiée d’au moins 32 caractères
  est fournie via `ACCOUNT_PASSWORD_ENCRYPTION_KEY` et doit être conservée entre
  les redémarrages. Lors d’une modification, un mot de passe absent ou vide
  conserve le texte chiffré; un mot de passe fourni le remplace. Les hashes
  BCrypt créés avant la migration sont irréversibles et doivent être remplacés.
- `createdAt` est initialisé à la création et reste inchangé. `lastModification`
  est actualisé à chaque changement des champs du compte.
- La suppression d’un site référencé par un compte est refusée avec HTTP `409`;
  le compte doit d’abord être supprimé ou affecté à un autre site. La suppression
  d’un compte est définitive. Les UUID sont générés par le serveur.
- Flyway crée ou met à jour le schéma à partir des migrations versionnées;
  Hibernate est configuré en `validate` pour vérifier ensuite les tables et
  colonnes. La relation est matérialisée par `accounts.website_id`.
- Si la table `accounts` contient déjà des lignes avant l’ajout des nouvelles
  colonnes, la migration renseigne les horodatages, mais laisse l’identifiant
  et le hash absents plutôt que de créer des identifiants ou secrets fictifs.
  L’API et l’interface signalent ces comptes afin qu’un administrateur définisse
  leurs valeurs; les nouvelles créations, elles, les exigent.

## Écarts et limites observés

- `LoginRequest` ne contient pas `tenantId`, et `AuthService.authenticate`
  appelle `findByEmail`, non `findByTenant_IdAndEmail`. L’authentification est
  donc globale par e-mail dans le code présent, en dépit des anciens commentaires
  qui disent rechercher dans un tenant précis. Si plusieurs données historiques
  partagent cet e-mail, le comportement dépend de la contrainte unique globale
  et des données présentes.
- L’entité `User` autorise `tenant == null` uniquement pour `SUPER_ADMIN`, mais
  l’initialiseur de compte super administrateur vérifie la disponibilité par
  e-mail globalement et abandonne la création s’il existe déjà un quelconque
  utilisateur avec cette adresse.
- La route `GET /api/admin/tenants/{tenantId}/users` ne valide pas l’existence
  du tenant, contrairement à `UserService.getUsersByTenant`; elle renvoie une
  liste vide lorsqu’aucun utilisateur ne correspond.
- Les commentaires de `UserRepository.findAllByTenant_Id` décrivent une
  isolation tenant pour ses consommateurs, mais les recherches d’administration
  utilisent cette même méthode avec une autorisation `SUPER_ADMIN` globale.
- `SUPER_ADMIN` est explicitement refusé par `UserService.createUser`; aucune
  route HTTP de création super administrateur n’est exposée. Le compte éventuel
  est créé au démarrage uniquement si les trois variables
  `SUPER_ADMIN_NAME`, `SUPER_ADMIN_EMAIL` et `SUPER_ADMIN_PASSWORD` sont
  renseignées et qu’aucun SUPER_ADMIN n’existe déjà.
- Les réponses d’erreur `401`/`403` des filtres Spring Security ne sont pas
  uniformisées par `GlobalExceptionHandler`, qui ne traite que les exceptions
  levées dans le traitement applicatif.
- La validation du statut PATCH vérifie la présence et la conversion vers
  l’énumération; le domaine n’implémente aucune transition interdite entre
  statuts.
