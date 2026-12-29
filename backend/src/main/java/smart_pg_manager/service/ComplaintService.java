package smart_pg_manager.service;

import org.springframework.stereotype.Service;

import smart_pg_manager.model.Complaint;
import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Tenant;
import smart_pg_manager.repository.ComplaintRepository;
import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.TenantRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final OwnerRepository ownerRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            OwnerRepository ownerRepository,
            PropertyRepository propertyRepository,
            TenantRepository tenantRepository) {

        this.complaintRepository = complaintRepository;
        this.ownerRepository = ownerRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }

    // =========================================================
    // TENANT - ADD COMPLAINT
    // =========================================================

    public Complaint addTenantComplaint(
            Complaint complaint,
            Long tenantId) {

        // Find tenant
        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tenant not found with id: " + tenantId
                        )
                );

        // Check tenant property
        if (tenant.getProperty() == null) {
            throw new RuntimeException(
                    "Tenant is not assigned to any property"
            );
        }

        // Get property
        Property property = tenant.getProperty();

        // Check property owner
        if (property.getOwner() == null) {
            throw new RuntimeException(
                    "Property owner not found"
            );
        }

        // Get owner
        Owner owner = property.getOwner();

        // Set relationships
        complaint.setTenant(tenant);
        complaint.setProperty(property);
        complaint.setOwner(owner);

        // Default status
        if (complaint.getStatus() == null ||
                complaint.getStatus().trim().isEmpty()) {

            complaint.setStatus("PENDING");
        }

        // Complaint date
        if (complaint.getComplaintDate() == null) {

            complaint.setComplaintDate(
                    LocalDate.now()
            );
        }

        // Save
        return complaintRepository.save(complaint);
    }

    // =========================================================
    // TENANT - GET MY COMPLAINTS
    // =========================================================

    public List<Complaint> getComplaintsByTenant(
            Long tenantId) {

        // Check tenant exists
        if (!tenantRepository.existsById(tenantId)) {

            throw new RuntimeException(
                    "Tenant not found with id: " + tenantId
            );
        }

        return complaintRepository.findByTenantId(tenantId);
    }

    // =========================================================
    // OWNER - ADD COMPLAINT
    // =========================================================

    public Complaint addComplaint(
            Complaint complaint,
            Long ownerId,
            Long propertyId) {

        Owner owner = ownerRepository
                .findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Owner not found with id: " + ownerId
                        )
                );

        Property property = propertyRepository
                .findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Property not found with id: " + propertyId
                        )
                );

        if (property.getOwner() == null ||
                property.getOwner().getId() == null ||
                !property.getOwner().getId().equals(ownerId)) {

            throw new RuntimeException(
                    "This property does not belong to this owner"
            );
        }

        complaint.setOwner(owner);
        complaint.setProperty(property);

        if (complaint.getStatus() == null ||
                complaint.getStatus().trim().isEmpty()) {

            complaint.setStatus("PENDING");
        }

        if (complaint.getComplaintDate() == null) {

            complaint.setComplaintDate(
                    LocalDate.now()
            );
        }

        return complaintRepository.save(complaint);
    }

    // =========================================================
    // OWNER - GET COMPLAINTS
    // =========================================================

    public List<Complaint> getComplaintsByOwner(
            Long ownerId) {

        return complaintRepository
                .findByOwnerId(ownerId);
    }

    // =========================================================
    // OWNER - GET PROPERTY COMPLAINTS
    // =========================================================

    public List<Complaint> getComplaintsByProperty(
            Long ownerId,
            Long propertyId) {

        return complaintRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    // =========================================================
    // GET SINGLE COMPLAINT
    // =========================================================

    public Complaint getComplaintById(Long id) {

        return complaintRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Complaint not found with id: " + id
                        )
                );
    }

    // =========================================================
    // UPDATE COMPLAINT
    // =========================================================

    public Complaint updateComplaint(
            Long id,
            Complaint updatedComplaint) {

        Complaint existing =
                getComplaintById(id);

        if (updatedComplaint.getTitle() != null) {
            existing.setTitle(
                    updatedComplaint.getTitle()
            );
        }

        if (updatedComplaint.getCategory() != null) {
            existing.setCategory(
                    updatedComplaint.getCategory()
            );
        }

        if (updatedComplaint.getDescription() != null) {
            existing.setDescription(
                    updatedComplaint.getDescription()
            );
        }

        if (updatedComplaint.getStatus() != null) {

            existing.setStatus(
                    updatedComplaint.getStatus()
            );

            // Automatically set resolved date
            if ("RESOLVED".equalsIgnoreCase(
                    updatedComplaint.getStatus())) {

                existing.setResolvedDate(
                        LocalDate.now()
                );
            }
        }

        if (updatedComplaint.getComplaintDate() != null) {
            existing.setComplaintDate(
                    updatedComplaint.getComplaintDate()
            );
        }

        if (updatedComplaint.getResolvedDate() != null) {
            existing.setResolvedDate(
                    updatedComplaint.getResolvedDate()
            );
        }

        return complaintRepository.save(existing);
    }

    // =========================================================
    // DELETE COMPLAINT
    // =========================================================

    public void deleteComplaint(Long id) {

        if (!complaintRepository.existsById(id)) {

            throw new RuntimeException(
                    "Complaint not found with id: " + id
            );
        }

        complaintRepository.deleteById(id);
    }
}