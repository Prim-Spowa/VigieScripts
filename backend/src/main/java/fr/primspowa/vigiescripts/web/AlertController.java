package fr.primspowa.vigiescripts.web;

import fr.primspowa.vigiescripts.domain.AlertType;
import fr.primspowa.vigiescripts.model.Alert;
import fr.primspowa.vigiescripts.repo.AlertRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    public record AlertView(Long id, Long siteId, AlertType type, String scriptKey, String message,
                            LocalDateTime createdAt, boolean acknowledged) {
        static AlertView of(Alert a) {
            return new AlertView(a.getId(), a.getSiteId(), a.getType(), a.getScriptKey(), a.getMessage(),
                    a.getCreatedAt(), a.isAcknowledged());
        }
    }

    private final AlertRepository alerts;

    public AlertController(AlertRepository alerts) {
        this.alerts = alerts;
    }

    @GetMapping
    public List<AlertView> list() {
        return alerts.findAllByOrderByCreatedAtDesc().stream().map(AlertView::of).toList();
    }

    @PostMapping("/{id}/ack")
    public AlertView ack(@PathVariable Long id) {
        Alert a = alerts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        a.acknowledge();
        return AlertView.of(alerts.save(a));
    }
}
