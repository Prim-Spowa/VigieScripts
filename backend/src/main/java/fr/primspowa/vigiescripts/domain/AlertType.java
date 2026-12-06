package fr.primspowa.vigiescripts.domain;

public enum AlertType {
    /** Un domaine tiers jamais vu auparavant charge un script. */
    NEW_DOMAIN,
    /** Un script déjà connu a changé de contenu. */
    CONTENT_CHANGED
}
