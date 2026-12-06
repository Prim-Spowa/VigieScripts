package fr.primspowa.vigiescripts.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class CspGeneratorTest {
    @Test
    void listeLesDomainesTriesEtSansDoublon() {
        String csp = CspGenerator.generate(List.of("b.com", "a.com", "b.com"));
        assertTrue(csp.contains("script-src 'self' https://a.com https://b.com;"), csp);
    }

    @Test
    void bloqueLesObjetsEtInterditLesScriptsIntegres() {
        String csp = CspGenerator.generate(List.of());
        assertTrue(csp.contains("object-src 'none'"));
        assertFalse(csp.contains("unsafe-inline"));
    }
}
