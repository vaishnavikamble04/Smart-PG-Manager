package smart_pg_manager.service;

import org.springframework.stereotype.Service;

import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.UtilityBill;

import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.UtilityBillRepository;

import java.util.List;

@Service
public class UtilityBillService {

    private final UtilityBillRepository utilityBillRepository;
    private final OwnerRepository ownerRepository;
    private final PropertyRepository propertyRepository;

    public UtilityBillService(
            UtilityBillRepository utilityBillRepository,
            OwnerRepository ownerRepository,
            PropertyRepository propertyRepository) {

        this.utilityBillRepository = utilityBillRepository;
        this.ownerRepository = ownerRepository;
        this.propertyRepository = propertyRepository;
    }

    public UtilityBill addBill(
            UtilityBill bill,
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

        if (!property.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException(
                    "Property does not belong to this owner"
            );
        }

        bill.setOwner(owner);
        bill.setProperty(property);

        return utilityBillRepository.save(bill);
    }

    public List<UtilityBill> getBillsByOwner(
            Long ownerId) {

        return utilityBillRepository
                .findByOwnerId(ownerId);
    }

    public List<UtilityBill> getBillsByProperty(
            Long ownerId,
            Long propertyId) {

        return utilityBillRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    public UtilityBill getBillById(Long id) {

        return utilityBillRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Utility bill not found"
                        )
                );
    }

    public UtilityBill updateBill(
            Long id,
            UtilityBill updatedBill) {

        UtilityBill bill = getBillById(id);

        bill.setBillType(
                updatedBill.getBillType()
        );

        bill.setAmount(
                updatedBill.getAmount()
        );

        bill.setBillDate(
                updatedBill.getBillDate()
        );

        bill.setDueDate(
                updatedBill.getDueDate()
        );

        bill.setStatus(
                updatedBill.getStatus()
        );

        bill.setDescription(
                updatedBill.getDescription()
        );

        return utilityBillRepository.save(bill);
    }

    public void deleteBill(Long id) {

        if (!utilityBillRepository.existsById(id)) {
            throw new RuntimeException(
                    "Utility bill not found"
            );
        }

        utilityBillRepository.deleteById(id);
    }
}