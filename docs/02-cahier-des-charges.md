# 02 · Cahier des charges : VigieScripts

## 1. Contexte et objectifs
Voir `01-besoin.md`. Objectif : détecter à temps l'apparition ou la modification d'un script tiers sur un site en production.

## 2. Périmètre
**Inclus (MVP)**
- Déclarer un site et la liste de ses pages à visiter.
- Visiter les pages dans un vrai navigateur (Chromium via Playwright) et inventorier les scripts chargés, y compris ceux injectés dynamiquement.
- Mémoriser une référence (domaine, empreinte du contenu) et la comparer à chaque scan.
- Alerter : nouveau domaine tiers ; contenu d'un script déjà connu modifié.
- Proposer une Content-Security-Policy de départ.
- Générer un rapport mensuel lisible par un non-développeur.
- Scan quotidien automatique et scan manuel.
- Interface web (Angular) : sites, scripts par domaine, alertes, CSP, rapport.

**Exclu du MVP**
- Notifications par e-mail ou messagerie.
- Rapport PDF.
- Comptes utilisateurs, multi-clients, facturation.
- Pages derrière authentification.
- Analyse de réputation des domaines (listes de menaces externes).

## 3. Fonctionnalités
| Id | Fonctionnalité | Règle principale |
|----|----------------|------------------|
| F1 | Gérer les sites | URL http(s) publiques uniquement ; les adresses locales ou privées sont refusées (protection contre l'usage du serveur pour sonder un réseau interne) |
| F2 | Scanner | Visite chaque page ; un script est identifié par son URL sans paramètres ; empreinte SHA-256 du contenu |
| F3 | Détecter | Premier scan = référence, aucune alerte. Ensuite : nouveau domaine tiers (une alerte par domaine et par scan), contenu modifié |
| F4 | Alerter | Alerte conservée avec date ; « marquer comme vu » |
| F5 | CSP | `script-src 'self'` + domaines tiers observés, `object-src 'none'`, pas de `unsafe-inline` |
| F6 | Rapport | Résumé en français : nombre de scripts, services externes, changements du mois |
| F7 | Planification | Cron configurable (défaut : tous les jours à 03:00) |

## 4. Contraintes
- Java 21, Spring Boot 3.5, PostgreSQL 16, Angular 22, Playwright pour Java.
- Une page qui échoue ne doit pas fausser la référence : si toutes les pages d'un scan échouent, la référence n'est pas modifiée.
- Un script « tiers » est un script dont l'hôte n'est ni le site ni un de ses sous-domaines.

## 5. Critères d'acceptation globaux
Voir les scénarios Gherkin de `03-user-stories.md`.
