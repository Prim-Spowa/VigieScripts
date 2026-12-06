package fr.primspowa.vigiescripts.domain;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Valide les URL à surveiller. Le crawler visite ces URL depuis le serveur :
 * on refuse tout ce qui n'est pas http(s) public pour éviter qu'il serve à sonder
 * le réseau interne (SSRF).
 */
public final class UrlValidator {
    private static final Pattern PRIVATE_IPV4 = Pattern.compile(
            "^(10\\..*|127\\..*|0\\..*|169\\.254\\..*|192\\.168\\..*|172\\.(1[6-9]|2\\d|3[01])\\..*)$");

    private UrlValidator() {
    }

    /** @return un message d'erreur, ou {@code null} si l'URL est acceptable. */
    public static String validate(String url) {
        if (url == null || url.isBlank()) {
            return "URL vide";
        }
        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException e) {
            return "URL invalide";
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            return "Seules les URL http et https sont acceptées";
        }
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (host.isEmpty()) {
            return "Hôte manquant";
        }
        if (host.equals("localhost") || host.endsWith(".local") || host.endsWith(".internal")
                || host.equals("[::1]") || host.equals("::1") || PRIVATE_IPV4.matcher(host).matches()) {
            return "Les adresses locales ou privées sont refusées";
        }
        return null;
    }
}
