package smart_pg_manager.controller;

import smart_pg_manager.model.Report;
import smart_pg_manager.service.ReportService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /* =========================
       CREATE REPORT
    ========================= */

    @PostMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<Report> createReport(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId,
            @RequestBody Report report) {

        return ResponseEntity.ok(
                reportService.createReport(
                        report,
                        ownerId,
                        propertyId
                )
        );
    }

    /* =========================
       GET REPORTS BY OWNER
    ========================= */

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Report>> getReportsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                reportService.getReportsByOwner(ownerId)
        );
    }

    /* =========================
       GET REPORTS BY PROPERTY
    ========================= */

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<Report>> getReportsByProperty(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reportService.getReportsByProperty(propertyId)
        );
    }

    /* =========================
       GET REPORTS BY OWNER
       AND PROPERTY
    ========================= */

    @GetMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<List<Report>>
    getReportsByOwnerAndProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reportService.getReportsByOwnerAndProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    /* =========================
       GET SINGLE REPORT
    ========================= */

    @GetMapping("/{id}")
    public ResponseEntity<Report> getReport(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reportService.getReportById(id)
        );
    }

    /* =========================
       AUTOMATIC ANALYTICS
    ========================= */

    @GetMapping(
            "/analytics/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<Map<String, Object>>
    generateAnalytics(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reportService.generateAnalytics(
                        ownerId,
                        propertyId
                )
        );
    }

    /* =====================================================
       DOWNLOAD PDF REPORT
       ===================================================== */

    @GetMapping(
            "/pdf/owner/{ownerId}/property/{propertyId}"
    )
    public ResponseEntity<byte[]> downloadPdfReport(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        byte[] pdf =
                reportService.generatePdfReport(
                        ownerId,
                        propertyId
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=smart-pg-report.pdf"
                )
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .body(pdf);
    }

    /* =========================
       DELETE REPORT
    ========================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReport(
            @PathVariable Long id) {

        reportService.deleteReport(id);

        return ResponseEntity.ok(
                "Report deleted successfully"
        );
    }
}