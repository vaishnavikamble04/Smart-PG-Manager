package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.Complaint;

import java.util.List;

public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    List<Complaint> findByOwnerId(Long ownerId);

    List<Complaint> findByPropertyId(Long propertyId);

    List<Complaint> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );

    List<Complaint> findByTenantId(Long tenantId);
}