# 01 · Besoin : VigieScripts

## Origine
Idée n°2 du top 3 du 03/12/2026 (onglet « Top 3 projets » du Dojo quotidien), notée « J'aime ».
Point de départ : la veille du 01/12 rapporte qu'un script d'Optimizely compromis a été servi aux visiteurs de 178 organisations.

## Problème
Un site web charge presque toujours des scripts qui ne lui appartiennent pas (statistiques, chat, publicité, widgets).
Si l'un de ces scripts est piraté, le code malveillant s'exécute chez tous les visiteurs du site, avec les mêmes droits que le site lui-même.
Les PME ne savent ni quels scripts tiers leur site charge, ni quand cette liste change.

## Utilisateurs
- **Ali (freelance)** : configure la surveillance, reçoit les alertes, envoie le rapport.
- **Client PME (non technique)** : lit le rapport mensuel.

## Objectif métier
Base d'une offre freelance de maintenance par abonnement : surveiller les scripts tiers des sites clients et prévenir en cas de changement.

## Décisions prises (issues du top 3 et de la conversation)
- Stack imposée : Spring Boot, Playwright, Angular, PostgreSQL, JUnit 5.
- Premier pas imposé : script Playwright qui liste les domaines des scripts chargés.
- Effort annoncé : 3 week-ends. Groupe GitHub : `group-products-and-sites`.
- Dépôt existant : `Prim-Spowa/VigieScripts`.

## Hypothèses (non validées, à confirmer)
- [Hypothèse] Usage mono-utilisateur pour l'instant : pas de comptes ni de connexion. L'API ne doit pas être exposée sur Internet sans protection.
- [Hypothèse] Les alertes sont consultées dans l'interface ; l'envoi par e-mail est repoussé après le MVP.
- [Hypothèse] Le rapport mensuel est du texte (copiable), pas encore un PDF.
- [Hypothèse] Un scan par jour suffit (03:00 par défaut).
- [Hypothèse] Les sites surveillés sont publics (pas de page derrière une connexion).

## Critères de succès
- Après un premier scan, la liste des scripts tiers d'un site est visible, regroupée par domaine.
- Un nouveau domaine tiers ou un script dont le contenu change produit une alerte au scan suivant.
- Une Content-Security-Policy de départ est proposée.
- Un rapport mensuel compréhensible par un non-développeur est généré.
