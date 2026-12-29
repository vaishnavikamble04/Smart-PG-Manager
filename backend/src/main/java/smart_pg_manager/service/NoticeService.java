package smart_pg_manager.service;

import org.springframework.stereotype.Service;

import smart_pg_manager.model.Notice;
import smart_pg_manager.model.Owner;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Tenant;
import smart_pg_manager.repository.NoticeRepository;
import smart_pg_manager.repository.OwnerRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.TenantRepository;

import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final OwnerRepository ownerRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;

    public NoticeService(
            NoticeRepository noticeRepository,
            OwnerRepository ownerRepository,
            PropertyRepository propertyRepository,
            TenantRepository tenantRepository) {

        this.noticeRepository = noticeRepository;
        this.ownerRepository = ownerRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }

    // =====================================================
    // ADD NOTICE
    // =====================================================

    public Notice addNotice(
            Notice notice,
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

        notice.setOwner(owner);
        notice.setProperty(property);

        return noticeRepository.save(notice);
    }

    // =====================================================
    // GET NOTICES BY OWNER
    // =====================================================

    public List<Notice> getNoticesByOwner(
            Long ownerId) {

        return noticeRepository
                .findByOwnerId(ownerId);
    }

    // =====================================================
    // GET NOTICES BY PROPERTY
    // =====================================================

    public List<Notice> getNoticesByProperty(
            Long ownerId,
            Long propertyId) {

        return noticeRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    // =====================================================
    // GET NOTICES BY TENANT
    // =====================================================

    public List<Notice> getNoticesByTenant(
            Long tenantId) {

        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tenant not found"
                        ));

        // Tenant has not joined any PG
        if (tenant.getProperty() == null) {
            return List.of();
        }

        Property property = tenant.getProperty();

        // Property has no owner
        if (property.getOwner() == null) {
            return List.of();
        }

        Long ownerId = property.getOwner().getId();

        Long propertyId = property.getId();

        return noticeRepository
                .findByOwnerIdAndPropertyId(
                        ownerId,
                        propertyId
                );
    }

    // =====================================================
    // GET NOTICE BY ID
    // =====================================================

    public Notice getNoticeById(Long id) {

        return noticeRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Notice not found"
                        ));
    }

    // =====================================================
    // UPDATE NOTICE
    // =====================================================

    public Notice updateNotice(
            Long id,
            Notice updatedNotice) {

        Notice notice = getNoticeById(id);

        notice.setTitle(
                updatedNotice.getTitle()
        );

        notice.setDescription(
                updatedNotice.getDescription()
        );

        notice.setType(
                updatedNotice.getType()
        );

        notice.setNoticeDate(
                updatedNotice.getNoticeDate()
        );

        notice.setFoodSchedule(
                updatedNotice.getFoodSchedule()
        );

        return noticeRepository.save(notice);
    }

    // =====================================================
    // DELETE NOTICE
    // =====================================================

    public void deleteNotice(Long id) {

        if (!noticeRepository.existsById(id)) {

            throw new RuntimeException(
                    "Notice not found"
            );
        }

        noticeRepository.deleteById(id);
    }
}