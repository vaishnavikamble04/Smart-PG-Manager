package smart_pg_manager.service;

import smart_pg_manager.model.JoinRequest;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Tenant;
import smart_pg_manager.repository.JoinRequestRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.TenantRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;

    public JoinRequestService(
            JoinRequestRepository joinRequestRepository,
            TenantRepository tenantRepository,
            PropertyRepository propertyRepository) {

        this.joinRequestRepository = joinRequestRepository;
        this.tenantRepository = tenantRepository;
        this.propertyRepository = propertyRepository;
    }

    // ==========================================
    // TENANT SEND JOIN REQUEST
    // ==========================================

    public JoinRequest sendRequest(
            Long tenantId,
            Long propertyId) {

        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(() ->
                        new RuntimeException("Tenant not found")
                );

        Property property = propertyRepository
                .findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found")
                );

        // Check existing pending request

        boolean alreadyRequested =
                joinRequestRepository
                        .existsByTenantIdAndPropertyIdAndStatus(
                                tenantId,
                                propertyId,
                                "PENDING"
                        );

        if (alreadyRequested) {

            throw new RuntimeException(
                    "You have already sent a join request for this PG."
            );
        }

        JoinRequest request = new JoinRequest();

        request.setTenant(tenant);

        request.setProperty(property);

        request.setStatus("PENDING");

        return joinRequestRepository.save(request);
    }

    // ==========================================
    // OWNER GET REQUESTS
    // ==========================================

    public List<JoinRequest> getOwnerRequests(
            Long ownerId) {

        return joinRequestRepository
                .findByPropertyOwnerId(ownerId);
    }

    // ==========================================
    // TENANT GET REQUESTS
    // ==========================================

    public List<JoinRequest> getTenantRequests(
            Long tenantId) {

        return joinRequestRepository
                .findByTenantId(tenantId);
    }

    // ==========================================
    // ACCEPT REQUEST
    // ==========================================

    public JoinRequest acceptRequest(
            Long requestId) {

        JoinRequest request =
                joinRequestRepository
                        .findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Join request not found"
                                )
                        );

        request.setStatus("ACCEPTED");

        return joinRequestRepository.save(request);
    }

    // ==========================================
    // REJECT REQUEST
    // ==========================================

    public JoinRequest rejectRequest(
            Long requestId) {

        JoinRequest request =
                joinRequestRepository
                        .findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Join request not found"
                                )
                        );

        request.setStatus("REJECTED");

        return joinRequestRepository.save(request);
    }
}