package ivanmikhnevich.orderapi.repository.TestClasses;

import ivanmikhnevich.orderapi.utils.DateTimeConverter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DateTimeConverterTest {

    private static final ZoneId VILNIUS = ZoneId.of("Europe/Vilnius");

    @Test
    void toLocalDateTime_preservesInstant() {
        OffsetDateTime odt = OffsetDateTime.parse("2024-03-15T10:00:00+02:00");
        LocalDateTime result = DateTimeConverter.toLocalDateTime(odt, VILNIUS);
        assertEquals(LocalDateTime.parse("2024-03-15T10:00:00"), result);
    }

    @Test
    void toOffsetDateTime_usesOfficeOffset() {
        LocalDateTime ldt = LocalDateTime.parse("2024-01-15T10:00:00");
        OffsetDateTime result = DateTimeConverter.toOffsetDateTime(ldt, VILNIUS);
        assertEquals(ZoneOffset.ofHours(2), result.getOffset()); // зимой +02:00
    }

    @Test
    void roundTrip_isStableOutsideDstGap() {
        LocalDateTime ldt = LocalDateTime.parse("2024-06-01T12:00:00");
        OffsetDateTime odt = DateTimeConverter.toOffsetDateTime(ldt, VILNIUS);
        assertEquals(ldt, DateTimeConverter.toLocalDateTime(odt, VILNIUS));
    }
}