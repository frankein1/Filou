# Le Fil

Le Fil est une plateforme numérique dédiée à l’Aide Sociale à l’Enfance (ASE).
Elle facilite la communication sécurisée entre les enfants pris en charge par l'Aide Sociale à l'Enfance, leurs familles et les professionnels de l’ASE (éducateurs, assistants sociaux, référents…).

L'objectif est de renforcer la continuité de la prise en charge OU Faciliter le suivi de l'enfant pris en charge tout en garantissant confidentialité, traçabilité et simplicité d’usage.

Fonctionnalités principales :

- Connexion via des comptes sécurisés (Keycloak)
  
- Affichage du profil de l’enfant, avec ses données clés pour un meilleur suivi éducatif et social
  
- Centralisation des documents et souvenirs importants
  
- Hébergement de fichiers via Nextcloud

- Gestion de l’agenda de l’enfant et planification des rendez-vous

- Répertoire des contacts importants (référents, éducateurs, médecins, établissements…)
  
## Guide d'installation

### Backend

Voir [src/backend](src/backend/Readme.md).

### UI

Voir [src/ui](src/ui/Readme.md).

### Nextcloud

Un serveur Nextcloud est requis pour stocker les fichiers.  
Suivez le guide d'installation : <https://github.com/nextcloud/all-in-one#nextcloud-all-in-one>

Pour un environnement de développement : <https://docs.nextcloud.com/server/latest/developer_manual/getting_started/devenv.html>

### Serveur Keycloak

Un serveur Keycloak est requis. Le moyen le plus simple de l'exécuter localement est via Docker :

```bash
    docker run -p 9001:8080 \
    -e KEYCLOAK_ADMIN=admin \
    -e KEYCLOAK_ADMIN_PASSWORD=admin \
    quay.io/keycloak/keycloak:24.0.3 \
    start-dev
```

Créer un realm "USERS" depuis la console d'administration : <http://localhost:9000>

## Utilisation

Afin d'utiliser l'application, il faut ajouter des utilisateurs. Cela est possible à partir d'un appel API au backend.

### Création d'un client Keycloak pour le département

Il faut se connecter à la page d'administration et créer un client de type service avec authentification client.

### Récupérer un token pour ce département

```bash
curl --location 'http://localhost:9000/realms/USERS/protocol/openid-connect/token' \
--header 'Content-Type: application/x-www-form-urlencoded' \
--data-urlencode 'client_id=your-client-id' \
--data-urlencode 'grant_type=client_credentials' \
--data-urlencode 'client_secret=your-client-secret'
```

### Import des données via API

Une fois le token d'accès reçu, il est possible d'importer des utilisateurs à partir d'un fichier zip :

```bash
curl --location --globoff '{{backend_url}}/api/v1/csv-data/import' \
--header 'Authorization: Bearer {{access_token}}' \
--form 'file=@"data_tests/user_import.zip"'
```

####

Aller sur la page <http://localhost:4200> et se connecter avec un des comptes existants dans les fichiers de l'import CSV

## Licence

Ce projet est sous licence AGPL-3.0-only. (<https://www.gnu.org/licenses/agpl-3.0.html>).
