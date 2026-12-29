package smart_pg_manager.controller;

import smart_pg_manager.model.Property;
import smart_pg_manager.service.PropertyService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@CrossOrigin(origins = "*")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    // ==========================================
    // GET ALL PROPERTIES
    // ==========================================

    @GetMapping
    public ResponseEntity<List<Property>> getAllProperties() {

        return ResponseEntity.ok(
                propertyService.getAllProperties()
        );
    }

    // ==========================================
    // SEARCH PG BY CITY / AREA
    //
    // Example:
    // /api/properties/search?city=Pune
    // /api/properties/search?city=Wakad
    // ==========================================

    @GetMapping("/search")
    public ResponseEntity<List<Property>> searchProperties(
            @RequestParam(value = "city", required = false, defaultValue = "") String city) {

        return ResponseEntity.ok(
                propertyService.searchProperties(city)
        );
    }

    // ==========================================
    // ADD PROPERTY
    // ==========================================

    @PostMapping("/owner/{ownerId}")
    public ResponseEntity<?> addProperty(
            @PathVariable Long ownerId,
            @RequestBody Property property) {

        try {

            Property savedProperty =
                    propertyService.addProperty(
                            property,
                            ownerId
                    );

            return ResponseEntity.ok(savedProperty);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // GET PROPERTIES BY OWNER
    // ==========================================

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Property>> getPropertiesByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                propertyService.getPropertiesByOwner(ownerId)
        );
    }

    // ==========================================
    // GET PROPERTY BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getProperty(
            @PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    propertyService.getProperty(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // UPDATE PROPERTY
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProperty(
            @PathVariable Long id,
            @RequestBody Property property) {

        try {

            return ResponseEntity.ok(
                    propertyService.updateProperty(
                            id,
                            property
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // DELETE PROPERTY
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(
            @PathVariable Long id) {

        try {

            propertyService.deleteProperty(id);

            return ResponseEntity.ok(
                    "Property deleted successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}