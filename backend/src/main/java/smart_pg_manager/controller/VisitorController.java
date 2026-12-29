package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Visitor;
import smart_pg_manager.service.VisitorService;

import java.util.List;

@RestController
@RequestMapping("/api/visitors")
@CrossOrigin(origins = "*")
public class VisitorController {

    private final VisitorService visitorService;

    public VisitorController(
            VisitorService visitorService) {

        this.visitorService = visitorService;
    }

    @PostMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<Visitor> addVisitor(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody Visitor visitor) {

        return ResponseEntity.ok(
                visitorService.addVisitor(
                        visitor,
                        ownerId,
                        propertyId
                )
        );
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Visitor>>
    getVisitorsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                visitorService
                        .getVisitorsByOwner(ownerId)
        );
    }

    @GetMapping(
            "/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<List<Visitor>>
    getVisitorsByProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                visitorService
                        .getVisitorsByProperty(
                                ownerId,
                                propertyId
                        )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Visitor>
    getVisitor(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                visitorService
                        .getVisitorById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Visitor>
    updateVisitor(
            @PathVariable Long id,
            @RequestBody Visitor visitor) {

        return ResponseEntity.ok(
                visitorService.updateVisitor(
                        id,
                        visitor
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String>
    deleteVisitor(
            @PathVariable Long id) {

        visitorService.deleteVisitor(id);

        return ResponseEntity.ok(
                "Visitor deleted successfully"
        );
    }
}