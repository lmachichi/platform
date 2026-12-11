# Migrations de base de données

Le schéma est géré par Flyway. Les scripts versionnés sont dans
`src/main/resources/db/migration/`; Hibernate vérifie ensuite le schéma avec
`spring.jpa.hibernate.ddl-auto=validate` et ne le modifie pas.

## Versions

- `V0_1__creer_schema_historique.sql` crée `tenants` et `users` sur une base vide.
- `V2__ressources_globales_et_identifiants_comptes.sql` crée les tables globales
  `projects`, `websites` et `accounts`, puis ajoute les champs de compte manquants
  sans écraser de colonnes déjà présentes.
- `V3__chiffrer_restituable_comptes.sql` ajoute le stockage chiffré réversible
  des mots de passe de comptes.

Les profils réels `.properties` activent Flyway et la baseline en version `1`.
La migration historique est numérotée `0.1`, avant cette baseline, afin de ne
pas entrer en collision avec la ligne de baseline version `1` d’une base déjà
enregistrée. Sur une base déjà peuplée sans `flyway_schema_history`, Flyway
l’enregistre à la version 1 et exécute V2. Sur une base vide, il exécute les
migrations 0.1 puis 2. Les fichiers portant seulement le suffixe
`.properties.txt` ne sont pas chargés comme configuration Spring Boot.
Les colonnes d’horodatage utilisent `DATETIME` sans précision fractionnaire,
compatible avec le serveur annoncé comme MySQL 5.5 dans le journal fourni.

## Comptes déjà présents

Pour ne pas fabriquer des identifiants ni des mots de passe, V2 initialise les
dates manquantes, mais laisse l’identifiant absent sur les anciennes lignes si
aucune valeur n’existait. V3 ajoute la colonne de texte chiffré sans tenter de
convertir les anciens hashes BCrypt, qui sont non réversibles. Un SUPER_ADMIN
doit modifier ces comptes et saisir un nouveau mot de passe avant qu’il puisse
être restitué par `POST /api/admin/accounts/{id}/reveal-password` (sinon cette
route répond `409`). Les listes et fiches ne contiennent aucun secret. Les
nouvelles créations exigent ces informations directement.

La clé de chiffrement n’est pas stockée dans le dépôt ni dans la base. Définir
`ACCOUNT_PASSWORD_ENCRYPTION_KEY` dans l’environnement de lancement IntelliJ
avec une valeur aléatoire d’au moins 32 caractères. Ne pas la faire tourner sans
déchiffrer/réchiffrer les valeurs existantes; une clé perdue rend ces mots de
passe irrécupérables.

Sous Git Bash, génère une clé à copier dans la variable d’environnement
`ACCOUNT_PASSWORD_ENCRYPTION_KEY` de la configuration Run IntelliJ :

```bash
openssl rand -base64 32
```

Avant le premier démarrage contre une base partagée, faire une sauvegarde et
vérifier que le profil actif pointe vers la base voulue. Flyway lance les
migrations au démarrage; la vérification d’intégration avec la base distante
dépend de la disponibilité et des droits du compte MySQL.
