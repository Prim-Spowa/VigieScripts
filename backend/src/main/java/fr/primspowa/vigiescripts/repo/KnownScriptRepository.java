package fr.primspowa.vigiescripts.repo;

import fr.primspowa.vigiescripts.model.KnownScript;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnownScriptRepository extends JpaRepository<KnownScript, Long> {
    List<KnownScript> findBySiteIdOrderByDomainAscScriptKeyAsc(Long siteId);
}
