package fr.primspowa.vigiescripts.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HostUtilTest {
    @Test
    void hoteEnMinuscules() {
        assertEquals("cdn.example.com", HostUtil.hostOf("https://CDN.Example.com/a.js?v=1"));
    }

    @Test
    void urlInvalideDonneUnHoteVide() {
        assertEquals("", HostUtil.hostOf("pas une url"));
    }

    @Test
    void tiersEtSousDomaines() {
        assertFalse(HostUtil.isThirdParty("monsite.fr", "monsite.fr"));
        assertFalse(HostUtil.isThirdParty("monsite.fr", "www.monsite.fr"));
        assertFalse(HostUtil.isThirdParty("www.monsite.fr", "cdn.monsite.fr"));
        assertTrue(HostUtil.isThirdParty("monsite.fr", "cdn.autre.com"));
        assertTrue(HostUtil.isThirdParty("monsite.fr", "evilmonsite.fr"));
    }

    @Test
    void cleStableIgnoreLesParametres() {
        assertEquals(HostUtil.stableKey("https://a.com/x.js?v=1"), HostUtil.stableKey("https://a.com/x.js?v=2"));
    }
}
