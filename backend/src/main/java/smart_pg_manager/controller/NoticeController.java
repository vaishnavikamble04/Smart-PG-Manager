package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Notice;
import smart_pg_manager.service.NoticeService;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
@CrossOrigin(origins = "*")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(
            NoticeService noticeService) {

        this.noticeService = noticeService;
    }

    // =====================================================
    // OWNER - ADD NOTICE
    // =====================================================

    @PostMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<Notice> addNotice(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody Notice notice) {

        return ResponseEntity.ok(
                noticeService.addNotice(
                        notice,
                        ownerId,
                        propertyId
                )
        );
    }

    // =====================================================
    // OWNER - GET ALL NOTICES
    // =====================================================

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Notice>> getNoticesByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                noticeService.getNoticesByOwner(ownerId)
        );
    }

    // =====================================================
    // OWNER - GET PROPERTY NOTICES
    // =====================================================

    @GetMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<List<Notice>> getNoticesByProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                noticeService.getNoticesByProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    // =====================================================
    // TENANT - GET NOTICES
    // =====================================================

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Notice>> getNoticesByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                noticeService.getNoticesByTenant(
                        tenantId
                )
        );
    }

    // =====================================================
    // GET NOTICE BY ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<Notice> getNotice(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                noticeService.getNoticeById(id)
        );
    }

    // =====================================================
    // UPDATE NOTICE
    // =====================================================

    @PutMapping("/{id}")
    public ResponseEntity<Notice> updateNotice(
            @PathVariable Long id,
            @RequestBody Notice notice) {

        return ResponseEntity.ok(
                noticeService.updateNotice(
                        id,
                        notice
                )
        );
    }

    // =====================================================
    // DELETE NOTICE
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotice(
            @PathVariable Long id) {

        noticeService.deleteNotice(id);

        return ResponseEntity.ok(
                "Notice deleted successfully"
        );
    }
}