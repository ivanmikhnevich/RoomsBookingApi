package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.AuditEvent;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

public class AuditEventsController {
    @GetMapping("/admin/audit-events")
    public List<AuditEvent> getEvents(){
        return List.of();
    }
}
