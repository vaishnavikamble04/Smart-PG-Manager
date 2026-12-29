package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.Visitor;

import java.util.List;

public interface VisitorRepository
        extends JpaRepository<Visitor, Long> {

    List<Visitor> findByOwnerId(Long ownerId);

    List<Visitor> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );

    List<Visitor> findByTenantId(Long tenantId);
}