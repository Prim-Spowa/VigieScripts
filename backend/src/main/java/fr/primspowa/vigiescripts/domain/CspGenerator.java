package fr.primspowa.vigiescripts.domain;

import java.util.Collection;
import java.util.TreeSet;

/**
 * Propose une Content-Security-Policy de départ à partir des domaines de scripts observés.
 * La politique est volontairement stricte : les scripts intégrés (inline) ne sont pas
 * autorisés, il faudra les déplacer dans des fichiers ou utiliser des nonces.
 * À déployer d'abord en mode "Report-Only".
 */
public final class CspGenerator {
    private CspGenerator() {
    }

    public static String generate(Collection<String> thirdPartyDomains) {
        StringBuilder sb = new StringBuilder("default-src 'self'; script-src 'self'");
        for (String d : new TreeSet<>(thirdPartyDomains)) {
            sb.append(" https://").append(d);
        }
        sb.append("; object-src 'none'; base-uri 'self'; frame-ancestors 'self'");
        return sb.toString();
    }
}
