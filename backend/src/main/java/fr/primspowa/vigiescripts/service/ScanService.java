package fr.primspowa.vigiescripts.service;

import fr.primspowa.vigiescripts.crawler.PageCrawler;
import fr.primspowa.vigiescripts.domain.AlertCandidate;
import fr.primspowa.vigiescripts.domain.AlertDetector;
import fr.primspowa.vigiescripts.domain.HostUtil;
import fr.primspowa.vigiescripts.domain.KnownScriptState;
import fr.primspowa.vigiescripts.domain.ScriptRef;
import fr.primspowa.vigiescripts.model.Alert;
import fr.primspowa.vigiescripts.model.KnownScript;
import fr.primspowa.vigiescripts.model.Scan;
import fr.primspowa.vigiescripts.model.Site;
import fr.primspowa.vigiescripts.repo.AlertRepository;
import fr.primspowa.vigiescripts.repo.KnownScriptRepository;
import fr.primspowa.vigiescripts.repo.ScanRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScanService {
    private static final Logger log = LoggerFactory.getLogger(ScanService.class);

    private final PageCrawler crawler;
    private final KnownScriptRepository known;
    private final AlertRepository alerts;
    private final ScanRepository scans;
    private final Clock clock;

    public ScanService(PageCrawler crawler, KnownScriptRepository known, AlertRepository alerts,
                       ScanRepository scans, Clock clock) {
        this.crawler = crawler;
        this.known = known;
        this.alerts = alerts;
        this.scans = scans;
        this.clock = clock;
    }

    /** Visite toutes les pages du site, détecte les changements et met à jour la référence. */
    @Transactional
    public Scan scan(Site site) {
        LocalDateTime now = LocalDateTime.now(clock);
        String siteHost = HostUtil.hostOf(site.getBaseUrl());

        Map<String, ScriptRef> observed = new LinkedHashMap<>();
        int errors = 0;
        for (String page : site.getPageList()) {
            try {
                for (ScriptRef s : crawler.crawl(page)) {
                    observed.putIfAbsent(s.key(), s);
                }
            } catch (PageCrawler.CrawlException e) {
                errors++;
                log.warn("{}", e.getMessage());
            }
        }

        List<KnownScript> stored = known.findBySiteIdOrderByDomainAscScriptKeyAsc(site.getId());
        List<KnownScriptState> states = stored.stream()
                .map(k -> new KnownScriptState(k.getScriptKey(), k.getDomain(), k.getContentHash())).toList();

        // Si toutes les pages ont échoué, on ne touche pas à la référence (évite de fausses alertes au scan suivant).
        if (errors < site.getPageList().size()) {
            List<AlertCandidate> found = AlertDetector.detect(states, new ArrayList<>(observed.values()), siteHost);
            for (AlertCandidate c : found) {
                alerts.save(new Alert(site.getId(), c.type(), c.scriptKey(), c.message(), now));
            }
            Map<String, KnownScript> byKey = new LinkedHashMap<>();
            stored.forEach(k -> byKey.put(k.getScriptKey(), k));
            for (ScriptRef s : observed.values()) {
                KnownScript k = byKey.get(s.key());
                if (k == null) {
                    boolean third = !s.inline() && HostUtil.isThirdParty(siteHost, s.domain());
                    known.save(new KnownScript(site.getId(), s.key(), s.domain(), third, s.contentHash(), now));
                } else {
                    k.seenAgain(s.contentHash(), now);
                    known.save(k);
                }
            }
        }
        return scans.save(new Scan(site.getId(), now, site.getPageList().size(), observed.size(), errors));
    }
}
