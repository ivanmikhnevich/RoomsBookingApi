package ivanmikhnevich.orderapi.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class BookingRequest {

    private UUID roomId;
    private OffsetDateTime startAt;
    private OffsetDateTime endAt;
    private Integer attendees;
    private String purpose;
}