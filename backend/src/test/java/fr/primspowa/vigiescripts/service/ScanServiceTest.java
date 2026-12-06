package fr.primspowa.vigiescripts.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import fr.primspowa.vigiescripts.crawler.PageCrawler;
import fr.primspowa.vigiescripts.domain.AlertType;
import fr.primspowa.vigiescripts.domain.ScriptRef;
import fr.primspowa.vigiescripts.model.Alert;
import fr.primspowa.vigiescripts.model.KnownScript;
import fr.primspowa.vigiescripts.model.Scan;
import fr.primspowa.vigiescripts.model.Site;
import fr.primspowa.vigiescripts.repo.AlertRepository;
import fr.primspowa.vigiescripts.repo.KnownScriptRepository;
import fr.primspowa.vigiescripts.repo.ScanRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ScanServiceTest {
    private PageCrawler crawler;
    private KnownScriptRepository known;
    private AlertRepository alerts;
    private ScanRepository scans;
    private ScanService service;
    private Site site;

    @BeforeEach
    void setUp() throws Exception {
        crawler = mock(PageCrawler.class);
        known = mock(KnownScriptRepository.class);
        alerts = mock(AlertRepository.class);
        scans = mock(ScanRepository.class);
        when(scans.save(any(Scan.class))).thenAnswer(i -> i.getArgument(0));
        Clock clock = Clock.fixed(Instant.parse("2026-12-06T03:00:00Z"), ZoneOffset.UTC);
        service = new ScanService(crawler, known, alerts, scans, clock);
        site = mock(Site.class);
        when(site.getId()).thenReturn(1L);
        when(site.getBaseUrl()).thenReturn("https://monsite.fr");
        when(site.getPageList()).thenReturn(List.of("https://monsite.fr/"));
    }

    @Test
    void premierScanEnregistreLaReferenceSansAlerte() throws Exception {
        when(known.findBySiteIdOrderByDomainAscScriptKeyAsc(1L)).thenReturn(List.of());
        when(crawler.crawl("https://monsite.fr/")).thenReturn(
                List.of(new ScriptRef("https://cdn.tiers.com/a.js", "cdn.tiers.com", false, "h1")));
        Scan scan = service.scan(site);
        verify(alerts, never()).save(any());
        verify(known, times(1)).save(any(KnownScript.class));
        assertEquals(1, scan.getScriptCount());
        assertEquals(0, scan.getErrorCount());
    }

    @Test
    void nouveauDomaineCreeUneAlerte() throws Exception {
        KnownScript existing = new KnownScript(1L, "https://monsite.fr/app.js", "monsite.fr", false, "h0",
                LocalDateTime.of(2026, 12, 1, 3, 0));
        when(known.findBySiteIdOrderByDomainAscScriptKeyAsc(1L)).thenReturn(List.of(existing));
        when(crawler.crawl("https://monsite.fr/")).thenReturn(List.of(
                new ScriptRef("https://monsite.fr/app.js", "monsite.fr", false, "h0"),
                new ScriptRef("https://evil.example/x.js", "evil.example", false, "h9")));
        service.scan(site);
        ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
        verify(alerts).save(captor.capture());
        assertEquals(AlertType.NEW_DOMAIN, captor.getValue().getType());
    }

    @Test
    void sToutesLesPagesEchouentLaReferenceResteIntacte() throws Exception {
        when(known.findBySiteIdOrderByDomainAscScriptKeyAsc(1L)).thenReturn(List.of());
        when(crawler.crawl(any())).thenThrow(new PageCrawler.CrawlException("boom", null));
        Scan scan = service.scan(site);
        assertEquals(1, scan.getErrorCount());
        verify(known, never()).save(any());
        verify(alerts, never()).save(any());
    }
}
