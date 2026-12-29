package smart_pg_manager.controller;

import smart_pg_manager.model.Room;
import smart_pg_manager.service.RoomService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping("/property/{propertyId}")
    public ResponseEntity<Room> addRoom(
            @PathVariable Long propertyId,
            @RequestBody Room room) {

        return ResponseEntity.ok(
                roomService.addRoom(room, propertyId)
        );
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<Room>> getRoomsByProperty(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                roomService.getRoomsByProperty(propertyId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoom(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                roomService.getRoom(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(
            @PathVariable Long id,
            @RequestBody Room room) {

        return ResponseEntity.ok(
                roomService.updateRoom(id, room)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRoom(
            @PathVariable Long id) {

        roomService.deleteRoom(id);

        return ResponseEntity.ok(
                "Room deleted successfully"
        );
    }
}