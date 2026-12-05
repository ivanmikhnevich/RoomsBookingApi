package ivanmikhnevich.orderapi.services;

import ivanmikhnevich.orderapi.dao.AuditEvent;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.NotFoundException;
import ivanmikhnevich.orderapi.repository.AuditEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditEventService {
    private final AuditEventRepository auditEventRepository;

    public AuditEventService(AuditEventRepository auditEventRepository){
        this.auditEventRepository = auditEventRepository;
    }

    public AuditEvent addEvent(AuditEvent auditEvent){
        if(auditEvent == null) throw new RuntimeException("AuditEvent should not be null");
        return auditEventRepository.save(auditEvent);
    }

    public List<AuditEvent> getAllEventsByOccurredAtDesc(){
        List<AuditEvent> events = auditEventRepository.findAllByOrderByOccurredAtDesc();
        if(events.isEmpty()) throw new NotFoundException("EVENTS_NOT_FOUND", "No events found.");
        return events;
    }
}
