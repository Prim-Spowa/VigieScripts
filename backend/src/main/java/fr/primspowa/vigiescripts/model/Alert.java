package fr.primspowa.vigiescripts.model;

import fr.primspowa.vigiescripts.domain.AlertType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "site_id", nullable = false)
    private Long siteId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AlertType type;
    @Column(name = "script_key", nullable = false, length = 1000)
    private String scriptKey;
    @Column(nullable = false, length = 1000)
    private String message;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private boolean acknowledged;

    protected Alert() {
    }

    public Alert(Long siteId, AlertType type, String scriptKey, String message, LocalDateTime createdAt) {
        this.siteId = siteId;
        this.type = type;
        this.scriptKey = scriptKey;
        this.message = message.length() > 1000 ? message.substring(0, 1000) : message;
        this.createdAt = createdAt;
    }

    public void acknowledge() { this.acknowledged = true; }

    public Long getId() { return id; }
    public Long getSiteId() { return siteId; }
    public AlertType getType() { return type; }
    public String getScriptKey() { return scriptKey; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isAcknowledged() { return acknowledged; }
}
