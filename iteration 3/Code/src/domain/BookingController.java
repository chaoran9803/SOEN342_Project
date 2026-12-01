package domain;

import datasource.AppointmentMapper;
import datasource.CsvGateway;
import datasource.PatientMapper;
import datasource.ReferralMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingController {

    private PatientCatalog patientCatalog;
    private ProfessionalCatalog professionalCatalog;
    private ServiceCatalog serviceCatalog;
    private AppointmentCatalog appointmentCatalog;
    private ReferralCatalog referralCatalog;
    private CsvGateway csvGateway;
    private PatientMapper patientMapper;
    private ReferralMapper referralMapper;
    private AppointmentMapper appointmentMapper;

    public BookingController(PatientCatalog patientCatalog, ProfessionalCatalog professionalCatalog,
                             ServiceCatalog serviceCatalog, AppointmentCatalog appointmentCatalog,
                             ReferralCatalog referralCatalog, CsvGateway csvGateway, PatientMapper patientMapper,
                             ReferralMapper referralMapper, AppointmentMapper appointmentMapper) {
        this.patientCatalog = patientCatalog;
        this.professionalCatalog = professionalCatalog;
        this.serviceCatalog = serviceCatalog;
        this.appointmentCatalog = appointmentCatalog;
        this.referralCatalog = referralCatalog;
        this.csvGateway = csvGateway;
        this.patientMapper = patientMapper;
        this.referralMapper = referralMapper;
        this.appointmentMapper = appointmentMapper;
    }

    public Appointment bookAppointment(String patientId, String professionalId, String serviceId,
                                       String locationId, String slotId) {
        Patient patient = patientCatalog.findPatient(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient " + patientId + " not found");
        }
        HealthcareProfessional professional = professionalCatalog.findProfessional(professionalId);
        if (professional == null) {
            throw new IllegalArgumentException("Professional " + professionalId + " not found");
        }
        Service service = serviceCatalog.findService(serviceId);
        if (service == null) {
            throw new IllegalArgumentException("Service " + serviceId + " not found");
        }
        AvailabilitySlot slot = professional.findSlot(slotId);
        if (slot == null || !slot.isAt(locationId)) {
            throw new IllegalArgumentException("Slot " + slotId + " not found");
        }

        Referral referral = null;

        if (service.requiresReferral()) {
            referral = referralCatalog.findValidReferral(patient, professional);

            if (referral == null) {
                throw new IllegalArgumentException(
                        service.getName() + " requires a valid referral"
                );
            }
        }

        String problem = appointmentCatalog.checkBooking(professional, slot);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        Appointment appointment = appointmentCatalog.createIfAvailable(patient, professional, service, slot,
                Status.BOOKED, referral);
        appointmentMapper.insert(appointment);
        return appointment;
    }

    /** Cancels the appointment and frees its slot. Returns the freed slot so it can be offered to the waitlist. */
    public AvailabilitySlot cancelAppointment(String appointmentId) {
        Appointment appointment = findAppointment(appointmentId);
        try {
            appointment.cancel();
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        appointmentMapper.update(appointment);
        return appointment.getSlot();
    }

    /** Closes (finalizes) the appointment with free-text additional notes (replaces billing / RAMQ transfer). */
    public Appointment closeAppointment(String appointmentId, String additionalNotes) {
        Appointment appointment = findAppointment(appointmentId);
        try {
            appointment.close(additionalNotes);
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        appointmentMapper.update(appointment);
        return appointment;
    }

    public List<Appointment> getOpenAppointments() {
        List<Appointment> open = new java.util.ArrayList<>();
        for (Appointment appointment : appointmentCatalog.getAppointments()) {
            if (appointment.isOpen()) {
                open.add(appointment);
            }
        }
        return open;
    }

    private Appointment findAppointment(String appointmentId) {
        Appointment appointment = appointmentCatalog.findAppointment(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment " + appointmentId + " not found");
        }
        return appointment;
    }

    public List<Patient> searchPatients(String text) {
        return patientCatalog.searchPatients(text);
    }

    public Patient registerPatient(String firstName, String lastName, LocalDate dateOfBirth,
                                   String phone, String ramqNumber) {
        Patient patient = patientCatalog.registerPatient(firstName, lastName, dateOfBirth, phone, ramqNumber);
        patientMapper.insert(patient);
        return patient;
    }

    public Referral createReferral(String patientId, String referringProfessional, String clinicalReason,
                                   String priority, String specialty) {
        Patient patient = patientCatalog.findPatient(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient " + patientId + " not found");
        }
        if (referringProfessional == null || referringProfessional.isBlank()) {
            throw new IllegalArgumentException("A referral must identify the referring professional");
        }
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("A referral must identify the requested specialty");
        }
        Referral referral = referralCatalog.createReferral(patient, referringProfessional.trim(),
                new Specialty(specialty.trim()), clinicalReason, priority);
        referralMapper.insert(referral);
        return referral;
    }

    public int importAppointments(String fileName) throws IOException {
        Service service = serviceCatalog.getServices().get(0);
        int imported = 0;
        for (String[] row : csvGateway.readRows(fileName)) {
            if (row.length < 7) {
                continue;
            }
            HealthcareProfessional professional = professionalCatalog.findProfessionalByName(row[0]);
            if (professional == null) {
                continue;
            }
            AvailabilitySlot slot = professional.findSlot(LocalDate.parse(row[1]), LocalTime.parse(row[2]),
                    LocalTime.parse(row[3]));
            if (slot == null) {
                continue;
            }
            Patient patient = patientCatalog.findPatientByName(row[4]);
            if (patient == null) {
                String[] names = row[4].split(" ", 2);
                String ramqNumber = row[6].length() > 1 ? row[6] : "";
                patient = patientCatalog.registerPatient(names[0], names.length > 1 ? names[1] : "", null, row[5], ramqNumber);
                patientMapper.insert(patient);
            }
            Appointment appointment = appointmentCatalog.createIfAvailable(patient, professional, service, slot,
                    Status.BOOKED);
            if (appointment != null) {
                appointmentMapper.insert(appointment);
                imported++;
            }
        }
        return imported;
    }

    public List<Service> getServices() {
        return serviceCatalog.getServices();
    }

    public List<Appointment> getAppointments() {
        return appointmentCatalog.getAppointments();
    }
}
