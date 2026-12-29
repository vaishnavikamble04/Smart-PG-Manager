package smart_pg_manager.service;

import smart_pg_manager.model.Property;
import smart_pg_manager.model.Room;
import smart_pg_manager.model.Tenant;

import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.RoomRepository;
import smart_pg_manager.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;

    public RoomService(
            RoomRepository roomRepository,
            PropertyRepository propertyRepository,
            TenantRepository tenantRepository) {

        this.roomRepository = roomRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }

    public Room addRoom(Room room, Long propertyId) {

        Property property = propertyRepository
                .findById(propertyId)
                .orElseThrow(
                        () -> new RuntimeException("Property not found")
                );

        if (room.getTotalBeds() == null || room.getTotalBeds() <= 0) {
            throw new RuntimeException(
                    "Total beds must be greater than 0"
            );
        }

        if (room.getRent() == null || room.getRent() <= 0) {
            throw new RuntimeException(
                    "Rent must be greater than 0"
            );
        }

        room.setProperty(property);

        room.setAvailableBeds(room.getTotalBeds());

        return roomRepository.save(room);
    }

    public List<Room> getRoomsByProperty(Long propertyId) {

        return roomRepository.findByPropertyId(propertyId);
    }

    public Room getRoom(Long id) {

        return roomRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException("Room not found")
                );
    }

    public Room updateRoom(Long id, Room updatedRoom) {

        Room room = getRoom(id);

        room.setRoomNumber(updatedRoom.getRoomNumber());

        room.setTotalBeds(updatedRoom.getTotalBeds());

        if (updatedRoom.getAvailableBeds() != null) {

            room.setAvailableBeds(
                    updatedRoom.getAvailableBeds()
            );
        }

        if (updatedRoom.getRent() != null &&
                updatedRoom.getRent() > 0) {

            room.setRent(updatedRoom.getRent());
        }

        return roomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(Long id) {

        Room room = roomRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException("Room not found")
                );

        /*
         * Find all tenants and disconnect
         * tenants assigned to this room.
         */

        List<Tenant> tenants =
                tenantRepository.findAll();

        for (Tenant tenant : tenants) {

            if (tenant.getRoom() != null &&
                    tenant.getRoom().getId() != null &&
                    tenant.getRoom()
                            .getId()
                            .equals(id)) {

                tenant.setRoom(null);

                tenantRepository.save(tenant);
            }
        }

        /*
         * Now no tenant is connected
         * to this room, so it can be deleted.
         */

        roomRepository.delete(room);
    }
}