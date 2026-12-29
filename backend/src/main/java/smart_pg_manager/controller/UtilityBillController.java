package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.UtilityBill;
import smart_pg_manager.service.UtilityBillService;

import java.util.List;

@RestController
@RequestMapping("/api/utility-bills")
@CrossOrigin(origins = "*")
public class UtilityBillController {

    private final UtilityBillService utilityBillService;

    public UtilityBillController(
            UtilityBillService utilityBillService) {

        this.utilityBillService = utilityBillService;
    }

    @PostMapping(
            "/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<UtilityBill> addBill(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody UtilityBill bill) {

        return ResponseEntity.ok(
                utilityBillService.addBill(
                        bill,
                        ownerId,
                        propertyId
                )
        );
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<UtilityBill>>
    getBillsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                utilityBillService
                        .getBillsByOwner(ownerId)
        );
    }

    @GetMapping(
            "/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<List<UtilityBill>>
    getBillsByProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                utilityBillService.getBillsByProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilityBill> getBill(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                utilityBillService.getBillById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<UtilityBill> updateBill(
            @PathVariable Long id,
            @RequestBody UtilityBill bill) {

        return ResponseEntity.ok(
                utilityBillService.updateBill(
                        id,
                        bill
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBill(
            @PathVariable Long id) {

        utilityBillService.deleteBill(id);

        return ResponseEntity.ok(
                "Utility bill deleted successfully"
        );
    }
}