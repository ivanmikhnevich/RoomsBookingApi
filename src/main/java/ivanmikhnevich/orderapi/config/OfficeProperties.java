package ivanmikhnevich.orderapi.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;

@Component
@ConfigurationProperties(prefix = "office")
@Validated
public class OfficeProperties {
    @NotBlank
    private String timeZone;

    public String getTimeZone() { return timeZone; }
    public void setTimeZone(String timeZone) { this.timeZone = timeZone; }

    public ZoneId zoneId() {
        return ZoneId.of(timeZone);
    }
}
