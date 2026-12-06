package fr.primspowa.vigiescripts.domain;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Rapport mensuel en français courant, lisible par un non-développeur. */
public final class ReportBuilder {
    private ReportBuilder() {
    }

    public record AlertLine(AlertType type, String message) {
    }

    public static String build(String siteName, YearMonth month, int thirdPartyDomainCount,
                               int scriptCount, List<AlertLine> alerts, Map<String, Integer> scriptsPerDomain) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rapport de surveillance des scripts tiers\n");
        sb.append("Site : ").append(siteName).append("\n");
        sb.append("Mois : ").append(month).append("\n\n");
        sb.append("Résumé\n");
        sb.append("- ").append(scriptCount).append(" script(s) chargé(s) par le site.\n");
        sb.append("- ").append(thirdPartyDomainCount).append(" service(s) externe(s) fournissent du code à vos visiteurs.\n");
        if (alerts.isEmpty()) {
            sb.append("- Aucun changement suspect ce mois-ci.\n");
        } else {
            sb.append("- ").append(alerts.size()).append(" changement(s) à vérifier :\n");
            for (AlertLine a : alerts) {
                String label = a.type() == AlertType.NEW_DOMAIN ? "Nouveau service externe" : "Code modifié";
                sb.append("    * ").append(label).append(" : ").append(a.message()).append("\n");
            }
        }
        sb.append("\nServices externes présents\n");
        if (scriptsPerDomain.isEmpty()) {
            sb.append("- Aucun.\n");
        } else {
            for (Map.Entry<String, Integer> e : new TreeMap<>(scriptsPerDomain).entrySet()) {
                sb.append("- ").append(e.getKey()).append(" (").append(e.getValue()).append(" script(s))\n");
            }
        }
        sb.append("\nPourquoi c'est important : un script externe piégé s'exécute chez vos visiteurs avec les mêmes droits que votre site. ")
          .append("Surveiller leur liste et leur contenu permet de réagir vite.\n");
        return sb.toString();
    }
}
