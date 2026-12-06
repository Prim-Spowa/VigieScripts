# 03 · User stories : VigieScripts

Priorisation MoSCoW. **Périmètre MVP = Must + Should.**

## Must

### US1 · Déclarer un site
En tant que freelance, je veux déclarer un site et ses pages, afin de lancer sa surveillance.
```gherkin
Scénario : site valide
  Étant donné l'adresse https://monsite.fr
  Quand je crée le site
  Alors il apparaît dans la liste des sites surveillés
Scénario : adresse locale refusée
  Quand je crée un site avec http://localhost:8080
  Alors la création est refusée avec un message d'erreur
```

### US2 · Inventorier les scripts
En tant que freelance, je veux scanner un site, afin de voir tous les scripts qu'il charge.
```gherkin
Scénario : premier scan
  Étant donné un site sans historique
  Quand je lance un scan
  Alors les scripts trouvés sont enregistrés comme référence
  Et aucune alerte n'est créée
```

### US3 · Alerter sur un nouveau domaine
En tant que freelance, je veux être alerté quand un domaine tiers inconnu charge un script, afin de vérifier s'il est légitime.
```gherkin
Scénario : nouveau domaine
  Étant donné une référence sans le domaine evil.example
  Quand un scan trouve un script chargé depuis evil.example
  Alors une alerte « Nouveau service externe » est créée
```

### US4 · Alerter sur un contenu modifié
En tant que freelance, je veux être alerté quand le contenu d'un script connu change, afin de détecter une compromission.
```gherkin
Scénario : contenu modifié
  Étant donné un script connu avec l'empreinte A
  Quand un scan le trouve avec l'empreinte B
  Alors une alerte « Code modifié » est créée
```

## Should

### US5 · Politique CSP de départ
En tant que freelance, je veux une Content-Security-Policy générée, afin de limiter les scripts autorisés.
```gherkin
Scénario : génération
  Étant donné les domaines tiers a.com et b.com observés
  Quand je demande la politique
  Alors elle contient « script-src 'self' https://a.com https://b.com »
  Et elle ne contient pas « unsafe-inline »
```

### US6 · Rapport mensuel
En tant que client non technique, je veux un rapport clair, afin de comprendre l'état de mon site.
```gherkin
Scénario : mois sans changement
  Quand je demande le rapport du mois
  Alors il indique « Aucun changement suspect ce mois-ci »
```

### US7 · Scan quotidien
En tant que freelance, je veux que les sites soient scannés chaque jour, afin de ne rien oublier.

### US8 · Marquer une alerte comme vue
En tant que freelance, je veux marquer une alerte comme traitée, afin de ne voir que ce qui reste à faire.

## Could (hors MVP)
- US9 · Notification par e-mail.
- US10 · Export du rapport en PDF.
- US11 · Liste blanche de domaines approuvés (pas d'alerte pour eux).

## Won't (pour l'instant)
- Comptes multi-clients, facturation, pages derrière authentification.
