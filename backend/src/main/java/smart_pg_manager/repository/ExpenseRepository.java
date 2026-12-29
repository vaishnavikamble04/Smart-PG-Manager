package smart_pg_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smart_pg_manager.model.Expense;

import java.util.List;

public interface ExpenseRepository
        extends JpaRepository<Expense, Long> {

    List<Expense> findByOwnerId(Long ownerId);

    List<Expense> findByPropertyId(Long propertyId);

    List<Expense> findByOwnerIdAndPropertyId(
            Long ownerId,
            Long propertyId
    );
}