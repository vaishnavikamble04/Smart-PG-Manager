package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_pg_manager.model.Notice;

import java.util.List;

public interface NoticeRepository
        extends JpaRepository<Notice, Long> {

    List<Notice> findByOwnerId(Long ownerId);

    List<Notice> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );
}