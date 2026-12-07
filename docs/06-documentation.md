# 06 · Documentation : VigieScripts

## Guide utilisateur

### Ajouter un site
1. Ouvrir l'interface (`http://localhost:4201`).
2. Dans « Ajouter un site », saisir un nom, l'adresse (`https://monsite.fr`) et, si besoin, une page par ligne. Sans liste de pages, seule l'adresse du site est visitée.
3. Cliquer sur « Ajouter ». Une adresse locale ou privée est refusée avec un message.

### Premier scan
Cliquer sur « Scanner maintenant ». Le résultat sert de **référence** : il ne produit aucune alerte. La liste « Scripts connus » apparaît, groupée par domaine. Les domaines tiers sont dépliés et marqués « tiers ».

### Lire une alerte
- **Nouveau service externe** : un domaine inconnu charge un script. Vérifier avec le client s'il a ajouté un outil (statistiques, chat…). Sinon, c'est suspect.
- **Code modifié** : un script connu a changé. Souvent une mise à jour légitime du fournisseur ; à vérifier si l'alerte arrive sans raison.

Une fois traitée, cliquer sur « Marquer comme vu ».

### Politique CSP
« Politique CSP proposée » affiche une politique de départ. La déployer d'abord avec l'en-tête `Content-Security-Policy-Report-Only`, vérifier qu'elle ne casse rien, puis passer à `Content-Security-Policy`. Les scripts intégrés à la page ne sont pas autorisés : il faudra les déplacer dans des fichiers ou utiliser des nonces.

### Rapport
« Rapport du mois » affiche un texte à copier dans un e-mail au client.

## Documentation technique

### Flux d'un scan
`ScanService.scan(site)` : pour chaque page, `PageCrawler.crawl` renvoie les scripts ; les doublons de clé sont fusionnés ; `AlertDetector.detect` compare à la référence ; les alertes sont enregistrées ; la référence est mise à jour (nouveaux scripts ajoutés, empreintes rafraîchies) ; une ligne `scan` résume le passage.

Si **toutes** les pages échouent, la référence n'est pas touchée.

### Règles de détection (`AlertDetector`)
- Référence vide : aucune alerte.
- Script de clé connue et empreinte différente : `CONTENT_CHANGED`.
- Script de clé inconnue, non inline, tiers, domaine jamais vu : `NEW_DOMAIN` (une par domaine et par scan).
- Un domaine « tiers » ne se termine pas par le domaine du site (un `www.` initial est ignoré).

### Base de données
Migration Flyway `V1__init.sql` : `site`, `known_script` (unique par site et clé), `scan`, `alert`. Ajouter une migration `V2__...sql` pour toute évolution de schéma ; Hibernate est en mode `validate`.

### Ajouter un type d'alerte
1. Ajouter la valeur dans `AlertType`.
2. Produire le `AlertCandidate` dans `AlertDetector`, avec son test.
3. Ajouter le libellé dans `ReportBuilder` et dans `alertLabel` (frontend).

### Sécurité
- `UrlValidator` empêche d'enregistrer des adresses locales ou privées (protection SSRF). Il ne résout pas les noms DNS : un domaine public pointant vers une adresse privée passerait. À renforcer avant toute exposition publique.
- Aucune authentification : usage local uniquement.

### Dépannage
| Symptôme | Cause probable |
|----------|----------------|
| Scan avec `errorCount` > 0 | Page injoignable ou trop lente : augmenter `vigie.scan.page-timeout-ms` |
| `Executable doesn't exist` au scan | Chromium Playwright non installé (voir README, étape 2) |
| Beaucoup d'alertes « Code modifié » sur un script | Script qui embarque un jeton variable : ajouter une exclusion (évolution prévue) |
