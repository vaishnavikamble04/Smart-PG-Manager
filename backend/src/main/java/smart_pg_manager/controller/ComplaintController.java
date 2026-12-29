package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Complaint;
import smart_pg_manager.service.ComplaintService;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "*")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // =========================================================
    // TENANT - ADD COMPLAINT
    // =========================================================

    @PostMapping("/tenant/{tenantId}")
    public ResponseEntity<Complaint> addTenantComplaint(
            @PathVariable Long tenantId,
            @RequestBody Complaint complaint) {

        return ResponseEntity.ok(
                complaintService.addTenantComplaint(
                        complaint,
                        tenantId
                )
        );
    }

    // =========================================================
    // TENANT - GET MY COMPLAINTS
    // =========================================================

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Complaint>> getComplaintsByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByTenant(tenantId)
        );
    }

    // =========================================================
    // OWNER - ADD COMPLAINT
    // =========================================================

    @PostMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<Complaint> addComplaint(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody Complaint complaint) {

        return ResponseEntity.ok(
                complaintService.addComplaint(
                        complaint,
                        ownerId,
                        propertyId
                )
        );
    }

    // =========================================================
    // OWNER - GET ALL COMPLAINTS
    // =========================================================

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Complaint>> getComplaintsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByOwner(ownerId)
        );
    }

    // =========================================================
    // OWNER - GET PROPERTY COMPLAINTS
    // =========================================================

    @GetMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<List<Complaint>> getComplaintsByProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    // =========================================================
    // GET SINGLE COMPLAINT
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Complaint> getComplaint(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                complaintService.getComplaintById(id)
        );
    }

    // =========================================================
    // UPDATE COMPLAINT
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<Complaint> updateComplaint(
            @PathVariable Long id,
            @RequestBody Complaint complaint) {

        return ResponseEntity.ok(
                complaintService.updateComplaint(
                        id,
                        complaint
                )
        );
    }

    // =========================================================
    // DELETE COMPLAINT
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComplaint(
            @PathVariable Long id) {

        complaintService.deleteComplaint(id);

        return ResponseEntity.ok(
                "Complaint deleted successfully"
        );
    }
}