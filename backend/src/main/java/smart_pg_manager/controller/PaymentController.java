package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Payment;
import smart_pg_manager.service.PaymentService;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // ADD PAYMENT FOR TENANT
    @PostMapping("/tenant/{tenantId}")
    public ResponseEntity<Payment> addPayment(
            @PathVariable Long tenantId,
            @RequestBody Payment payment) {

        return ResponseEntity.ok(
                paymentService.addPayment(
                        payment,
                        tenantId
                )
        );
    }

    // GET ALL PAYMENTS
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments()
        );
    }

    // GET PAYMENTS BY TENANT
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Payment>> getPaymentsByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByTenant(
                        tenantId
                )
        );
    }

    // GET PAYMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPayment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(id)
        );
    }

    // UPDATE PAYMENT
    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(
            @PathVariable Long id,
            @RequestBody Payment payment) {

        return ResponseEntity.ok(
                paymentService.updatePayment(
                        id,
                        payment
                )
        );
    }

    /*
     * GET RENT PAYMENTS DUE
     * TODAY OR WITHIN NEXT 7 DAYS
     */
    @GetMapping("/rent-reminders")
    public ResponseEntity<List<Payment>> getUpcomingRentPayments() {

        return ResponseEntity.ok(
                paymentService.getUpcomingRentPayments()
        );
    }

    /*
     * GET OVERDUE RENT PAYMENTS
     */
    @GetMapping("/rent-overdue")
    public ResponseEntity<List<Payment>> getOverdueRentPayments() {

        return ResponseEntity.ok(
                paymentService.getOverdueRentPayments()
        );
    }

    // DELETE PAYMENT
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long id) {

        paymentService.deletePayment(id);

        return ResponseEntity.ok(
                "Payment deleted successfully"
        );
    }
}