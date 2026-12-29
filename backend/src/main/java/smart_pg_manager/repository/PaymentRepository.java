package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.Payment;

import java.util.List;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByTenantId(Long tenantId);

    List<Payment> findByTenantPropertyId(Long propertyId);

    void deleteByTenantId(Long tenantId);
}