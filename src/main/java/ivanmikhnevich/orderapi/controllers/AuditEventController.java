package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.AuditEvent;
import ivanmikhnevich.orderapi.services.AuditEventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class AuditEventController {

    private final AuditEventService auditEventService;

    public AuditEventController(AuditEventService auditEventService){
        this.auditEventService = auditEventService;
    }


    @GetMapping("/admin/audit-events")
    public List<AuditEvent> getEvents(){
        return auditEventService.getAllEventsByOccurredAtDesc();
    }
}
