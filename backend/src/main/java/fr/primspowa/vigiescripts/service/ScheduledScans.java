package fr.primspowa.vigiescripts.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Lance un scan de chaque site surveillé chaque jour (cron configurable : vigie.scan.cron). */
@Component
public class ScheduledScans {
    private static final Logger log = LoggerFactory.getLogger(ScheduledScans.class);
    private final SiteService sites;
    private final ScanService scanService;

    public ScheduledScans(SiteService sites, ScanService scanService) {
        this.sites = sites;
        this.scanService = scanService;
    }

    @Scheduled(cron = "${vigie.scan.cron:0 0 3 * * *}")
    public void scanAll() {
        sites.list().forEach(site -> {
            try {
                scanService.scan(site);
            } catch (RuntimeException e) {
                log.error("Scan du site {} impossible : {}", site.getName(), e.getMessage());
            }
        });
    }
}
