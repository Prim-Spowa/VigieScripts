package fr.primspowa.vigiescripts.domain;

/**
 * Un script observé sur une page. {@code key} identifie le script de façon stable
 * (URL sans paramètre de cache, ou "inline@page" pour les scripts intégrés).
 */
public record ScriptRef(String key, String domain, boolean inline, String contentHash) {
}
