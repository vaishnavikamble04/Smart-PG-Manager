package smart_pg_manager.repository;

import smart_pg_manager.model.Property;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository
        extends JpaRepository<Property, Long> {

    // PGs belonging to an owner
    List<Property> findByOwnerId(Long ownerId);

    // Search PG by city / area
    List<Property> findByCityContainingIgnoreCase(
            String city
    );
}