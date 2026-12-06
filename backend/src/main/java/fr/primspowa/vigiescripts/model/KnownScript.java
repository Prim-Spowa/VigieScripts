package fr.primspowa.vigiescripts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "known_script")
public class KnownScript {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "site_id", nullable = false)
    private Long siteId;
    @Column(name = "script_key", nullable = false, length = 1000)
    private String scriptKey;
    @Column(nullable = false)
    private String domain;
    @Column(name = "third_party", nullable = false)
    private boolean thirdParty;
    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;
    @Column(name = "first_seen", nullable = false)
    private LocalDateTime firstSeen;
    @Column(name = "last_seen", nullable = false)
    private LocalDateTime lastSeen;

    protected KnownScript() {
    }

    public KnownScript(Long siteId, String scriptKey, String domain, boolean thirdParty, String contentHash, LocalDateTime now) {
        this.siteId = siteId;
        this.scriptKey = scriptKey;
        this.domain = domain;
        this.thirdParty = thirdParty;
        this.contentHash = contentHash;
        this.firstSeen = now;
        this.lastSeen = now;
    }

    public void seenAgain(String newHash, LocalDateTime now) {
        this.contentHash = newHash;
        this.lastSeen = now;
    }

    public Long getId() { return id; }
    public Long getSiteId() { return siteId; }
    public String getScriptKey() { return scriptKey; }
    public String getDomain() { return domain; }
    public boolean isThirdParty() { return thirdParty; }
    public String getContentHash() { return contentHash; }
    public LocalDateTime getFirstSeen() { return firstSeen; }
    public LocalDateTime getLastSeen() { return lastSeen; }
}
