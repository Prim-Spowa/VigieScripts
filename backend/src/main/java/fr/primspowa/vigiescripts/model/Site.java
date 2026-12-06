package fr.primspowa.vigiescripts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "site")
public class Site {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(name = "base_url", nullable = false, unique = true, length = 500)
    private String baseUrl;
    /** URL des pages à visiter, une par ligne. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pages;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Site() {
    }

    public Site(String name, String baseUrl, List<String> pages) {
        this.name = name;
        this.baseUrl = baseUrl;
        this.pages = String.join("\n", pages);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getBaseUrl() { return baseUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<String> getPageList() {
        return Arrays.stream(pages.split("\n")).filter(s -> !s.isBlank()).toList();
    }
}
