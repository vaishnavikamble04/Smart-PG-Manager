package smart_pg_manager.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import smart_pg_manager.model.Payment;
import smart_pg_manager.model.Tenant;

import smart_pg_manager.repository.PaymentRepository;
import smart_pg_manager.repository.TenantRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TenantRepository tenantRepository;
    private final JavaMailSender mailSender;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public PaymentService(
            PaymentRepository paymentRepository,
            TenantRepository tenantRepository,
            JavaMailSender mailSender) {

        this.paymentRepository = paymentRepository;
        this.tenantRepository = tenantRepository;
        this.mailSender = mailSender;
    }

    // =====================================================
    // ADD PAYMENT FOR TENANT
    // =====================================================

    public Payment addPayment(
            Payment payment,
            Long tenantId) {

        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Tenant not found"
                        )
                );

        payment.setTenant(tenant);

        /*
         * If rent end date is supplied,
         * automatically calculate next payment date.
         */
        if (payment.getRentEndDate() != null) {

            payment.setNextPaymentDate(
                    payment.getRentEndDate().plusDays(1)
            );
        }

        /*
         * New payment starts a new reminder cycle.
         */
        payment.setLastReminderType("NONE");
        payment.setLastReminderDate(null);

        return paymentRepository.save(payment);
    }

    // =====================================================
    // CREATE FIRST RENT RECORD FOR NEW TENANT
    // =====================================================

    public Payment createFirstRentPayment(
            Tenant tenant,
            LocalDate joiningDate,
            int rentMonths) {

        if (tenant == null) {
            throw new RuntimeException(
                    "Tenant not found"
            );
        }

        if (joiningDate == null) {
            joiningDate = LocalDate.now();
        }

        /*
         * Prevent invalid rent duration.
         */
        if (rentMonths != 1 &&
                rentMonths != 3 &&
                rentMonths != 6 &&
                rentMonths != 12) {

            rentMonths = 1;
        }

        /*
         * First rent due date.
         *
         * Example:
         *
         * Joining = 14 Sep
         * 1 month = 14 Oct
         */
        LocalDate firstDueDate =
                joiningDate.plusMonths(rentMonths);

        Payment firstPayment =
                new Payment();

        firstPayment.setTenant(tenant);

        /*
         * This is a rent schedule,
         * not a payment that has already been made.
         */
        firstPayment.setAmount(
                getTenantRent(tenant)
        );

        firstPayment.setPaymentDate(null);

        firstPayment.setRentStartDate(
                joiningDate
        );

        firstPayment.setRentEndDate(
                firstDueDate
        );

        firstPayment.setNextPaymentDate(
                firstDueDate
        );

        firstPayment.setRentPeriod(
                rentMonths + " Month"
        );

        firstPayment.setStatus(
                "DUE"
        );

        firstPayment.setLastReminderType(
                "NONE"
        );

        firstPayment.setLastReminderDate(
                null
        );

        Payment savedPayment =
                paymentRepository.save(firstPayment);

        /*
         * Send immediate joining-day email.
         */
        sendJoiningEmail(
                tenant,
                savedPayment,
                rentMonths
        );

        return savedPayment;
    }

    // =====================================================
    // GET TENANT RENT
    // =====================================================

    private Double getTenantRent(Tenant tenant) {

        /*
         * Your current Tenant model does not contain
         * a rent field.
         *
         * Therefore the initial rent amount is kept
         * as null until the owner records the payment.
         *
         * This avoids inventing a rent amount.
         */
        return null;
    }

    // =====================================================
    // JOINING DAY EMAIL
    // =====================================================

    private void sendJoiningEmail(
            Tenant tenant,
            Payment payment,
            int rentMonths) {

        if (tenant.getEmail() == null ||
                tenant.getEmail()
                        .trim()
                        .isEmpty()) {

            return;
        }

        String tenantName =
                tenant.getName() != null
                        ? tenant.getName()
                        : "Tenant";

        String dueDate =
                payment.getNextPaymentDate()
                        .format(dateFormatter);

        String message =
                "Dear " + tenantName + ",\n\n"
                + "Welcome to your PG!\n\n"
                + "Your PG joining has been successfully "
                + "completed and your rent cycle has started "
                + "from today.\n\n"
                + "Rent Cycle: "
                + rentMonths
                + " Month"
                + (rentMonths > 1 ? "s" : "")
                + "\n"
                + "Rent Start Date: "
                + payment.getRentStartDate()
                        .format(dateFormatter)
                + "\n"
                + "First Rent Due Date: "
                + dueDate
                + "\n\n"
                + "You will receive automatic email reminders "
                + "before your rent payment is due.\n\n"
                + "Reminder schedule:\n"
                + "• 3 days before the due date\n"
                + "• 1 day before the due date\n"
                + "• On the due date\n"
                + "• Overdue notification after the due date\n\n"
                + "Thank you for choosing the PG.\n\n"
                + "Smart PG Manager";

        sendEmail(
                tenant.getEmail(),
                "Welcome to Your PG - Rent Cycle Started",
                message
        );
    }

    // =====================================================
    // GET ALL PAYMENTS
    // =====================================================

    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }

    // =====================================================
    // GET PAYMENTS BY TENANT
    // =====================================================

    public List<Payment> getPaymentsByTenant(
            Long tenantId) {

        return paymentRepository
                .findByTenantId(tenantId);
    }

    // =====================================================
    // GET PAYMENT BY ID
    // =====================================================

    public Payment getPaymentById(Long id) {

        return paymentRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Payment not found"
                        )
                );
    }

    // =====================================================
    // UPDATE PAYMENT
    // =====================================================

    public Payment updatePayment(
            Long id,
            Payment payment) {

        Payment existing =
                getPaymentById(id);

        existing.setAmount(
                payment.getAmount()
        );

        existing.setPaymentDate(
                payment.getPaymentDate()
        );

        existing.setRentStartDate(
                payment.getRentStartDate()
        );

        existing.setRentEndDate(
                payment.getRentEndDate()
        );

        /*
         * Calculate next payment date.
         */
        if (payment.getRentEndDate() != null) {

            existing.setNextPaymentDate(
                    payment.getRentEndDate()
                            .plusDays(1)
            );

        } else {

            existing.setNextPaymentDate(null);
        }

        existing.setStatus(
                payment.getStatus()
        );

        /*
         * Reset reminder tracking when
         * the payment cycle is updated.
         */
        existing.setLastReminderType(
                "NONE"
        );

        existing.setLastReminderDate(
                null
        );

        return paymentRepository.save(existing);
    }

    // =====================================================
    // UPCOMING RENT PAYMENTS
    // =====================================================

    public List<Payment> getUpcomingRentPayments() {

        LocalDate today =
                LocalDate.now();

        LocalDate nextWeek =
                today.plusDays(7);

        return paymentRepository
                .findAll()
                .stream()
                .filter(payment ->
                        payment.getNextPaymentDate()
                                != null
                )
                .filter(payment ->

                        !payment.getNextPaymentDate()
                                .isBefore(today)

                        &&

                        !payment.getNextPaymentDate()
                                .isAfter(nextWeek)

                )
                .toList();
    }

    // =====================================================
    // OVERDUE RENT PAYMENTS
    // =====================================================

    public List<Payment> getOverdueRentPayments() {

        LocalDate today =
                LocalDate.now();

        return paymentRepository
                .findAll()
                .stream()
                .filter(payment ->
                        payment.getNextPaymentDate()
                                != null
                )
                .filter(payment ->

                        payment.getNextPaymentDate()
                                .isBefore(today)

                )
                .toList();
    }

    // =====================================================
    // AUTOMATIC RENT REMINDERS
    // =====================================================

    /*
     * Runs every day at 9:00 AM.
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void sendAutomaticRentReminders() {

        LocalDate today =
                LocalDate.now();

        List<Payment> payments =
                paymentRepository.findAll();

        for (Payment payment : payments) {

            try {

                /*
                 * No due date.
                 */
                if (payment.getNextPaymentDate()
                        == null) {

                    continue;
                }

                Tenant tenant =
                        payment.getTenant();

                if (tenant == null) {
                    continue;
                }

                if (tenant.getEmail() == null ||
                        tenant.getEmail()
                                .trim()
                                .isEmpty()) {

                    continue;
                }

                LocalDate dueDate =
                        payment.getNextPaymentDate();

                long daysUntilDue =
                        ChronoUnit.DAYS.between(
                                today,
                                dueDate
                        );

                // -----------------------------------------
                // 3 DAYS BEFORE
                // -----------------------------------------

                if (daysUntilDue == 3) {

                    sendReminderIfNotAlreadySent(
                            payment,
                            tenant,
                            "THREE_DAYS",
                            "Rent Payment Due in 3 Days"
                    );
                }

                // -----------------------------------------
                // 1 DAY BEFORE
                // -----------------------------------------

                else if (daysUntilDue == 1) {

                    sendReminderIfNotAlreadySent(
                            payment,
                            tenant,
                            "ONE_DAY",
                            "Rent Payment Due Tomorrow"
                    );
                }

                // -----------------------------------------
                // DUE TODAY
                // -----------------------------------------

                else if (daysUntilDue == 0) {

                    sendReminderIfNotAlreadySent(
                            payment,
                            tenant,
                            "DUE_TODAY",
                            "Rent Payment Due Today"
                    );
                }

                // -----------------------------------------
                // OVERDUE
                // -----------------------------------------

                else if (daysUntilDue < 0) {

                    sendOverdueEmailIfRequired(
                            payment,
                            tenant
                    );
                }

            } catch (Exception e) {

                System.out.println(
                        "Rent reminder failed for Payment ID "
                                + payment.getId()
                                + ": "
                                + e.getMessage()
                );
            }
        }
    }

    // =====================================================
    // NORMAL REMINDER EMAIL
    // =====================================================

    private void sendReminderIfNotAlreadySent(
            Payment payment,
            Tenant tenant,
            String reminderType,
            String subject) {

        /*
         * Prevent duplicate email on same day.
         */
        if (reminderType.equals(
                payment.getLastReminderType())
                &&
                payment.getLastReminderDate() != null
                &&
                payment.getLastReminderDate()
                        .equals(LocalDate.now())) {

            return;
        }

        String tenantName =
                tenant.getName() != null
                        ? tenant.getName()
                        : "Tenant";

        String amount =
                payment.getAmount() != null
                        ? "₹" + payment.getAmount()
                        : "your rent";

        String dueDate =
                payment.getNextPaymentDate()
                        .format(dateFormatter);

        String message;

        // -----------------------------------------
        // 3 DAYS BEFORE
        // -----------------------------------------

        if ("THREE_DAYS".equals(
                reminderType)) {

            message =
                    "Dear " + tenantName + ",\n\n"
                    + "This is a rent payment reminder "
                    + "from Smart PG Manager.\n\n"
                    + "Your rent of "
                    + amount
                    + " is due in 3 days.\n\n"
                    + "Rent Due Date: "
                    + dueDate
                    + "\n\n"
                    + "Please make your rent payment "
                    + "on time.\n\n"
                    + "Thank you,\n"
                    + "Smart PG Manager";
        }

        // -----------------------------------------
        // 1 DAY BEFORE
        // -----------------------------------------

        else if ("ONE_DAY".equals(
                reminderType)) {

            message =
                    "Dear " + tenantName + ",\n\n"
                    + "Your PG rent payment is due "
                    + "tomorrow.\n\n"
                    + "Rent Amount: "
                    + amount
                    + "\n"
                    + "Due Date: "
                    + dueDate
                    + "\n\n"
                    + "Please make your payment "
                    + "on time.\n\n"
                    + "Thank you,\n"
                    + "Smart PG Manager";
        }

        // -----------------------------------------
        // DUE TODAY
        // -----------------------------------------

        else {

            message =
                    "Dear " + tenantName + ",\n\n"
                    + "Your PG rent payment is due today.\n\n"
                    + "Rent Amount: "
                    + amount
                    + "\n"
                    + "Due Date: "
                    + dueDate
                    + "\n\n"
                    + "Please make your rent payment today.\n\n"
                    + "Thank you,\n"
                    + "Smart PG Manager";
        }

        sendEmail(
                tenant.getEmail(),
                subject,
                message
        );

        payment.setLastReminderType(
                reminderType
        );

        payment.setLastReminderDate(
                LocalDate.now()
        );

        paymentRepository.save(payment);
    }

    // =====================================================
    // OVERDUE EMAIL
    // =====================================================

    private void sendOverdueEmailIfRequired(
            Payment payment,
            Tenant tenant) {

        /*
         * One overdue email per day.
         */
        if ("OVERDUE".equals(
                payment.getLastReminderType())
                &&
                payment.getLastReminderDate() != null
                &&
                payment.getLastReminderDate()
                        .equals(LocalDate.now())) {

            return;
        }

        String tenantName =
                tenant.getName() != null
                        ? tenant.getName()
                        : "Tenant";

        String amount =
                payment.getAmount() != null
                        ? "₹" + payment.getAmount()
                        : "your rent";

        String dueDate =
                payment.getNextPaymentDate()
                        .format(dateFormatter);

        String message =
                "Dear " + tenantName + ",\n\n"
                + "Your PG rent payment is overdue.\n\n"
                + "Rent Amount: "
                + amount
                + "\n"
                + "Due Date: "
                + dueDate
                + "\n\n"
                + "Please make your rent payment "
                + "as soon as possible.\n\n"
                + "If you have already made the payment, "
                + "please ignore this reminder.\n\n"
                + "Thank you,\n"
                + "Smart PG Manager";

        sendEmail(
                tenant.getEmail(),
                "Rent Payment Overdue",
                message
        );

        payment.setLastReminderType(
                "OVERDUE"
        );

        payment.setLastReminderDate(
                LocalDate.now()
        );

        paymentRepository.save(payment);
    }

    // =====================================================
    // SEND EMAIL
    // =====================================================

    private void sendEmail(
            String to,
            String subject,
            String message) {

        SimpleMailMessage mail =
                new SimpleMailMessage();

        mail.setTo(to);

        mail.setSubject(subject);

        mail.setText(message);

        mailSender.send(mail);

        System.out.println(
                "Email sent successfully to: "
                        + to
        );
    }

    // =====================================================
    // DELETE PAYMENT
    // =====================================================

    public void deletePayment(Long id) {

        if (!paymentRepository.existsById(id)) {

            throw new RuntimeException(
                    "Payment not found"
            );
        }

        paymentRepository.deleteById(id);
    }
}