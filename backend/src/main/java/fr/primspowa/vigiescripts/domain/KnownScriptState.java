package fr.primspowa.vigiescripts.domain;

/** État mémorisé d'un script lors d'un scan précédent. */
public record KnownScriptState(String key, String domain, String contentHash) {
}
