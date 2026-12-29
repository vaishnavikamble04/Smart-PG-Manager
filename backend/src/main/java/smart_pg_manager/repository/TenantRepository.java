package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.Tenant;

import java.util.List;
import java.util.Optional;

public interface TenantRepository
        extends JpaRepository<Tenant, Long> {

    // =====================================================
    // FIND BY EMAIL
    // =====================================================

    Optional<Tenant> findByEmail(String email);

    // =====================================================
    // CHECK EMAIL
    // =====================================================

    boolean existsByEmail(String email);

    // =====================================================
    // GET TENANTS BY PROPERTY
    // =====================================================

    List<Tenant> findByPropertyId(Long propertyId);

    // =====================================================
    // GET JOIN REQUESTS BY OWNER
    // =====================================================

    List<Tenant> findByPropertyOwnerIdAndJoinRequestStatus(
            Long ownerId,
            String joinRequestStatus
    );

    // =====================================================
    // UPCOMING VACANCIES
    // =====================================================

    List<Tenant>
    findByPropertyOwnerIdAndLeavingDateGreaterThanEqualOrderByLeavingDateAsc(
            Long ownerId,
            java.time.LocalDate leavingDate
    );
}