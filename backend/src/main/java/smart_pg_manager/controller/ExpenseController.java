package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Expense;
import smart_pg_manager.service.ExpenseService;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(
            ExpenseService expenseService) {

        this.expenseService = expenseService;
    }

    // ==========================================
    // ADD EXPENSE
    // ==========================================

    @PostMapping(
            "/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<?> addExpense(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody Expense expense) {

        try {

            return ResponseEntity.ok(
                    expenseService.addExpense(
                            expense,
                            ownerId,
                            propertyId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // GET EXPENSES BY OWNER
    // ==========================================

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Expense>>
    getExpensesByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                expenseService
                        .getExpensesByOwner(ownerId)
        );
    }

    // ==========================================
    // GET EXPENSES BY PROPERTY
    // ==========================================

    @GetMapping(
            "/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<List<Expense>>
    getExpensesByProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                expenseService.getExpensesByProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    // ==========================================
    // GET EXPENSES FOR TENANT
    // ==========================================

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<?> getExpensesByTenant(
            @PathVariable Long tenantId) {

        try {

            return ResponseEntity.ok(
                    expenseService
                            .getExpensesByTenant(tenantId)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // GET EXPENSE BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getExpense(
            @PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    expenseService.getExpenseById(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // UPDATE EXPENSE
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(
            @PathVariable Long id,
            @RequestBody Expense expense) {

        try {

            return ResponseEntity.ok(
                    expenseService.updateExpense(
                            id,
                            expense
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ==========================================
    // DELETE EXPENSE
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Long id) {

        try {

            expenseService.deleteExpense(id);

            return ResponseEntity.ok(
                    "Expense deleted successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}