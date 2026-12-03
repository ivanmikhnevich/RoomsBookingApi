package ivanmikhnevich.orderapi.utils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Objects;

public final class DateTimeConverter {
    private DateTimeConverter() {}

    public static LocalDateTime toLocalDateTime(OffsetDateTime offsetDateTime, ZoneId officeZone) {
        Objects.requireNonNull(offsetDateTime, "offsetDateTime");
        Objects.requireNonNull(officeZone, "officeZone");
        return offsetDateTime.atZoneSameInstant(officeZone).toLocalDateTime();
    }

    public static OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime, ZoneId officeZone) {
        Objects.requireNonNull(localDateTime, "localDateTime");
        Objects.requireNonNull(officeZone, "officeZone");
        return localDateTime.atZone(officeZone).toOffsetDateTime();
    }
}
