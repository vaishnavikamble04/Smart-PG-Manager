package smart_pg_manager.service;

import org.springframework.stereotype.Service;

import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Visitor;
import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.VisitorRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class VisitorService {

    private final VisitorRepository visitorRepository;
    private final OwnerRepository ownerRepository;
    private final PropertyRepository propertyRepository;

    public VisitorService(
            VisitorRepository visitorRepository,
            OwnerRepository ownerRepository,
            PropertyRepository propertyRepository) {

        this.visitorRepository = visitorRepository;
        this.ownerRepository = ownerRepository;
        this.propertyRepository = propertyRepository;
    }

    public Visitor addVisitor(
            Visitor visitor,
            Long ownerId,
            Long propertyId) {

        Owner owner = ownerRepository
                .findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Owner not found"
                        ));

        Property property = propertyRepository
                .findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Property not found"
                        ));

        if (property.getOwner() == null ||
                !property.getOwner().getId().equals(ownerId)) {

            throw new RuntimeException(
                    "Property does not belong to this owner"
            );
        }

        visitor.setOwner(owner);
        visitor.setProperty(property);

        if (visitor.getVisitDate() == null) {
            visitor.setVisitDate(LocalDate.now());
        }

        if (visitor.getStatus() == null ||
                visitor.getStatus().isBlank()) {

            visitor.setStatus("INSIDE");
        }

        return visitorRepository.save(visitor);
    }

    public List<Visitor> getVisitorsByOwner(
            Long ownerId) {

        return visitorRepository
                .findByOwnerId(ownerId);
    }

    public List<Visitor> getVisitorsByProperty(
            Long ownerId,
            Long propertyId) {

        return visitorRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    public Visitor getVisitorById(Long id) {

        return visitorRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Visitor not found"
                        ));
    }

    public Visitor updateVisitor(
            Long id,
            Visitor updatedVisitor) {

        Visitor visitor = getVisitorById(id);

        visitor.setVisitorName(
                updatedVisitor.getVisitorName()
        );

        visitor.setPhone(
                updatedVisitor.getPhone()
        );

        visitor.setPurpose(
                updatedVisitor.getPurpose()
        );

        visitor.setVisitDate(
                updatedVisitor.getVisitDate()
        );

        visitor.setEntryTime(
                updatedVisitor.getEntryTime()
        );

        visitor.setExitTime(
                updatedVisitor.getExitTime()
        );

        visitor.setStatus(
                updatedVisitor.getStatus()
        );

        return visitorRepository.save(visitor);
    }

    public void deleteVisitor(Long id) {

        if (!visitorRepository.existsById(id)) {

            throw new RuntimeException(
                    "Visitor not found"
            );
        }

        visitorRepository.deleteById(id);
    }
}