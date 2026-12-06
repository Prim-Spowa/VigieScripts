package fr.primspowa.vigiescripts.repo;

import fr.primspowa.vigiescripts.model.Scan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanRepository extends JpaRepository<Scan, Long> {
    List<Scan> findTop10BySiteIdOrderByStartedAtDesc(Long siteId);
}
