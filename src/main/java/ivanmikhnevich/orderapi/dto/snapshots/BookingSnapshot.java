package ivanmikhnevich.orderapi.dto.snapshots;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.utils.DateTimeConverter;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record BookingSnapshot(
        UUID id, UUID roomId, String status, Integer version,
        OffsetDateTime startAt, OffsetDateTime endAt,
        Integer attendees, String purpose, String ownerSubject
) {
    public static BookingSnapshot of(Booking b, ZoneId zone) {
        if (b == null) return null;
        return new BookingSnapshot(
                b.getId(),
                b.getRoom() != null ? b.getRoom().getId() : null,
                b.getStatus() != null ? b.getStatus().name() : null,
                b.getVersion(),
                DateTimeConverter.toOffsetDateTime(b.getStartAt(), zone),
                DateTimeConverter.toOffsetDateTime(b.getEndAt(), zone),
                b.getAttendees(),
                b.getPurpose(),
                b.getOwnerSubject()
        );
    }
}