# Le Fil - Backend

## Guide d'installation

### Prérequis

#### JAVA

Installer [JDK 22.0.0](https://jdk.java.net/22/)

#### PostgreSQL

Installer une base de données PostgreSQL 16 (<https://www.postgresql.org/download/>)

Créer la base de données et l'utilisateur :

```bash
psql -U postgres
create database db_backend;
create user db_user with password '*******';
GRANT ALL PRIVILEGES ON DATABASE db_backend TO db_user;
```

### Configuration

Vous devez fournir les variables d'environnement suivantes :

#### Base de données

- JDBC_URL (jdbc:postgresql://localhost:5432/db_backend)
- DB_USER (db_user)
- DB_PASSWORD (********)

#### Keycloak

- JWT_ISSUER_URI (<http://localhost:9000/realms/USERS>)
- JWT_JWK_ISSUER_URI (<http://localhost:9000/realms/USERS/protocol/openid-connect/certs>)

#### SMTP

- SMTP_HOST
- SMTP_PORT
- SMTP_USERNAME
- SMTP_PASSWORD

#### Nextcloud

- NEXTCLOUD_URL (<http://localhost:9001>)
- NEXTCLOUD_USER (admin)
- NEXTCLOUD_PASSWORD (admin)

### Démarrer l'application

Compiler avec Maven :

```bash
mvn clean package
```

Lancer :

```bash
java -jar target/ase-backend.jar
```
