# Skin Diagnosia

Plateforme d'analyse de peau par IA avec marketplace de marques partenaires.

## Architecture

| Couche | Technologie |
|--------|-------------|
| Frontend | Angular 18 (à initialiser) |
| Backend | Java 21 + Spring Boot 3.3 |
| Base de données | PostgreSQL 16 |
| Stockage | MinIO (compatible S3) |
| Paiements | Stripe |
| Auth | JWT (3 rôles) |

### Rôles

- **ROLE_ADMIN** — Super admin (validation marques, plans, commissions)
- **ROLE_MARQUE** — Vendeurs abonnés (produits, stats)
- **ROLE_USER** — Utilisateurs finaux (analyses, recommandations)

## Démarrage rapide

### Prérequis

- Java 21, Maven 3.9+
- Docker & Docker Compose

### Lancer l'infrastructure

```bash
cd skin-diagnosia
docker compose up -d postgres minio
```

### Lancer le backend

```bash
cd backend
cp ../.env.example ../.env   # optionnel
mvn spring-boot:run
```

- API : http://localhost:8080
- Swagger : http://localhost:8080/swagger-ui.html

### Compte admin par défaut

| Champ | Valeur |
|-------|--------|
| Email | `admin@skindiagnosia.com` |
| Mot de passe | `Admin123!` |

## Endpoints principaux

| Endpoint | Méthode | Rôle | Description |
|----------|---------|------|-------------|
| `/api/auth/register` | POST | Public | Inscription |
| `/api/auth/login` | POST | Public | Connexion |
| `/api/auth/me` | GET | Auth | Profil courant |
| `/api/user/analyse` | POST | USER | Upload + analyse IA |
| `/api/user/historique` | GET | USER | Historique analyses |
| `/api/marque/produits` | GET | MARQUE | Mes produits |
| `/api/marque/stats` | GET | MARQUE | Statistiques |
| `/api/admin/marques` | GET | ADMIN | Gestion marques |
| `/api/admin/statistiques` | GET | ADMIN | Stats globales |
| `/api/plans` | GET | Public | Plans d'abonnement |

## Structure du projet

```
skin-diagnosia/
├── backend/          # Spring Boot API
├── frontend/         # Angular 18 (à créer)
├── docker-compose.yml
└── README.md
```

## Phases de développement

- [x] **Phase 1** — Fondations (auth JWT, schéma DB, endpoints de base)
- [ ] **Phase 2** — Analyse IA réelle + matching produits complet
- [ ] **Phase 3** — Dashboard marques + Stripe abonnements
- [ ] **Phase 4** — Dashboard admin complet
- [ ] **Phase 5** — Frontend Angular
- [ ] **Phase 6** — Emails / WhatsApp
- [ ] **Phase 7** — CI/CD + déploiement

## Tests

```bash
cd backend
mvn test
```
