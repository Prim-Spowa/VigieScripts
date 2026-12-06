# 04 · Stories techniques : VigieScripts

## Stack retenue
Imposée par le top 3 : Spring Boot (Java 21), Playwright pour Java, PostgreSQL, Angular, JUnit 5.
Version stable Spring Boot 3.5.6 plutôt que la 4.2 en préversion. Alternative : un crawler Node.js (Playwright natif), écartée pour garder un seul langage côté serveur.

## Architecture
```
Angular (frontend/) ──HTTP /api──> Spring Boot (backend/)
                                     ├─ web        : contrôleurs REST
                                     ├─ service    : ScanService, SiteService, ScheduledScans
                                     ├─ crawler    : PageCrawler (interface) + PlaywrightPageCrawler
                                     ├─ domain     : logique pure sans Spring (AlertDetector, CspGenerator, ReportBuilder, HostUtil, UrlValidator)
                                     ├─ model/repo : JPA + Flyway (PostgreSQL)
```
Choix clé : la logique de décision est en Java pur dans `domain/`, testable sans base ni navigateur. Le crawler est derrière une interface pour être remplacé par un faux dans les tests.

## Stories techniques
| Id | Story | Tâches | DoD | Estimation |
|----|-------|--------|-----|------------|
| T1 | Socle (US1) | pom, Flyway V1, entités, dépôts, `UrlValidator`, `SiteService`, `SiteController` | Création refusée pour URL locale ; tests `UrlValidatorTest`, `SiteControllerTest` | 0,5 j |
| T2 | Crawler (US2) | `PageCrawler`, `PlaywrightPageCrawler` (réseau + scripts inline + SHA-256) | Visite une page réelle, liste les scripts | 1 j |
| T3 | Détection (US3, US4) | `AlertDetector`, `ScanService` | Tests `AlertDetectorTest`, `ScanServiceTest` ; référence intacte si toutes les pages échouent | 1 j |
| T4 | CSP et rapport (US5, US6) | `CspGenerator`, `ReportBuilder`, endpoints | Tests `CspGeneratorTest`, `ReportBuilderTest` | 0,5 j |
| T5 | Planification (US7) | `ScheduledScans` (cron) | Cron configurable | 0,25 j |
| T6 | Interface (US1 à US8) | Angular : sites, scripts par domaine, alertes, CSP, rapport | `ng build` et `ng test` verts | 1,5 j |
| T7 | Livraison | README, CI GitHub Actions, docker-compose | CI verte | 0,5 j |

## Risques
- Les sites très dynamiques peuvent charger des scripts après le délai d'attente : le délai est configurable (`vigie.scan.page-timeout-ms`).
- L'empreinte d'un script qui contient un jeton changeant à chaque requête provoquera de fausses alertes « Code modifié » : prévoir une liste d'exclusion (US11).
