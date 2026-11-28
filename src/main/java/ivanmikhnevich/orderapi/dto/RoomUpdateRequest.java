package ivanmikhnevich.orderapi.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class RoomUpdateRequest {
    private String code;
    private String name;
    private Integer capacity;
    private Boolean active;
}
