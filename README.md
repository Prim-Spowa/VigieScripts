<p align="center">
  <img src="assets/logo.svg" alt="Logo VigieScripts" width="96" height="96">
</p>

# VigieScripts

Surveillance des scripts tiers d'un site web. VigieScripts visite chaque jour les pages d'un site, dresse la liste des scripts qu'elles chargent, et **alerte quand un nouveau service externe apparaît ou quand le contenu d'un script change**. Il propose aussi une Content-Security-Policy de départ et un rapport mensuel lisible par un non-développeur.

> Statut : MVP (v0.1.0). Usage mono-utilisateur, sans authentification : ne pas exposer l'API sur Internet sans protection.

## Pourquoi

Un site charge presque toujours du code qui ne lui appartient pas (statistiques, chat, publicité, widgets). Si un de ces scripts est compromis, le code malveillant s'exécute chez **tous les visiteurs**, avec les mêmes droits que le site. En décembre 2026, un script Optimizely compromis a ainsi été servi aux visiteurs de 178 organisations. Peu de PME savent quels scripts leur site charge, et encore moins quand cette liste change.

## Ce que fait VigieScripts

1. **Déclarer un site** : nom, adresse, liste de pages à visiter. Seules les URL `http` et `https` publiques sont acceptées. Les adresses locales ou privées (`localhost`, `10.x`, `192.168.x`, `169.254.x`, `.local`…) sont refusées, pour qu'on ne puisse pas se servir du serveur pour sonder un réseau interne.
2. **Scanner** : chaque page est ouverte dans un vrai navigateur (Chromium piloté par Playwright). Tous les scripts chargés sont enregistrés, y compris ceux ajoutés dynamiquement par d'autres scripts, ainsi que les scripts intégrés à la page (« inline »). Pour chaque script, une empreinte SHA-256 de son contenu est calculée. Un script est identifié par son URL sans paramètres, pour que les paramètres de cache (`?v=123`) ne créent pas de fausses alertes.
3. **Construire une référence** : le premier scan d'un site sert de référence. Il ne déclenche aucune alerte.
4. **Alerter** aux scans suivants :
   - **Nouveau service externe** : un domaine tiers jamais vu charge un script (une alerte par domaine et par scan).
   - **Code modifié** : le contenu d'un script déjà connu a changé.
   Un script « tiers » est un script dont l'hôte n'est ni le site ni un de ses sous-domaines. Les alertes se marquent « vu » une fois traitées.
5. **Proposer une Content-Security-Policy** : `script-src 'self'` plus les domaines tiers observés, `object-src 'none'`, sans `unsafe-inline`. À déployer d'abord en mode `Content-Security-Policy-Report-Only`.
6. **Générer un rapport mensuel** en français : nombre de scripts, services externes présents, changements du mois.
7. **Scanner automatiquement** chaque jour à 03:00 (configurable), ou à la demande depuis l'interface.

Si toutes les pages d'un scan échouent (site indisponible), la référence n'est pas modifiée, pour éviter de fausses alertes au scan suivant.

## Architecture

```
frontend/  Angular 22          interface : sites, scripts par domaine, alertes, CSP, rapport
backend/   Spring Boot 3.5     API REST /api, Playwright, Flyway
           └─ domain/          logique pure sans Spring (détection, CSP, rapport, validation d'URL)
db         PostgreSQL 16
```

La logique de décision est isolée dans `backend/.../domain` : elle se teste sans base de données ni navigateur. Le crawler est derrière l'interface `PageCrawler`, remplacée par un faux dans les tests.

## Prérequis

- Java 21, Maven 3.9+
- Node.js 22+
- Docker (pour PostgreSQL en local)

## Installation et lancement

```bash
# 1. Base de données
docker compose up -d

# 2. Navigateur pour Playwright (une seule fois)
cd backend
mvn -q compile exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

# 3. Serveur (http://localhost:8081)
mvn spring-boot:run

# 4. Interface (http://localhost:4201, relaie /api vers le serveur)
cd ../frontend
npm install
npm start
```

### Configuration (variables d'environnement)

| Variable | Défaut | Rôle |
|----------|--------|------|
| `DB_URL` | `jdbc:postgresql://localhost:5433/vigiescripts` | Base de données |
| `DB_USER` / `DB_PASSWORD` | `vigie` / `vigie` | Identifiants |
| `SCAN_CRON` | `0 0 3 * * *` | Heure du scan quotidien (cron Spring) |
| `CORS_ORIGIN` | `http://localhost:4201` | Origine autorisée pour l'interface |

## API

| Méthode | Route | Rôle |
|---------|-------|------|
| `POST` | `/api/sites` | Créer un site `{ name, baseUrl, pages[] }` |
| `GET` | `/api/sites` | Lister les sites |
| `POST` | `/api/sites/{id}/scan` | Lancer un scan |
| `GET` | `/api/sites/{id}/scans` | 10 derniers scans |
| `GET` | `/api/sites/{id}/scripts` | Scripts connus |
| `GET` | `/api/sites/{id}/csp` | Content-Security-Policy proposée (texte) |
| `GET` | `/api/sites/{id}/report?month=2026-12` | Rapport mensuel (texte) |
| `GET` | `/api/alerts` | Toutes les alertes |
| `POST` | `/api/alerts/{id}/ack` | Marquer une alerte comme vue |

## Tests

```bash
cd backend && mvn verify      # JUnit 5 : détection, CSP, rapport, validation d'URL, ScanService, contrôleur
cd frontend && npx ng test --watch=false && npx ng build
```

La CI GitHub Actions (`.github/workflows/ci.yml`) lance les deux suites à chaque push.

## Structure

```
backend/src/main/java/fr/primspowa/vigiescripts/
  domain/    AlertDetector, CspGenerator, ReportBuilder, HostUtil, UrlValidator
  crawler/   PageCrawler, PlaywrightPageCrawler
  service/   ScanService, SiteService, ScheduledScans
  model/     Site, KnownScript, Scan, Alert
  web/       SiteController, AlertController, ApiExceptionHandler
backend/src/main/resources/db/migration/V1__init.sql
frontend/src/app/   api.service.ts, models.ts, app.*
docs/       besoin, cahier des charges, user stories, stories techniques, documentation
```

## Limites connues

- Un script dont le contenu contient un jeton qui change à chaque requête provoquera une fausse alerte « Code modifié » (liste d'exclusion prévue).
- Pas de pages derrière une connexion, pas de notifications par e-mail, pas de rapport PDF.
- Pas d'authentification sur l'API.

## Pistes suivantes

Notifications par e-mail, export PDF du rapport, liste blanche de domaines approuvés, comptes multi-clients.

## Documentation

Les étapes de conception sont dans [`docs/`](docs/). Guide d'utilisation et de maintenance : [`docs/06-documentation.md`](docs/06-documentation.md).

## Lancer avec RepoLaunch

Le dépôt est reconnu par [RepoLaunch](https://github.com/Prim-Spowa/RepoLaunch) comme un projet « Web Node + Docker » : un `package.json` à la racine, un `docker-compose.yml` et un script `start`.

Au clic sur Lancer, RepoLaunch :
1. démarre Docker puis la base PostgreSQL (`docker compose up -d --wait`, attend que la base réponde) ;
2. installe les dépendances (`npm ci` à la racine, qui installe aussi celles du front Angular) ;
3. lance `npm start` : vérification de Java 21 (`scripts/preflight.mjs`), puis l'API Spring Boot (port 8081) et le front Angular (port 4201) en parallèle ;
4. ouvre le navigateur sur l'adresse du front dès qu'elle apparaît dans les journaux.

Prérequis sur le PC : Git, Node.js 22+, Docker Desktop et un JDK 21 (`winget install EclipseAdoptium.Temurin.21.JDK`). Maven n'a pas besoin d'être installé : s'il est absent, `scripts/mvn.mjs` le télécharge une fois dans `.tools/`. Si Java manque, le lancement s'arrête avec un message qui indique quoi installer.

Les mêmes commandes à la main : `npm ci` puis `npm start` à la racine.

Ports de VigieScripts : base 5433, API 8081, interface 4201 (décalés pour pouvoir tourner en même temps que FeuVert, base 5434, API 8080, interface 4200).
