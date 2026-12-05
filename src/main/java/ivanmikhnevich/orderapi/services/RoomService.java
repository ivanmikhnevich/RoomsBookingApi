package ivanmikhnevich.orderapi.services;

import ivanmikhnevich.orderapi.dao.Room;
import ivanmikhnevich.orderapi.dao.RoomEquipment;
import ivanmikhnevich.orderapi.dao.RoomEquipmentId;
import ivanmikhnevich.orderapi.dto.RoomUpdateRequest;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.ForbiddenException;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.NotFoundException;
import ivanmikhnevich.orderapi.repository.RoomEquipmentRepository;
import ivanmikhnevich.orderapi.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {
    //here will be placed field + constructor for logging with log4j2
    private RoomRepository roomRepository;
    private RoomEquipmentRepository roomEquipmentRepository;

    public Room getRoomById(UUID id){
        return roomRepository.findById(id).orElseThrow(NotFoundException::roomNotFound);
    }

    public List<Room> getActiveRooms() throws NotFoundException{
        List<Room> rooms = new ArrayList<>();
        try{
            rooms = roomRepository.findAllByActiveTrue();
            if(rooms.isEmpty()) throw NotFoundException.roomNotFound();
        } catch(DataAccessException da_e) {
            da_e.printStackTrace();
            throw NotFoundException.roomNotFound();
        }
        return rooms;
    }

    public Room getRoomByCode(String code) throws NotFoundException{
        return roomRepository.findByCode(code).orElseThrow(NotFoundException::roomNotFound);
    }

    public List<Room> getSuitableRooms(OffsetDateTime startAt, OffsetDateTime endAt, Integer attendees, List<String> expectedEquipmentCodes) throws NotFoundException {
        List<Room> suitableRooms;
        List<String> codes = expectedEquipmentCodes == null ? List.of() : expectedEquipmentCodes;
        if(codes.isEmpty())return suitableRooms = roomRepository.findAvailableRooms(startAt, endAt, attendees);

        List<String> distinctCodes = codes.stream().distinct().toList();
        suitableRooms = roomRepository.findAvailableRoomsWithEquipment(startAt, endAt, attendees, expectedEquipmentCodes);
        if(suitableRooms.isEmpty())throw NotFoundException.roomNotFound();

        return suitableRooms;
    }

    public Room createRoomAndSchedule(UUID id, String code, String name, Integer capacity, Boolean active, Boolean isAdmin) {
        if(Boolean.FALSE.equals(isAdmin)) throw new ForbiddenException("Room can be created by admin only");
        Room new_room = new Room(id, code, name, capacity, active);
        return roomRepository.save(new_room);
    }

    public Room updateRoom(UUID id, RoomUpdateRequest request, Boolean isAdmin) {
        if(!isAdmin) throw new ForbiddenException("Room can be created by admin only");
        Room room = getRoomById(id);

        if (request.getCode() != null) room.setCode(request.getCode());
        if (request.getName() != null) room.setName(request.getName());
        if (request.getCapacity() != null) room.setCapacity(request.getCapacity());
        if (request.getActive() != null) room.setActive(request.getActive());

        return roomRepository.save(room);
    }

    public Room deactivateRoom(UUID id, Boolean isAdmin){
        if(Boolean.FALSE.equals(isAdmin)) throw new ForbiddenException("Room can be created by admin only");
        Room deactivated_room = getRoomById(id);
        deactivated_room.setActive(false);
        return roomRepository.save(deactivated_room);
    }

}