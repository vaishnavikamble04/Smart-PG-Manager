package smart_pg_manager.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "join_requests")
@Data
public class JoinRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // TENANT
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // ==========================================
    // PROPERTY / PG
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    // ==========================================
    // REQUEST STATUS
    // ==========================================

    private String status = "PENDING";

    // ==========================================
    // REQUEST DATE
    // ==========================================

    private LocalDateTime requestDate = LocalDateTime.now();
}