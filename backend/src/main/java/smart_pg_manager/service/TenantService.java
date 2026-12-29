package smart_pg_manager.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import smart_pg_manager.model.Payment;
import smart_pg_manager.model.Property;
import smart_pg_manager.model.Room;
import smart_pg_manager.model.Tenant;
import smart_pg_manager.repository.PaymentRepository;
import smart_pg_manager.repository.PropertyRepository;
import smart_pg_manager.repository.RoomRepository;
import smart_pg_manager.repository.TenantRepository;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final JavaMailSender mailSender;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public TenantService(
            TenantRepository tenantRepository,
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            PaymentRepository paymentRepository,
            JavaMailSender mailSender) {

        this.tenantRepository = tenantRepository;
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.paymentRepository = paymentRepository;
        this.mailSender = mailSender;
    }


    // =========================================================
    // REGISTER TENANT
    // =========================================================

    public Tenant registerTenant(Tenant tenant) {

        if (tenantRepository.existsByEmail(tenant.getEmail())) {
            throw new RuntimeException("Tenant email already exists");
        }

        tenant.setPoliceVerified(false);
        tenant.setJoinRequestStatus("NONE");
        tenant.setLeavingDate(null);
        tenant.setLeavingReason(null);
        tenant.setRoom(null);
        tenant.setProperty(null);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // TENANT LOGIN
    // =========================================================

    public Tenant loginTenant(String email, String password) {

        Tenant tenant = tenantRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        if (!tenant.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        return tenant;
    }


    // =========================================================
    // ADD TENANT
    // =========================================================

    public Tenant addTenant(
            Tenant tenant,
            Long propertyId,
            Long roomId) {

        if (tenantRepository.existsByEmail(tenant.getEmail())) {
            throw new RuntimeException("Tenant email already exists");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (room.getAvailableBeds() == null ||
                room.getAvailableBeds() <= 0) {

            throw new RuntimeException("No available bed in this room");
        }

        tenant.setProperty(property);
        tenant.setRoom(room);
        tenant.setJoinRequestStatus("APPROVED");
        tenant.setPoliceVerified(false);

        room.setAvailableBeds(
                room.getAvailableBeds() - 1
        );

        roomRepository.save(room);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // TENANT REQUEST TO JOIN PG
    // =========================================================

    public Tenant requestToJoin(
            Long tenantId,
            Long propertyId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if ("APPROVED".equalsIgnoreCase(
                tenant.getJoinRequestStatus())) {

            throw new RuntimeException(
                    "Tenant is already assigned to a PG");
        }

        if ("WAITING_FOR_BED".equalsIgnoreCase(
                tenant.getJoinRequestStatus())) {

            throw new RuntimeException(
                    "Tenant is already waiting for a bed");
        }

        tenant.setProperty(property);
        tenant.setRoom(null);
        tenant.setJoinRequestStatus("PENDING");

        tenant.setOtp(null);
        tenant.setOtpExpiry(null);
        tenant.setPendingRoomId(null);

        tenant.setLeavingDate(null);
        tenant.setLeavingReason(null);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // GET JOIN REQUESTS
    // =========================================================

    public List<Tenant> getJoinRequests(Long ownerId) {

        /*
         * Pending join requests normally have:
         *
         * joinRequestStatus = PENDING
         * leavingDate = NULL
         *
         * Therefore we should NOT use leavingDate in this query.
         *
         * This also allows previously stored pending requests
         * to appear in the owner's request list.
         */

        return tenantRepository
                .findByPropertyOwnerIdAndJoinRequestStatus(
                        ownerId,
                        "PENDING"
                );
    }


    // =========================================================
    // SEND APPROVAL OTP
    // =========================================================

    public Tenant sendApprovalOtp(
            Long tenantId,
            Long roomId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!"PENDING".equalsIgnoreCase(
                tenant.getJoinRequestStatus())) {

            throw new RuntimeException(
                    "Tenant does not have a pending join request");
        }

        /*
         * If no bed is currently available,
         * check whether an existing tenant is leaving.
         */

        if (room.getAvailableBeds() == null ||
                room.getAvailableBeds() <= 0) {

            boolean upcomingLeavingTenant =
                    hasUpcomingLeavingTenant(roomId);

            if (upcomingLeavingTenant) {

                tenant.setJoinRequestStatus("WAITING_FOR_BED");
                tenant.setPendingRoomId(roomId);

                return tenantRepository.save(tenant);
            }

            throw new RuntimeException(
                    "No available bed in this room");
        }

        /*
         * Generate 6 digit OTP.
         */

        String otp = String.format(
                "%06d",
                new Random().nextInt(1000000)
        );

        tenant.setOtp(otp);

        tenant.setOtpExpiry(
                LocalDateTime.now().plusMinutes(10)
        );

        tenant.setPendingRoomId(roomId);
        tenant.setJoinRequestStatus("WAITING_FOR_OTP");

        Tenant savedTenant =
                tenantRepository.save(tenant);

        sendApprovalOtpEmail(
                tenant.getEmail(),
                tenant.getName(),
                otp
        );

        return savedTenant;
    }


    // =========================================================
    // VERIFY APPROVAL OTP
    // =========================================================

    public Tenant verifyApprovalOtp(
            Long tenantId,
            String otp) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        if (!"WAITING_FOR_OTP".equalsIgnoreCase(
                tenant.getJoinRequestStatus())) {

            throw new RuntimeException(
                    "Tenant is not waiting for OTP verification");
        }

        if (tenant.getOtp() == null ||
                !tenant.getOtp().equals(otp)) {

            throw new RuntimeException("Invalid OTP");
        }

        if (tenant.getOtpExpiry() == null ||
                LocalDateTime.now().isAfter(
                        tenant.getOtpExpiry())) {

            throw new RuntimeException("OTP has expired");
        }

        if (tenant.getPendingRoomId() == null) {

            throw new RuntimeException(
                    "Room allocation not found");
        }

        Room room = roomRepository.findById(
                tenant.getPendingRoomId()
        ).orElseThrow(() ->
                new RuntimeException("Room not found"));

        if (room.getAvailableBeds() == null ||
                room.getAvailableBeds() <= 0) {

            throw new RuntimeException(
                    "No available bed in this room");
        }

        tenant.setRoom(room);
        tenant.setJoinRequestStatus("APPROVED");

        tenant.setOtp(null);
        tenant.setOtpExpiry(null);
        tenant.setPendingRoomId(null);

        room.setAvailableBeds(
                room.getAvailableBeds() - 1
        );

        roomRepository.save(room);

        Tenant savedTenant =
                tenantRepository.save(tenant);

        /*
         * Create first rent information.
         */

        prepareRentInformation(savedTenant);

        return savedTenant;
    }


    // =========================================================
    // REJECT JOIN REQUEST
    // =========================================================

    public Tenant rejectJoinRequest(Long tenantId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        tenant.setProperty(null);
        tenant.setRoom(null);

        tenant.setJoinRequestStatus("NONE");

        tenant.setOtp(null);
        tenant.setOtpExpiry(null);
        tenant.setPendingRoomId(null);

        tenant.setLeavingDate(null);
        tenant.setLeavingReason(null);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // SET LEAVING DATE
    // =========================================================

    public Tenant setLeavingDate(
            Long tenantId,
            LocalDate leavingDate,
            String leavingReason) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        if (leavingDate == null) {
            throw new RuntimeException("Leaving date is required");
        }

        if (tenant.getRoom() == null) {
            throw new RuntimeException(
                    "Tenant is not assigned to a room");
        }

        tenant.setLeavingDate(leavingDate);
        tenant.setLeavingReason(leavingReason);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // CLEAR LEAVING DATE
    // =========================================================

    public Tenant clearLeavingDate(Long tenantId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        tenant.setLeavingDate(null);
        tenant.setLeavingReason(null);

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // GET UPCOMING VACANCIES
    // =========================================================

    public List<Tenant> getUpcomingVacancies(Long ownerId) {

        return tenantRepository
                .findByPropertyOwnerIdAndLeavingDateGreaterThanEqualOrderByLeavingDateAsc(
                        ownerId,
                        LocalDate.now()
                );
    }


    // =========================================================
    // AUTOMATICALLY PROCESS LEAVING TENANTS
    // =========================================================

    @Scheduled(cron = "0 5 0 * * *")
    public void processLeavingTenants() {

        LocalDate today = LocalDate.now();

        /*
         * Get all tenants and check which approved tenants
         * have reached their leaving date.
         */

        List<Tenant> allTenants =
                tenantRepository.findAll();

        for (Tenant oldTenant : allTenants) {

            if (!"APPROVED".equalsIgnoreCase(
                    oldTenant.getJoinRequestStatus())) {

                continue;
            }

            if (oldTenant.getLeavingDate() == null) {
                continue;
            }

            if (oldTenant.getLeavingDate().isAfter(today)) {
                continue;
            }

            if (oldTenant.getRoom() == null) {
                continue;
            }

            Long roomId =
                    oldTenant.getRoom().getId();

            Room room =
                    oldTenant.getRoom();

            /*
             * Find a tenant who is already waiting for
             * this particular room.
             */

            Tenant replacement =
                    findReplacementTenant(roomId);

            /*
             * Delete old tenant's payments first.
             */

            List<Payment> oldPayments =
                    paymentRepository.findByTenantId(
                            oldTenant.getId()
                    );

            if (oldPayments != null &&
                    !oldPayments.isEmpty()) {

                paymentRepository.deleteAll(oldPayments);
            }

            /*
             * Delete the old tenant.
             */

            tenantRepository.delete(oldTenant);

            /*
             * If replacement exists, directly assign
             * the room to the replacement.
             */

            if (replacement != null) {

                assignReplacementTenant(
                        replacement,
                        room
                );

            } else {

                /*
                 * No replacement.
                 * Release the occupied bed.
                 */

                if (room.getAvailableBeds() == null) {
                    room.setAvailableBeds(0);
                }

                room.setAvailableBeds(
                        room.getAvailableBeds() + 1
                );

                roomRepository.save(room);
            }
        }
    }


    // =========================================================
    // FIND UPCOMING LEAVING TENANT
    // =========================================================

    public Tenant findUpcomingLeavingTenant(
            Long roomId) {

        List<Tenant> tenants =
                tenantRepository.findAll();

        LocalDate today =
                LocalDate.now();

        for (Tenant tenant : tenants) {

            if (tenant.getRoom() == null) {
                continue;
            }

            if (!tenant.getRoom().getId().equals(roomId)) {
                continue;
            }

            if (!"APPROVED".equalsIgnoreCase(
                    tenant.getJoinRequestStatus())) {

                continue;
            }

            if (tenant.getLeavingDate() == null) {
                continue;
            }

            /*
             * Tenant is leaving today or in future.
             */

            if (!tenant.getLeavingDate().isBefore(today)) {
                return tenant;
            }
        }

        return null;
    }


    // =========================================================
    // CHECK UPCOMING LEAVING TENANT
    // =========================================================

    public boolean hasUpcomingLeavingTenant(
            Long roomId) {

        Tenant tenant =
                findUpcomingLeavingTenant(roomId);

        return tenant != null;
    }


    // =========================================================
    // FIND REPLACEMENT TENANT
    // =========================================================

    public Tenant findReplacementTenant(
            Long roomId) {

        List<Tenant> tenants =
                tenantRepository.findAll();

        for (Tenant tenant : tenants) {

            if (!"WAITING_FOR_BED".equalsIgnoreCase(
                    tenant.getJoinRequestStatus())) {

                continue;
            }

            if (tenant.getPendingRoomId() == null) {
                continue;
            }

            if (!tenant.getPendingRoomId().equals(roomId)) {
                continue;
            }

            return tenant;
        }

        return null;
    }


    // =========================================================
    // ASSIGN REPLACEMENT TENANT
    // =========================================================

    public Tenant assignReplacementTenant(
            Tenant replacement,
            Room room) {

        replacement.setRoom(room);

        replacement.setJoinRequestStatus(
                "APPROVED"
        );

        replacement.setPendingRoomId(null);
        replacement.setOtp(null);
        replacement.setOtpExpiry(null);

        /*
         * We do NOT decrease availableBeds here.
         *
         * The old tenant was occupying the bed and
         * the replacement immediately takes that same bed.
         */

        Tenant savedTenant =
                tenantRepository.save(replacement);

        /*
         * Create first rent information.
         */

        prepareRentInformation(savedTenant);

        return savedTenant;
    }


    // =========================================================
    // PREPARE RENT INFORMATION
    // =========================================================

    public Tenant prepareRentInformation(
            Tenant tenant) {

        if (tenant.getRoom() == null) {
            return tenant;
        }

        Double rent =
                tenant.getRoom().getRent();

        tenant.setRentAmount(rent);

        /*
         * Default rent duration is 1 month.
         */

        if (tenant.getRentDurationMonths() == null ||
                tenant.getRentDurationMonths() <= 0) {

            tenant.setRentDurationMonths(1);
        }

        LocalDate startDate =
                LocalDate.now();

        tenant.setRentStartDate(startDate);

        tenant.setLeavingDate(
                startDate.plusMonths(
                        tenant.getRentDurationMonths()
                )
        );

        Tenant savedTenant =
                tenantRepository.save(tenant);

        /*
         * Create first payment record.
         */

        Payment payment =
                new Payment();

        payment.setTenant(savedTenant);

        payment.setAmount(rent);

        payment.setPaymentDate(
                startDate
        );

        payment.setRentStartDate(
                startDate
        );

        payment.setRentEndDate(
                startDate
                        .plusMonths(
                                tenant.getRentDurationMonths()
                        )
                        .minusDays(1)
        );

        payment.setNextPaymentDate(
                startDate.plusMonths(
                        tenant.getRentDurationMonths()
                )
        );

        payment.setRentPeriod(
                startDate + " to " +
                payment.getRentEndDate()
        );

        payment.setStatus("PENDING");

        paymentRepository.save(payment);

        return savedTenant;
    }


    // =========================================================
    // GET ALL TENANTS
    // =========================================================

    public List<Tenant> getAllTenants() {

        return tenantRepository.findAll();
    }


    // =========================================================
    // GET TENANTS BY PROPERTY
    // =========================================================

    public List<Tenant> getTenantsByProperty(
            Long propertyId) {

        return tenantRepository
                .findByPropertyId(propertyId);
    }


    // =========================================================
    // GET SINGLE TENANT
    // =========================================================

    public Tenant getTenant(Long tenantId) {

        return tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tenant not found"));
    }


    // =========================================================
    // UPDATE TENANT
    // =========================================================

    public Tenant updateTenant(
            Long tenantId,
            Tenant updatedTenant) {

        Tenant tenant =
                tenantRepository.findById(tenantId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Tenant not found"));

        tenant.setName(
                updatedTenant.getName()
        );

        tenant.setPhone(
                updatedTenant.getPhone()
        );

        tenant.setAddress(
                updatedTenant.getAddress()
        );

        tenant.setIdProof(
                updatedTenant.getIdProof()
        );

        if (updatedTenant.getPoliceVerified() != null) {

            tenant.setPoliceVerified(
                    updatedTenant.getPoliceVerified()
            );
        }

        return tenantRepository.save(tenant);
    }


    // =========================================================
    // DELETE TENANT
    // =========================================================

    public void deleteTenant(Long tenantId) {

        Tenant tenant =
                tenantRepository.findById(tenantId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Tenant not found"));

        /*
         * Release the room bed if the tenant
         * is currently occupying one.
         */

        if (tenant.getRoom() != null &&
                "APPROVED".equalsIgnoreCase(
                        tenant.getJoinRequestStatus())) {

            Room room =
                    tenant.getRoom();

            if (room.getAvailableBeds() == null) {
                room.setAvailableBeds(0);
            }

            room.setAvailableBeds(
                    room.getAvailableBeds() + 1
            );

            roomRepository.save(room);
        }

        /*
         * Delete tenant payments first.
         */

        List<Payment> payments =
                paymentRepository.findByTenantId(
                        tenantId
                );

        if (payments != null &&
                !payments.isEmpty()) {

            paymentRepository.deleteAll(payments);
        }

        tenantRepository.delete(tenant);
    }


    // =========================================================
    // VALIDATE RENT DURATION
    // =========================================================

    public void validateRentDuration(
            Integer rentDurationMonths) {

        if (rentDurationMonths == null) {

            throw new RuntimeException(
                    "Rent duration is required");
        }

        if (rentDurationMonths != 1 &&
                rentDurationMonths != 3 &&
                rentDurationMonths != 6 &&
                rentDurationMonths != 12) {

            throw new RuntimeException(
                    "Rent duration must be 1, 3, 6 or 12 months");
        }
    }


    // =========================================================
    // SEND APPROVAL OTP EMAIL
    // =========================================================

    private void sendApprovalOtpEmail(
            String email,
            String tenantName,
            String otp) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "Smart PG Manager - Room Approval OTP"
        );

        message.setText(
                "Hello " + tenantName + ",\n\n" +

                "Your room allocation request has been approved.\n\n" +

                "Your OTP is: " + otp + "\n\n" +

                "The OTP is valid for 10 minutes.\n\n" +

                "Please enter this OTP in Smart PG Manager " +
                "to complete your room allocation.\n\n" +

                "Regards,\n" +
                "Smart PG Manager"
        );

        mailSender.send(message);
    }
}