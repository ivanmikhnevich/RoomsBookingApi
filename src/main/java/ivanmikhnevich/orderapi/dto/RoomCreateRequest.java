package ivanmikhnevich.orderapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
public class RoomCreateRequest {
    private UUID id;
    private String code;
    private String name;
    private Integer capacity;
    private Boolean active;
}