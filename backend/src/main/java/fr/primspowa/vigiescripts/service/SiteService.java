package fr.primspowa.vigiescripts.service;

import fr.primspowa.vigiescripts.domain.AlertType;
import fr.primspowa.vigiescripts.domain.CspGenerator;
import fr.primspowa.vigiescripts.domain.ReportBuilder;
import fr.primspowa.vigiescripts.domain.UrlValidator;
import fr.primspowa.vigiescripts.model.Alert;
import fr.primspowa.vigiescripts.model.KnownScript;
import fr.primspowa.vigiescripts.model.Site;
import fr.primspowa.vigiescripts.repo.AlertRepository;
import fr.primspowa.vigiescripts.repo.KnownScriptRepository;
import fr.primspowa.vigiescripts.repo.SiteRepository;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SiteService {
    private final SiteRepository sites;
    private final KnownScriptRepository known;
    private final AlertRepository alerts;

    public SiteService(SiteRepository sites, KnownScriptRepository known, AlertRepository alerts) {
        this.sites = sites;
        this.known = known;
        this.alerts = alerts;
    }

    public Site create(String name, String baseUrl, List<String> pages) {
        String error = UrlValidator.validate(baseUrl);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        List<String> all = (pages == null || pages.isEmpty()) ? List.of(baseUrl) : pages;
        for (String p : all) {
            String e = UrlValidator.validate(p);
            if (e != null) {
                throw new IllegalArgumentException("Page « " + p + " » : " + e);
            }
        }
        if (sites.existsByBaseUrl(baseUrl)) {
            throw new IllegalStateException("Ce site est déjà surveillé");
        }
        return sites.save(new Site(name, baseUrl, all));
    }

    public Site get(Long id) {
        return sites.findById(id).orElseThrow(() -> new NoSuchElementException("Site introuvable : " + id));
    }

    public List<Site> list() {
        return sites.findAll();
    }

    public String csp(Long siteId) {
        get(siteId);
        List<String> domains = known.findBySiteIdOrderByDomainAscScriptKeyAsc(siteId).stream()
                .filter(KnownScript::isThirdParty).map(KnownScript::getDomain).distinct().toList();
        return CspGenerator.generate(domains);
    }

    public String monthlyReport(Long siteId, YearMonth month) {
        Site site = get(siteId);
        List<KnownScript> scripts = known.findBySiteIdOrderByDomainAscScriptKeyAsc(siteId);
        Map<String, Integer> perDomain = new HashMap<>();
        scripts.stream().filter(KnownScript::isThirdParty).forEach(k -> perDomain.merge(k.getDomain(), 1, Integer::sum));
        List<Alert> monthAlerts = alerts.findBySiteIdAndCreatedAtBetweenOrderByCreatedAtAsc(
                siteId, month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay());
        List<ReportBuilder.AlertLine> lines = monthAlerts.stream()
                .map(a -> new ReportBuilder.AlertLine(a.getType() == null ? AlertType.NEW_DOMAIN : a.getType(), a.getMessage()))
                .collect(Collectors.toList());
        return ReportBuilder.build(site.getName(), month, perDomain.size(), scripts.size(), lines, perDomain);
    }
}
