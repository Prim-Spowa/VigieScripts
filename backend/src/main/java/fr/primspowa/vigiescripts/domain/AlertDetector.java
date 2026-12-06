package fr.primspowa.vigiescripts.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compare les scripts observés aujourd'hui à ceux déjà connus.
 * <ul>
 *   <li>Premier scan d'un site (aucun script connu) : on construit la référence, aucune alerte.</li>
 *   <li>Script tiers dont le domaine n'a jamais été vu : alerte NEW_DOMAIN (une seule par domaine et par scan).</li>
 *   <li>Script connu dont le contenu change : alerte CONTENT_CHANGED.</li>
 * </ul>
 */
public final class AlertDetector {
    private AlertDetector() {
    }

    public static List<AlertCandidate> detect(List<KnownScriptState> known, List<ScriptRef> current, String siteHost) {
        List<AlertCandidate> out = new ArrayList<>();
        if (known.isEmpty()) {
            return out;
        }
        Map<String, KnownScriptState> byKey = new HashMap<>();
        Set<String> knownDomains = new HashSet<>();
        for (KnownScriptState k : known) {
            byKey.put(k.key(), k);
            knownDomains.add(k.domain());
        }
        Set<String> alertedDomains = new HashSet<>();
        for (ScriptRef s : current) {
            KnownScriptState before = byKey.get(s.key());
            if (before != null) {
                if (!before.contentHash().equals(s.contentHash())) {
                    out.add(new AlertCandidate(AlertType.CONTENT_CHANGED, s.key(),
                            "Le contenu du script a changé : " + s.key()));
                }
                continue;
            }
            boolean thirdParty = !s.inline() && HostUtil.isThirdParty(siteHost, s.domain());
            if (thirdParty && !knownDomains.contains(s.domain()) && alertedDomains.add(s.domain())) {
                out.add(new AlertCandidate(AlertType.NEW_DOMAIN, s.key(),
                        "Nouveau domaine tiers : " + s.domain() + " (script " + s.key() + ")"));
            }
        }
        return out;
    }
}
