package fr.primspowa.vigiescripts.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class AlertDetectorTest {
    private static final String SITE = "monsite.fr";

    private static ScriptRef script(String url, String domain, String hash) {
        return new ScriptRef(url, domain, false, hash);
    }

    @Test
    void premierScanNeDeclencheAucuneAlerte() {
        var current = List.of(script("https://cdn.tiers.com/a.js", "cdn.tiers.com", "h1"));
        assertTrue(AlertDetector.detect(List.of(), current, SITE).isEmpty());
    }

    @Test
    void nouveauDomaineTiersDeclencheUneAlerte() {
        var known = List.of(new KnownScriptState("https://monsite.fr/app.js", "monsite.fr", "h0"));
        var current = List.of(
                script("https://monsite.fr/app.js", "monsite.fr", "h0"),
                script("https://evil.example/x.js", "evil.example", "h9"));
        var alerts = AlertDetector.detect(known, current, SITE);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.NEW_DOMAIN, alerts.get(0).type());
        assertTrue(alerts.get(0).message().contains("evil.example"));
    }

    @Test
    void plusieursScriptsDuMemeNouveauDomaineNeFontQuUneAlerte() {
        var known = List.of(new KnownScriptState("https://monsite.fr/app.js", "monsite.fr", "h0"));
        var current = List.of(
                script("https://nouveau.io/a.js", "nouveau.io", "1"),
                script("https://nouveau.io/b.js", "nouveau.io", "2"));
        assertEquals(1, AlertDetector.detect(known, current, SITE).size());
    }

    @Test
    void contenuModifieDeclencheUneAlerte() {
        var known = List.of(new KnownScriptState("https://cdn.tiers.com/a.js", "cdn.tiers.com", "avant"));
        var current = List.of(script("https://cdn.tiers.com/a.js", "cdn.tiers.com", "apres"));
        var alerts = AlertDetector.detect(known, current, SITE);
        assertEquals(1, alerts.size());
        assertEquals(AlertType.CONTENT_CHANGED, alerts.get(0).type());
    }

    @Test
    void sousDomaineDuSiteNEstPasUnTiers() {
        var known = List.of(new KnownScriptState("https://monsite.fr/app.js", "monsite.fr", "h0"));
        var current = List.of(script("https://static.monsite.fr/b.js", "static.monsite.fr", "h1"));
        assertTrue(AlertDetector.detect(known, current, SITE).isEmpty());
    }

    @Test
    void scriptIntegreNouveauNeDeclenchePasDAlerteDeDomaine() {
        var known = List.of(new KnownScriptState("https://monsite.fr/app.js", "monsite.fr", "h0"));
        var current = List.of(new ScriptRef("inline@https://monsite.fr/", "monsite.fr", true, "z"));
        assertTrue(AlertDetector.detect(known, current, SITE).isEmpty());
    }

    @Test
    void aucunChangementAucuneAlerte() {
        var known = List.of(new KnownScriptState("https://cdn.tiers.com/a.js", "cdn.tiers.com", "h"));
        var current = List.of(script("https://cdn.tiers.com/a.js", "cdn.tiers.com", "h"));
        assertTrue(AlertDetector.detect(known, current, SITE).isEmpty());
    }
}
