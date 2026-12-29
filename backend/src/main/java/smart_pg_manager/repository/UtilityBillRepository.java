package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.UtilityBill;

import java.util.List;

public interface UtilityBillRepository
        extends JpaRepository<UtilityBill, Long> {

    List<UtilityBill> findByOwnerId(Long ownerId);

    List<UtilityBill> findByPropertyId(Long propertyId);

    List<UtilityBill> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );
}