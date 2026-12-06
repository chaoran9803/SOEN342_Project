package domain;

import java.time.LocalDate;

/**
 * A patient waiting for an appointment with a given professional and/or specialty,
 * optionally within a date range. Priority 1 is the highest.
 */
public class WaitlistEntry {

    private String entryId;
    private Patient patient;
    private HealthcareProfessional professional;
    private Specialty specialty;
    private LocalDate startDate;
    private LocalDate endDate;
    private int priority;
    private LocalDate requestedOn;
    private WaitlistStatus status;

    public WaitlistEntry(String entryId, Patient patient, HealthcareProfessional professional, Specialty specialty,
                         LocalDate startDate, LocalDate endDate, int priority, LocalDate requestedOn,
                         WaitlistStatus status) {
        this.entryId = entryId;
        this.patient = patient;
        this.professional = professional;
        this.specialty = specialty;
        this.startDate = startDate;
        this.endDate = endDate;
        this.priority = priority;
        this.requestedOn = requestedOn;
        this.status = status;
    }

    public boolean isWaiting() {
        return status == WaitlistStatus.WAITING;
    }

    /** True if this waiting entry would accept the given slot. */
    public boolean matches(AvailabilitySlot slot) {
        return isWaiting()
                && (professional == null || slot.getProfessional() == professional)
                && (specialty == null || slot.getProfessional().hasSpecialty(specialty.getName()))
                && slot.isWithin(startDate, endDate);
    }

    public void markBooked() {
        status = WaitlistStatus.BOOKED;
    }

    public void remove() {
        status = WaitlistStatus.REMOVED;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getEntryId() {
        return entryId;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthcareProfessional getProfessional() {
        return professional;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getPriority() {
        return priority;
    }

    public LocalDate getRequestedOn() {
        return requestedOn;
    }

    public WaitlistStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return entryId + "  priority " + priority + "  " + patient.getName() + " (" + patient.getPhone() + ")"
                + "  for " + (professional != null ? professional.getName() : "any professional")
                + (specialty != null ? " / " + specialty.getName() : "")
                + "  dates " + (startDate == null ? "any" : startDate) + " to " + (endDate == null ? "any" : endDate)
                + "  requested " + requestedOn + "  " + status;
    }
}
