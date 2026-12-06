package fr.primspowa.vigiescripts.repo;

import fr.primspowa.vigiescripts.model.Site;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteRepository extends JpaRepository<Site, Long> {
    boolean existsByBaseUrl(String baseUrl);
}
