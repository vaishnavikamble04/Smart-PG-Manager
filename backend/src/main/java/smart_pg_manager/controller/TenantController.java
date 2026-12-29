package smart_pg_manager.controller;

import smart_pg_manager.model.Tenant;
import smart_pg_manager.service.TenantService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@CrossOrigin(origins = "*")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    // =====================================================
    // TENANT REGISTRATION
    // =====================================================

    @PostMapping("/register")
    public ResponseEntity<?> registerTenant(
            @RequestBody Tenant tenant) {

        try {

            return ResponseEntity.ok(
                    tenantService.registerTenant(tenant)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // TENANT LOGIN
    // =====================================================

    @PostMapping("/login")
    public ResponseEntity<?> loginTenant(
            @RequestBody Tenant tenant) {

        try {

            return ResponseEntity.ok(
                    tenantService.loginTenant(
                            tenant.getEmail(),
                            tenant.getPassword()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // OWNER ADD TENANT DIRECTLY
    // =====================================================

    @PostMapping("/property/{propertyId}/room/{roomId}")
    public ResponseEntity<?> addTenant(
            @PathVariable Long propertyId,
            @PathVariable Long roomId,
            @RequestBody Tenant tenant) {

        try {

            return ResponseEntity.ok(
                    tenantService.addTenant(
                            tenant,
                            propertyId,
                            roomId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // TENANT REQUEST TO JOIN PG
    // =====================================================

    @PostMapping("/{tenantId}/join/{propertyId}")
    public ResponseEntity<?> requestToJoin(
            @PathVariable Long tenantId,
            @PathVariable Long propertyId) {

        try {

            return ResponseEntity.ok(
                    tenantService.requestToJoin(
                            tenantId,
                            propertyId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // GET JOIN REQUESTS
    // =====================================================

    @GetMapping("/join-requests/owner/{ownerId}")
    public ResponseEntity<?> getJoinRequests(
            @PathVariable Long ownerId) {

        try {

            return ResponseEntity.ok(
                    tenantService.getJoinRequests(ownerId)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // SEND APPROVAL OTP
    // =====================================================

    @PutMapping("/{tenantId}/join/approve/{roomId}")
    public ResponseEntity<?> approveJoinRequest(
            @PathVariable Long tenantId,
            @PathVariable Long roomId) {

        try {

            return ResponseEntity.ok(
                    tenantService.sendApprovalOtp(
                            tenantId,
                            roomId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // VERIFY OTP
    // =====================================================

    @PutMapping("/{tenantId}/join/verify-otp")
    public ResponseEntity<?> verifyApprovalOtp(
            @PathVariable Long tenantId,
            @RequestParam String otp) {

        try {

            return ResponseEntity.ok(
                    tenantService.verifyApprovalOtp(
                            tenantId,
                            otp
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // REJECT JOIN REQUEST
    // =====================================================

    @PutMapping("/{tenantId}/join/reject")
    public ResponseEntity<?> rejectJoinRequest(
            @PathVariable Long tenantId) {

        try {

            return ResponseEntity.ok(
                    tenantService.rejectJoinRequest(
                            tenantId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // SET LEAVING DATE
    // =====================================================

    @PutMapping("/{tenantId}/leaving")
    public ResponseEntity<?> setLeavingDate(
            @PathVariable Long tenantId,
            @RequestBody LeavingRequest request) {

        try {

            LocalDate leavingDate =
                    LocalDate.parse(
                            request.getLeavingDate()
                    );

            return ResponseEntity.ok(
                    tenantService.setLeavingDate(
                            tenantId,
                            leavingDate,
                            request.getLeavingReason()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body("Invalid leaving date. Use yyyy-MM-dd");
        }
    }

    // =====================================================
    // CLEAR LEAVING DATE
    // =====================================================

    @DeleteMapping("/{tenantId}/leaving")
    public ResponseEntity<?> clearLeavingDate(
            @PathVariable Long tenantId) {

        try {

            return ResponseEntity.ok(
                    tenantService.clearLeavingDate(
                            tenantId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // UPCOMING VACANCIES
    // =====================================================

    @GetMapping("/upcoming-vacancies/owner/{ownerId}")
    public ResponseEntity<?> getUpcomingVacancies(
            @PathVariable Long ownerId) {

        try {

            return ResponseEntity.ok(
                    tenantService.getUpcomingVacancies(
                            ownerId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // GET ALL TENANTS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<Tenant>> getAllTenants() {

        return ResponseEntity.ok(
                tenantService.getAllTenants()
        );
    }

    // =====================================================
    // GET TENANTS BY PROPERTY
    // =====================================================

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<Tenant>>
    getTenantsByProperty(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                tenantService.getTenantsByProperty(
                        propertyId
                )
        );
    }

    // =====================================================
    // GET TENANT
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getTenant(
            @PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    tenantService.getTenant(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // UPDATE TENANT
    // =====================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTenant(
            @PathVariable Long id,
            @RequestBody Tenant tenant) {

        try {

            return ResponseEntity.ok(
                    tenantService.updateTenant(
                            id,
                            tenant
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // DELETE TENANT
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTenant(
            @PathVariable Long id) {

        try {

            tenantService.deleteTenant(id);

            return ResponseEntity.ok(
                    "Tenant deleted successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // LEAVING REQUEST DTO
    // =====================================================

    public static class LeavingRequest {

        private String leavingDate;

        private String leavingReason;

        public String getLeavingDate() {
            return leavingDate;
        }

        public void setLeavingDate(
                String leavingDate) {

            this.leavingDate = leavingDate;
        }

        public String getLeavingReason() {
            return leavingReason;
        }

        public void setLeavingReason(
                String leavingReason) {

            this.leavingReason = leavingReason;
        }
    }
}