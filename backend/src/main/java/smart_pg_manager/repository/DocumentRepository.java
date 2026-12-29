package smart_pg_manager.repository;

import smart_pg_manager.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByOwnerId(Long ownerId);

    List<Document> findByPropertyId(Long propertyId);

    List<Document> findByTenantId(Long tenantId);

    List<Document> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );

    List<Document> findByOwnerIdAndTenantId(
            Long ownerId,
            Long tenantId
    );
}