package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.Room;
import ivanmikhnevich.orderapi.dto.RoomCreateRequest;
import ivanmikhnevich.orderapi.dto.RoomResponseDTO;
import ivanmikhnevich.orderapi.dto.RoomUpdateRequest;
import ivanmikhnevich.orderapi.services.RoomService;
import ivanmikhnevich.orderapi.utils.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;
    private final CurrentUserProvider currentUser;

    @GetMapping("/rooms")
    @ResponseStatus(HttpStatus.OK)
    public List<Room> getActiveRooms(){
        return roomService.getActiveRooms();
    }

    @GetMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Room getRoomById(@PathVariable UUID id){
        return roomService.getRoomById(id);
    }

    @GetMapping("/availability?startAt=&endAt=&attendees=&equipment=")
    @ResponseStatus(HttpStatus.OK)
    public List<RoomResponseDTO> getAvailableRooms(@RequestParam OffsetDateTime startAt, @RequestParam OffsetDateTime endAt, @RequestParam Integer attendees, @RequestParam(required=false, defaultValue="") List<String> roomEquipment){
        return roomService.getSuitableRooms(startAt, endAt, attendees, roomEquipment).stream().map(RoomResponseDTO::from).toList();
    }

    //Admin
    @PostMapping("/admin/rooms")
    public ResponseEntity<Room> createRoomAndSchedule(@RequestBody RoomCreateRequest request){

        Room newRoom = roomService.createRoomAndSchedule(request.getId(), request.getCode(), request.getName(),
                request.getCapacity(), request.getActive(), currentUser.isAdmin()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(newRoom.getId()).toUri();
        return ResponseEntity.created(location).body(newRoom);
    }

    @PatchMapping("/admin/rooms/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Room changeRoomOrSchedule(@PathVariable UUID id, @RequestBody RoomUpdateRequest request){
        Room updateRoom = roomService.updateRoom(id, request, currentUser.isAdmin());
        return updateRoom;
    }

    @PostMapping("/admin/rooms/{id}/deactivate")
    public ResponseEntity<RoomResponseDTO> deactivateRoom(@PathVariable UUID id){
        Room deactivated = roomService.deactivateRoom(id, currentUser.isAdmin());
        return ResponseEntity.ok(RoomResponseDTO.from(deactivated));
    }
}
