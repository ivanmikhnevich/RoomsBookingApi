package ivanmikhnevich.orderapi.dto;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.utils.DateTimeConverter;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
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

    public static BookingResponse from(Booking booking) {
        if (booking == null) return null;
        BookingResponse dto = new BookingResponse();
        dto.id = booking.getId();
        dto.roomId = booking.getRoom().getId();
        dto.startAt = booking.getOffsetDTStartAt();
        dto.endAt = booking.getOffsetDTEndAt();
        dto.purpose = booking.getPurpose();
        dto.version = booking.getVersion();
        return dto;
    }

}