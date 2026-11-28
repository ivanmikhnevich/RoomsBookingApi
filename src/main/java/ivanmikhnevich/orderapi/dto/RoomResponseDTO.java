package ivanmikhnevich.orderapi.dto;

import ivanmikhnevich.orderapi.dao.Room;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoomResponseDTO {
    private UUID id;
    private String code;
    private String name;
    private Integer capacity;
    private Boolean active;

    public static RoomResponseDTO from(Room room) {
        return RoomResponseDTO.builder()
                .id(room.getId())
                .code(room.getCode())
                .name(room.getName())
                .capacity(room.getCapacity())
                .active(room.getActive())
                .build();
    }
}
