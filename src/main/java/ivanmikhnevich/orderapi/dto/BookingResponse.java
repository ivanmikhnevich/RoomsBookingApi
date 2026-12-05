package ivanmikhnevich.orderapi.dto;

import ivanmikhnevich.orderapi.dao.Booking;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class BookingResponse {

    private UUID id;
    private UUID roomId;
    private OffsetDateTime startAt;
    private OffsetDateTime endAt;
    private String status;
    private Integer version;
    private String purpose;
    private String owner;

    public static BookingResponse from(Booking booking) {
        if (booking == null) return null;
        BookingResponse dto = new BookingResponse();
        dto.id = booking.getId();
        dto.roomId = booking.getRoom().getId();
        dto.startAt = booking.getOffsetDTStartAt();
        dto.endAt = booking.getOffsetDTEndAt();
        dto.purpose = booking.getPurpose();
        dto.version = booking.getVersion();
        dto.owner = booking.getOwnerSubject();
        return dto;
    }

}