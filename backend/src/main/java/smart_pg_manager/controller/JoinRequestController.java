package smart_pg_manager.controller;

import smart_pg_manager.model.JoinRequest;
import smart_pg_manager.service.JoinRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/join-requests")
@CrossOrigin(origins = "*")
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    public JoinRequestController(
            JoinRequestService joinRequestService) {

        this.joinRequestService = joinRequestService;
    }

    // ==========================================
    // TENANT SEND REQUEST
    // ==========================================

    @PostMapping("/tenant/{tenantId}/property/{propertyId}")
    public ResponseEntity<?> sendRequest(
            @PathVariable Long tenantId,
            @PathVariable Long propertyId) {

        try {

            JoinRequest request =
                    joinRequestService.sendRequest(
                            tenantId,
                            propertyId
                    );

            return ResponseEntity.ok(request);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // OWNER GET REQUESTS
    // ==========================================

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<JoinRequest>> getOwnerRequests(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                joinRequestService.getOwnerRequests(ownerId)
        );
    }

    // ==========================================
    // TENANT GET REQUESTS
    // ==========================================

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<JoinRequest>> getTenantRequests(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                joinRequestService.getTenantRequests(tenantId)
        );
    }

    // ==========================================
    // ACCEPT REQUEST
    // ==========================================

    @PutMapping("/{requestId}/accept")
    public ResponseEntity<?> acceptRequest(
            @PathVariable Long requestId) {

        try {

            return ResponseEntity.ok(
                    joinRequestService.acceptRequest(
                            requestId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // REJECT REQUEST
    // ==========================================

    @PutMapping("/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Long requestId) {

        try {

            return ResponseEntity.ok(
                    joinRequestService.rejectRequest(
                            requestId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}