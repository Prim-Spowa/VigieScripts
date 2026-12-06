# PROJET : VigieScripts

- **Étape** : Livré (MVP v0.1.0)
- **Origine** : top 3 du 03/12/2026, idée n°2, notée « J'aime »
- **Dépôt** : https://github.com/Prim-Spowa/VigieScripts
- **Groupe GitHub** : `group-products-and-sites`

## Décisions
- Stack : Spring Boot 3.5.6 / Java 21, Playwright, PostgreSQL 16, Angular 22 (imposée par le top 3).
- Logique de décision en Java pur (`domain/`), crawler derrière une interface.

## Hypothèses à confirmer
- Mono-utilisateur, sans authentification.
- Alertes consultées dans l'interface (pas d'e-mail).
- Rapport en texte (pas de PDF).
- Un scan par jour ; sites publics.

## Vérifications faites
- Frontend : `ng build` et `ng test` (5 tests) verts.
- Logique métier `domain/` : compilée avec `javac` et 24 cas rejoués hors Maven, tous OK.
- Backend Spring (JPA, Flyway, contrôleurs, Playwright) et tests JUnit : écrits mais **non exécutés** (Maven Central inaccessible depuis l'environnement de création). La CI GitHub Actions les exécutera au premier push.

## Prochaines actions
- Vérifier la CI, corriger si besoin.
- Notifications e-mail, export PDF, liste blanche de domaines.
