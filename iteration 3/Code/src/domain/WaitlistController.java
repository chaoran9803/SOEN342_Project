package domain;

import datasource.WaitlistMapper;

import java.time.LocalDate;
import java.util.List;

public class WaitlistController {

    private Waitlist waitlist;
    private PatientCatalog patientCatalog;
    private ProfessionalCatalog professionalCatalog;
    private BookingController bookingController;
    private WaitlistMapper waitlistMapper;

    public WaitlistController(Waitlist waitlist, PatientCatalog patientCatalog,
                              ProfessionalCatalog professionalCatalog, BookingController bookingController,
                              WaitlistMapper waitlistMapper) {
        this.waitlist = waitlist;
        this.patientCatalog = patientCatalog;
        this.professionalCatalog = professionalCatalog;
        this.bookingController = bookingController;
        this.waitlistMapper = waitlistMapper;
    }

    public WaitlistEntry requestWaitlist(String patientId, String professionalId, String specialtyName,
                                         LocalDate startDate, LocalDate endDate, int priority) {
        Patient patient = patientCatalog.findPatient(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient " + patientId + " not found");
        }
        HealthcareProfessional professional = null;
        if (professionalId != null) {
            professional = professionalCatalog.findProfessional(professionalId);
            if (professional == null) {
                throw new IllegalArgumentException("Professional " + professionalId + " not found");
            }
        }
        if (professional == null && (specialtyName == null || specialtyName.isBlank())) {
            throw new IllegalArgumentException("A waitlist request needs a professional or a specialty");
        }
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
        checkPriority(priority);
        Specialty specialty = specialtyName == null || specialtyName.isBlank() ? null : new Specialty(specialtyName.trim());
        WaitlistEntry entry = waitlist.addEntry(patient, professional, specialty, startDate, endDate, priority,
                LocalDate.now());
        waitlistMapper.insert(entry);
        return entry;
    }

    public List<WaitlistEntry> getWaitlist() {
        return waitlist.getWaitingEntries();
    }

    public List<WaitlistEntry> getEligibleEntries(AvailabilitySlot slot) {
        return waitlist.findEligible(slot);
    }

    public void changePriority(String entryId, int priority) {
        checkPriority(priority);
        WaitlistEntry entry = findWaitingEntry(entryId);
        entry.setPriority(priority);
        waitlistMapper.update(entry);
    }

    public void removeFromWaitlist(String entryId) {
        WaitlistEntry entry = findWaitingEntry(entryId);
        entry.remove();
        waitlistMapper.update(entry);
    }

    /** The patient accepted the offered slot (by phone): book it and take them off the waitlist. */
    public Appointment acceptOffer(String entryId, String slotId, String serviceId) {
        WaitlistEntry entry = findWaitingEntry(entryId);
        AvailabilitySlot slot = findSlot(slotId);
        if (!entry.matches(slot)) {
            throw new IllegalArgumentException("Slot " + slotId + " does not match waitlist request " + entryId);
        }
        Appointment appointment = bookingController.bookAppointment(entry.getPatient().getPatientId(),
                slot.getProfessional().getProfessionalId(), serviceId, slot.getLocation().getLocationId(), slotId);
        entry.markBooked();
        waitlistMapper.update(entry);
        return appointment;
    }

    public AvailabilitySlot findSlot(String slotId) {
        for (HealthcareProfessional professional : professionalCatalog.getProfessionals()) {
            AvailabilitySlot slot = professional.findSlot(slotId);
            if (slot != null) {
                return slot;
            }
        }
        throw new IllegalArgumentException("Slot " + slotId + " not found");
    }

    private WaitlistEntry findWaitingEntry(String entryId) {
        WaitlistEntry entry = waitlist.findEntry(entryId);
        if (entry == null || !entry.isWaiting()) {
            throw new IllegalArgumentException("Waitlist entry " + entryId + " not found");
        }
        return entry;
    }

    private void checkPriority(int priority) {
        if (priority < 1) {
            throw new IllegalArgumentException("Priority must be 1 or more (1 = highest)");
        }
    }
}
