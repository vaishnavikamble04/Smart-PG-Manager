package smart_pg_manager.repository;

import smart_pg_manager.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByOwnerId(Long ownerId);

    List<Report> findByPropertyId(Long propertyId);

    List<Report> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );
}
