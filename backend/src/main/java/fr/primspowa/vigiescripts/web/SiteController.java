package fr.primspowa.vigiescripts.web;

import fr.primspowa.vigiescripts.model.KnownScript;
import fr.primspowa.vigiescripts.model.Scan;
import fr.primspowa.vigiescripts.model.Site;
import fr.primspowa.vigiescripts.repo.KnownScriptRepository;
import fr.primspowa.vigiescripts.repo.ScanRepository;
import fr.primspowa.vigiescripts.service.ScanService;
import fr.primspowa.vigiescripts.service.SiteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sites")
public class SiteController {
    public record CreateSiteRequest(@NotBlank String name, @NotBlank String baseUrl, List<String> pages) {
    }

    public record SiteView(Long id, String name, String baseUrl, List<String> pages) {
        static SiteView of(Site s) {
            return new SiteView(s.getId(), s.getName(), s.getBaseUrl(), s.getPageList());
        }
    }

    public record ScriptView(String key, String domain, boolean thirdParty, String contentHash,
                             LocalDateTime firstSeen, LocalDateTime lastSeen) {
        static ScriptView of(KnownScript k) {
            return new ScriptView(k.getScriptKey(), k.getDomain(), k.isThirdParty(), k.getContentHash(),
                    k.getFirstSeen(), k.getLastSeen());
        }
    }

    public record ScanView(Long id, LocalDateTime startedAt, int pageCount, int scriptCount, int errorCount) {
        static ScanView of(Scan s) {
            return new ScanView(s.getId(), s.getStartedAt(), s.getPageCount(), s.getScriptCount(), s.getErrorCount());
        }
    }

    private final SiteService sites;
    private final ScanService scanService;
    private final KnownScriptRepository known;
    private final ScanRepository scans;

    public SiteController(SiteService sites, ScanService scanService, KnownScriptRepository known, ScanRepository scans) {
        this.sites = sites;
        this.scanService = scanService;
        this.known = known;
        this.scans = scans;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiteView create(@Valid @RequestBody CreateSiteRequest r) {
        return SiteView.of(sites.create(r.name(), r.baseUrl(), r.pages()));
    }

    @GetMapping
    public List<SiteView> list() {
        return sites.list().stream().map(SiteView::of).toList();
    }

    @PostMapping("/{id}/scan")
    public ScanView scan(@PathVariable Long id) {
        return ScanView.of(scanService.scan(sites.get(id)));
    }

    @GetMapping("/{id}/scans")
    public List<ScanView> scans(@PathVariable Long id) {
        sites.get(id);
        return scans.findTop10BySiteIdOrderByStartedAtDesc(id).stream().map(ScanView::of).toList();
    }

    @GetMapping("/{id}/scripts")
    public List<ScriptView> scripts(@PathVariable Long id) {
        sites.get(id);
        return known.findBySiteIdOrderByDomainAscScriptKeyAsc(id).stream().map(ScriptView::of).toList();
    }

    @GetMapping(value = "/{id}/csp", produces = MediaType.TEXT_PLAIN_VALUE)
    public String csp(@PathVariable Long id) {
        return sites.csp(id);
    }

    @GetMapping(value = "/{id}/report", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public String report(@PathVariable Long id, @RequestParam(required = false) String month) {
        YearMonth m = month == null ? YearMonth.now() : YearMonth.parse(month);
        return sites.monthlyReport(id, m);
    }
}
