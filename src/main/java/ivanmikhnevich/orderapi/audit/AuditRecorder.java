package ivanmikhnevich.orderapi.audit;

import ivanmikhnevich.orderapi.dao.AuditEvent;
import ivanmikhnevich.orderapi.services.AuditEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditRecorder {

    private final AuditEventService auditEventService;
    private final ObjectMapper objectMapper; // Jackson, уже есть в Spring

    // Audit should never throw exceptions outside, as breaking business logic
    public void record(String objectType, UUID objectId, String action, String actorSubject, Object before, Object after) {
        try {
            AuditEvent event = new AuditEvent();
            event.setObjectType(objectType);
            event.setObjectId(objectId);
            event.setAction(action);
            event.setActorSubject(actorSubject != null ? actorSubject : "anonymous");
            event.setBeforeData(toMap(before));
            event.setAfterData(toMap(after));
            auditEventService.addEvent(event);
        } catch (Exception ex) {
            log.error("Failed to record audit event [{}:{}:{}]", objectType, objectId, action, ex);
        }
    }

    private Map<String, Object> toMap(Object source) {
        if (source == null) return null;
        return objectMapper.convertValue(source, new TypeReference<Map<String, Object>>() {});
    }
}