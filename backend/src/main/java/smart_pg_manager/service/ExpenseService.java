package smart_pg_manager.service;

import org.springframework.stereotype.Service;

import smart_pg_manager.model.Expense;
import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Tenant;

import smart_pg_manager.repository.ExpenseRepository;
import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.TenantRepository;

import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final OwnerRepository ownerRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            OwnerRepository ownerRepository,
            PropertyRepository propertyRepository,
            TenantRepository tenantRepository) {

        this.expenseRepository = expenseRepository;
        this.ownerRepository = ownerRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }

    // ==========================================
    // ADD EXPENSE
    // ==========================================

    public Expense addExpense(
            Expense expense,
            Long ownerId,
            Long propertyId) {

        Owner owner = ownerRepository
                .findById(ownerId)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Owner not found"
                        )
                );

        Property property = propertyRepository
                .findById(propertyId)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Property not found"
                        )
                );

        if (property.getOwner() == null ||
                property.getOwner().getId() == null ||
                !property.getOwner()
                        .getId()
                        .equals(ownerId)) {

            throw new RuntimeException(
                    "Property does not belong to this owner"
            );
        }

        expense.setOwner(owner);
        expense.setProperty(property);

        return expenseRepository.save(expense);
    }

    // ==========================================
    // GET EXPENSES BY OWNER
    // ==========================================

    public List<Expense> getExpensesByOwner(
            Long ownerId) {

        return expenseRepository
                .findByOwnerId(ownerId);
    }

    // ==========================================
    // GET EXPENSES BY PROPERTY
    // ==========================================

    public List<Expense> getExpensesByProperty(
            Long ownerId,
            Long propertyId) {

        return expenseRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    // ==========================================
    // GET EXPENSES FOR TENANT
    // ==========================================

    public List<Expense> getExpensesByTenant(
            Long tenantId) {

        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Tenant not found"
                        )
                );

        /*
         * A tenant must be connected
         * to a property.
         */

        if (tenant.getProperty() == null ||
                tenant.getProperty().getId() == null) {

            throw new RuntimeException(
                    "Your tenant account is not yet connected to an owner or property."
            );
        }

        Long propertyId =
                tenant.getProperty().getId();

        return expenseRepository
                .findByPropertyId(propertyId);
    }

    // ==========================================
    // GET EXPENSE BY ID
    // ==========================================

    public Expense getExpenseById(Long id) {

        return expenseRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Expense not found"
                        )
                );
    }

    // ==========================================
    // UPDATE EXPENSE
    // ==========================================

    public Expense updateExpense(
            Long id,
            Expense updatedExpense) {

        Expense expense =
                getExpenseById(id);

        expense.setTitle(
                updatedExpense.getTitle()
        );

        expense.setCategory(
                updatedExpense.getCategory()
        );

        expense.setAmount(
                updatedExpense.getAmount()
        );

        expense.setExpenseDate(
                updatedExpense.getExpenseDate()
        );

        expense.setDescription(
                updatedExpense.getDescription()
        );

        return expenseRepository.save(expense);
    }

    // ==========================================
    // DELETE EXPENSE
    // ==========================================

    public void deleteExpense(Long id) {

        if (!expenseRepository.existsById(id)) {

            throw new RuntimeException(
                    "Expense not found"
            );
        }

        expenseRepository.deleteById(id);
    }
}