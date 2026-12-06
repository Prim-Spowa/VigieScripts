package fr.primspowa.vigiescripts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scan")
public class Scan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "site_id", nullable = false)
    private Long siteId;
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;
    @Column(name = "page_count", nullable = false)
    private int pageCount;
    @Column(name = "script_count", nullable = false)
    private int scriptCount;
    @Column(name = "error_count", nullable = false)
    private int errorCount;

    protected Scan() {
    }

    public Scan(Long siteId, LocalDateTime startedAt, int pageCount, int scriptCount, int errorCount) {
        this.siteId = siteId;
        this.startedAt = startedAt;
        this.pageCount = pageCount;
        this.scriptCount = scriptCount;
        this.errorCount = errorCount;
    }

    public Long getId() { return id; }
    public Long getSiteId() { return siteId; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public int getPageCount() { return pageCount; }
    public int getScriptCount() { return scriptCount; }
    public int getErrorCount() { return errorCount; }
}
