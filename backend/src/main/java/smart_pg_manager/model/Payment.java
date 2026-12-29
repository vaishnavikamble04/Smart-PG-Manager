package smart_pg_manager.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "payments")
@Data
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;

    private LocalDate paymentDate;

    private String rentPeriod;

    private LocalDate rentStartDate;

    private LocalDate rentEndDate;

    private LocalDate nextPaymentDate;

    private String status;

    /*
     * Rent reminder tracking.
     *
     * NONE
     * THREE_DAYS
     * ONE_DAY
     * DUE_TODAY
     * OVERDUE
     */
    private String lastReminderType = "NONE";

    /*
     * Date on which the last reminder was sent.
     */
    private LocalDate lastReminderDate;

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;
}