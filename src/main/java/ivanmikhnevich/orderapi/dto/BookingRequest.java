package ivanmikhnevich.orderapi.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record BookingRequest(
        String ownerSubject,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        Integer attendees,
        String purpose,
        List<String> equipmentCodes
) {}