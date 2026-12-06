package fr.primspowa.vigiescripts.repo;

import fr.primspowa.vigiescripts.model.Alert;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findAllByOrderByCreatedAtDesc();
    List<Alert> findBySiteIdAndCreatedAtBetweenOrderByCreatedAtAsc(Long siteId, LocalDateTime from, LocalDateTime to);
}
