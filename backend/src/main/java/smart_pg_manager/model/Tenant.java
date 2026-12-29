package smart_pg_manager.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tenants")
@Data
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    private String address;

    private String idProof;

    @Column(nullable = false)
    private String password;

    private Boolean policeVerified = false;

    private String leavingReason;

    // =====================================================
    // LEAVING DATE
    // =====================================================

    private LocalDate leavingDate;

    // =====================================================
    // JOIN REQUEST STATUS
    // =====================================================
    /*
     * NONE
     * PENDING
     * APPROVED
     * WAITING_FOR_BED
     * REJECTED
     * LEFT is no longer required because the old tenant
     * will be deleted automatically.
     */

    private String joinRequestStatus = "NONE";

    // =====================================================
    // RENT INFORMATION
    // =====================================================

    private Integer rentDurationMonths;

    private Double rentAmount;

    private LocalDate rentStartDate;

    // =====================================================
    // EMAIL OTP
    // =====================================================

    private String otp;

    private LocalDateTime otpExpiry;

    /*
     * Used for:
     *
     * 1. OTP room selection before approval
     * 2. Replacement tenant waiting for this room
     */
    private Long pendingRoomId;

    // =====================================================
    // PROPERTY
    // =====================================================

    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;

    // =====================================================
    // ROOM
    // =====================================================

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;
}