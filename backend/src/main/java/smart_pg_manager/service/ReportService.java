package smart_pg_manager.service;

import smart_pg_manager.model.Report;
import smart_pg_manager.repository.ReportRepository;
import smart_pg_manager.repository.TenantRepository;
import smart_pg_manager.repository.RoomRepository;
import smart_pg_manager.repository.PaymentRepository;
import smart_pg_manager.repository.ExpenseRepository;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final TenantRepository tenantRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;

    public ReportService(
            ReportRepository reportRepository,
            TenantRepository tenantRepository,
            RoomRepository roomRepository,
            PaymentRepository paymentRepository,
            ExpenseRepository expenseRepository) {

        this.reportRepository = reportRepository;
        this.tenantRepository = tenantRepository;
        this.roomRepository = roomRepository;
        this.paymentRepository = paymentRepository;
        this.expenseRepository = expenseRepository;
    }

    /* =========================
       CREATE REPORT
    ========================= */

    public Report createReport(
            Report report,
            Long ownerId,
            Long propertyId) {

        report.setOwnerId(ownerId);
        report.setPropertyId(propertyId);

        if (report.getReportDate() == null) {
            report.setReportDate(LocalDate.now());
        }

        return reportRepository.save(report);
    }

    /* =========================
       GET REPORTS BY OWNER
    ========================= */

    public List<Report> getReportsByOwner(Long ownerId) {

        return reportRepository.findByOwnerId(ownerId);
    }

    /* =========================
       GET REPORTS BY PROPERTY
    ========================= */

    public List<Report> getReportsByProperty(Long propertyId) {

        return reportRepository.findByPropertyId(propertyId);
    }

    /* =========================
       GET REPORTS BY OWNER
       AND PROPERTY
    ========================= */

    public List<Report> getReportsByOwnerAndProperty(
            Long ownerId,
            Long propertyId) {

        return reportRepository.findByOwnerIdAndPropertyId(
                ownerId,
                propertyId
        );
    }

    /* =========================
       GET SINGLE REPORT
    ========================= */

    public Report getReportById(Long id) {

        return reportRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Report not found with id: " + id
                        )
                );
    }

    /* =========================
       DELETE REPORT
    ========================= */

    public void deleteReport(Long id) {

        Report report = getReportById(id);

        reportRepository.delete(report);
    }

    /* =========================
       AUTOMATIC ANALYTICS
    ========================= */

    public Map<String, Object> generateAnalytics(
            Long ownerId,
            Long propertyId) {

        Map<String, Object> analytics =
                new HashMap<>();

        /* =========================
           TENANTS
        ========================= */

        long totalTenants =
                tenantRepository
                        .findByPropertyId(propertyId)
                        .size();

        /* =========================
           ROOMS
        ========================= */

        long totalRooms =
                roomRepository
                        .findByPropertyId(propertyId)
                        .size();

        /* =========================
           BEDS
        ========================= */

        long totalBeds = 0;

        long availableBeds = 0;

        var rooms =
                roomRepository
                        .findByPropertyId(propertyId);

        for (var room : rooms) {

            if (room.getTotalBeds() != null) {

                totalBeds +=
                        room.getTotalBeds();
            }

            if (room.getAvailableBeds() != null) {

                availableBeds +=
                        room.getAvailableBeds();
            }
        }

        long occupiedBeds =
                totalBeds - availableBeds;

        /* =========================
           OCCUPANCY
        ========================= */

        double occupancyPercentage = 0;

        if (totalBeds > 0) {

            occupancyPercentage =
                    ((double) occupiedBeds / totalBeds) * 100;
        }

        /* =========================
           PAYMENTS
        ========================= */

        double totalPayments = 0;

        var payments =
                paymentRepository
                        .findByTenantPropertyId(propertyId);

        for (var payment : payments) {

            if (payment.getAmount() != null) {

                totalPayments +=
                        payment.getAmount();
            }
        }

        /* =========================
           EXPENSES
        ========================= */

        double totalExpenses = 0;

        var expenses =
                expenseRepository
                        .findByPropertyId(propertyId);

        for (var expense : expenses) {

            if (expense.getAmount() != null) {

                totalExpenses +=
                        expense.getAmount();
            }
        }

        /* =========================
           NET INCOME
        ========================= */

        double netIncome =
                totalPayments - totalExpenses;

        /* =========================
           PUT RESULTS
        ========================= */

        analytics.put(
                "totalTenants",
                totalTenants
        );

        analytics.put(
                "totalRooms",
                totalRooms
        );

        analytics.put(
                "totalBeds",
                totalBeds
        );

        analytics.put(
                "occupiedBeds",
                occupiedBeds
        );

        analytics.put(
                "availableBeds",
                availableBeds
        );

        analytics.put(
                "occupancyPercentage",
                Math.round(
                        occupancyPercentage * 100.0
                ) / 100.0
        );

        analytics.put(
                "totalPayments",
                totalPayments
        );

        analytics.put(
                "totalExpenses",
                totalExpenses
        );

        analytics.put(
                "netIncome",
                netIncome
        );

        return analytics;
    }

    /* =====================================================
       GENERATE PDF REPORT
       ===================================================== */

    public byte[] generatePdfReport(
            Long ownerId,
            Long propertyId) {

        try {

            /*
             * Get the exact same analytics
             * used by reports.html
             */

            Map<String, Object> analytics =
                    generateAnalytics(
                            ownerId,
                            propertyId
                    );

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    outputStream
            );

            document.open();

            /* =========================
               FONTS
            ========================= */

            Font titleFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            20
                    );

            Font headingFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            14
                    );

            Font normalFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA,
                            11
                    );

            /* =========================
               TITLE
            ========================= */

            Paragraph title =
                    new Paragraph(
                            "SMART PG MANAGER",
                            titleFont
                    );

            title.setAlignment(
                    Paragraph.ALIGN_CENTER
            );

            document.add(title);

            Paragraph subtitle =
                    new Paragraph(
                            "Property Report & Analytics",
                            headingFont
                    );

            subtitle.setAlignment(
                    Paragraph.ALIGN_CENTER
            );

            document.add(subtitle);

            document.add(
                    new Paragraph(
                            "Generated On: "
                                    + LocalDate.now(),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            /* =========================
               PROPERTY / TENANT SUMMARY
            ========================= */

            document.add(
                    new Paragraph(
                            "PROPERTY SUMMARY",
                            headingFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Total Tenants: "
                                    + analytics.get("totalTenants"),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Total Rooms: "
                                    + analytics.get("totalRooms"),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Total Beds: "
                                    + analytics.get("totalBeds"),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Occupied Beds: "
                                    + analytics.get("occupiedBeds"),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Available Beds: "
                                    + analytics.get("availableBeds"),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Occupancy Rate: "
                                    + analytics.get(
                                            "occupancyPercentage"
                                    )
                                    + "%",
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            /* =========================
               FINANCIAL SUMMARY
            ========================= */

            document.add(
                    new Paragraph(
                            "FINANCIAL SUMMARY",
                            headingFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Total Payments: ₹"
                                    + analytics.get(
                                            "totalPayments"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Total Expenses: ₹"
                                    + analytics.get(
                                            "totalExpenses"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Net Income: ₹"
                                    + analytics.get(
                                            "netIncome"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            /* =========================
               TENANT SUMMARY
            ========================= */

            document.add(
                    new Paragraph(
                            "TENANT SUMMARY",
                            headingFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Number of Tenants: "
                                    + analytics.get(
                                            "totalTenants"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Occupied Beds: "
                                    + analytics.get(
                                            "occupiedBeds"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Available Beds: "
                                    + analytics.get(
                                            "availableBeds"
                                    ),
                            normalFont
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            /* =========================
               FOOTER INFORMATION
            ========================= */

            document.add(
                    new Paragraph(
                            "This report was automatically generated "
                                    + "by Smart PG Manager.",
                            normalFont
                    )
            );

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate PDF report",
                    e
            );
        }
    }
}