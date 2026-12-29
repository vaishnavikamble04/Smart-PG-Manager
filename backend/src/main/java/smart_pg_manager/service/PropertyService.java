package smart_pg_manager.service;

import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final OwnerRepository ownerRepository;

    public PropertyService(
            PropertyRepository propertyRepository,
            OwnerRepository ownerRepository) {

        this.propertyRepository = propertyRepository;
        this.ownerRepository = ownerRepository;
    }

    // ==========================================
    // ADD PROPERTY
    // ==========================================

    public Property addProperty(
            Property property,
            Long ownerId) {

        Owner owner = ownerRepository
                .findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found")
                );

        // Property name validation
        if (property.getPropertyName() == null ||
                property.getPropertyName().trim().isEmpty()) {

            throw new RuntimeException(
                    "Property name is required"
            );
        }

        // Address validation
        if (property.getAddress() == null ||
                property.getAddress().trim().isEmpty()) {

            throw new RuntimeException(
                    "Address is required"
            );
        }

        // City / area validation
        if (property.getCity() == null ||
                property.getCity().trim().isEmpty()) {

            throw new RuntimeException(
                    "City / Area is required"
            );
        }

        // Clean text
        property.setPropertyName(
                property.getPropertyName().trim()
        );

        property.setAddress(
                property.getAddress().trim()
        );

        property.setCity(
                property.getCity().trim()
        );

        // Default facilities
        if (property.getHasKitchen() == null) {
            property.setHasKitchen(false);
        }

        if (property.getHasHall() == null) {
            property.setHasHall(false);
        }

        if (property.getFacilities() == null) {
            property.setFacilities(new ArrayList<>());
        }

        // Default images
        if (property.getImages() == null) {
            property.setImages(new ArrayList<>());
        }

        // Set owner
        property.setOwner(owner);

        return propertyRepository.save(property);
    }

    // ==========================================
    // GET ALL PROPERTIES
    // ==========================================

    public List<Property> getAllProperties() {

        return propertyRepository.findAll();
    }

    // ==========================================
    // SEARCH PG BY CITY / AREA
    // ==========================================

    public List<Property> searchProperties(String city) {

        // If search is empty, return all PGs
        if (city == null || city.trim().isEmpty()) {

            return propertyRepository.findAll();
        }

        return propertyRepository
                .findByCityContainingIgnoreCase(
                        city.trim()
                );
    }

    // ==========================================
    // GET PROPERTIES BY OWNER
    // ==========================================

    public List<Property> getPropertiesByOwner(
            Long ownerId) {

        return propertyRepository
                .findByOwnerId(ownerId);
    }

    // ==========================================
    // GET PROPERTY BY ID
    // ==========================================

    public Property getProperty(Long id) {

        return propertyRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Property not found"
                        )
                );
    }

    // ==========================================
    // UPDATE PROPERTY
    // ==========================================

    public Property updateProperty(
            Long id,
            Property updatedProperty) {

        Property property = getProperty(id);

        if (updatedProperty.getPropertyName() != null) {

            property.setPropertyName(
                    updatedProperty
                            .getPropertyName()
                            .trim()
            );
        }

        if (updatedProperty.getAddress() != null) {

            property.setAddress(
                    updatedProperty
                            .getAddress()
                            .trim()
            );
        }

        if (updatedProperty.getCity() != null) {

            property.setCity(
                    updatedProperty
                            .getCity()
                            .trim()
            );
        }

        if (updatedProperty.getTotalRooms() != null) {

            property.setTotalRooms(
                    updatedProperty.getTotalRooms()
            );
        }

        if (updatedProperty.getTotalBeds() != null) {

            property.setTotalBeds(
                    updatedProperty.getTotalBeds()
            );
        }

        if (updatedProperty.getRent() != null) {

            property.setRent(
                    updatedProperty.getRent()
            );
        }

        if (updatedProperty.getDescription() != null) {

            property.setDescription(
                    updatedProperty.getDescription()
            );
        }

        if (updatedProperty.getHasKitchen() != null) {

            property.setHasKitchen(
                    updatedProperty.getHasKitchen()
            );
        }

        if (updatedProperty.getHasHall() != null) {

            property.setHasHall(
                    updatedProperty.getHasHall()
            );
        }

        if (updatedProperty.getFacilities() != null) {

            property.setFacilities(
                    updatedProperty.getFacilities()
            );
        }

        if (updatedProperty.getImages() != null) {

            property.setImages(
                    updatedProperty.getImages()
            );
        }

        return propertyRepository.save(property);
    }

    // ==========================================
    // DELETE PROPERTY
    // ==========================================

    public void deleteProperty(Long id) {

        if (!propertyRepository.existsById(id)) {

            throw new RuntimeException(
                    "Property not found"
            );
        }

        propertyRepository.deleteById(id);
    }
}