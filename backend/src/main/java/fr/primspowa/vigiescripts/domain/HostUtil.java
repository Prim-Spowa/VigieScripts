package fr.primspowa.vigiescripts.domain;

import java.net.URI;
import java.util.Locale;

public final class HostUtil {
    private HostUtil() {
    }

    /** Hôte en minuscules d'une URL, ou chaîne vide si l'URL est invalide. */
    public static String hostOf(String url) {
        try {
            String host = URI.create(url.trim()).getHost();
            return host == null ? "" : host.toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    /** Vrai si {@code scriptHost} n'est ni le site lui-même ni un de ses sous-domaines. */
    public static boolean isThirdParty(String siteHost, String scriptHost) {
        if (scriptHost == null || scriptHost.isEmpty() || siteHost == null || siteHost.isEmpty()) {
            return false;
        }
        String s = stripWww(siteHost);
        String h = stripWww(scriptHost);
        return !(h.equals(s) || h.endsWith("." + s));
    }

    private static String stripWww(String host) {
        return host.startsWith("www.") ? host.substring(4) : host;
    }

    /**
     * Clé stable d'un script : schéma + hôte + chemin, sans paramètres de requête
     * (les paramètres de cache changent à chaque visite et fausseraient les alertes).
     */
    public static String stableKey(String url) {
        try {
            URI u = URI.create(url.trim());
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            String path = u.getPath() == null ? "" : u.getPath();
            return (u.getScheme() == null ? "https" : u.getScheme()) + "://" + host + path;
        } catch (IllegalArgumentException e) {
            return url;
        }
    }
}
