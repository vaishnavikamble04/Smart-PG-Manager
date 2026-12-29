package smart_pg_manager.repository;

import smart_pg_manager.model.JoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JoinRequestRepository
        extends JpaRepository<JoinRequest, Long> {

    List<JoinRequest> findByPropertyOwnerId(Long ownerId);

    List<JoinRequest> findByTenantId(Long tenantId);

    boolean existsByTenantIdAndPropertyIdAndStatus(
            Long tenantId,
            Long propertyId,
            String status
    );
}