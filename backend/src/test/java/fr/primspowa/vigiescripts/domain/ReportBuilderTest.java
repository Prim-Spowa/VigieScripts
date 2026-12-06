package fr.primspowa.vigiescripts.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReportBuilderTest {
    @Test
    void rapportSansAlerte() {
        String r = ReportBuilder.build("Mon site", YearMonth.of(2026, 12), 2, 5, List.of(), Map.of("cdn.a.com", 2));
        assertTrue(r.contains("Aucun changement suspect"));
        assertTrue(r.contains("cdn.a.com (2 script(s))"));
    }

    @Test
    void rapportAvecAlertes() {
        var alerts = List.of(new ReportBuilder.AlertLine(AlertType.NEW_DOMAIN, "Nouveau domaine tiers : x.io"));
        String r = ReportBuilder.build("Mon site", YearMonth.of(2026, 12), 1, 3, alerts, Map.of("x.io", 1));
        assertTrue(r.contains("1 changement(s) à vérifier"));
        assertTrue(r.contains("Nouveau service externe"));
    }
}
