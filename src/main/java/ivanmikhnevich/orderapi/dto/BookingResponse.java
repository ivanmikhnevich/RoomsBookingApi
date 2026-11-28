package ivanmikhnevich.orderapi.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        String roomCode,
        String roomName,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        Integer attendees,
        String status
) {}