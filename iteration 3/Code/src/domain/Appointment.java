package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Appointment {

    private String appointmentId;
    private LocalDateTime dateTime;
    private Status status;
    private Patient patient;
    private HealthcareProfessional professional;
    private Service service;
    private AvailabilitySlot slot;
    private Referral referral;
    private List<Resource> resources = new ArrayList<>();

    public Appointment(String appointmentId, Patient patient, HealthcareProfessional professional,
                       Service service, AvailabilitySlot slot, Status status) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.professional = professional;
        this.service = service;
        this.slot = slot;
        this.status = status;
        this.dateTime = slot.getDate().atTime(slot.getStartTime());
    }

    public Appointment(String appointmentId, Patient patient, HealthcareProfessional professional,
                       Service service, AvailabilitySlot slot, Status status, Referral referral) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.professional = professional;
        this.service = service;
        this.slot = slot;
        this.status = status;
        this.referral = referral;
        this.dateTime = slot.getDate().atTime(slot.getStartTime());
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Status getStatus() {
        return status;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthcareProfessional getProfessional() {
        return professional;
    }

    public Service getService() {
        return service;
    }

    public AvailabilitySlot getSlot() {
        return slot;
    }

    public Referral getReferral() {
        return referral;
    }

    public List<Resource> getResources() {
        return resources;
    }

    public void addResource(Resource resource) {
        resources.add(resource);
    }

    public boolean hasResource(Resource resource) {
        return resources.contains(resource);
    }

    public boolean isActive() {
        return status != Status.CANCELLED;
    }

    public boolean overlaps(Appointment other) {
        return other.slot.overlaps(slot.getDate(), slot.getStartTime(), slot.getEndTime());
    }

    @Override
    public String toString() {
        return appointmentId + "  " + slot.getDate() + " " + slot.getStartTime() + "-" + slot.getEndTime()
                + "  " + patient.getName() + " with " + professional.getType() + " " + professional.getName()
                + "  " + service.getName() + "  " + slot.getLocation().getName() + "  " + status
                + (resources.isEmpty() ? "" : "  resources: " + resourceNames());
    }

    private String resourceNames() {
        List<String> names = new ArrayList<>();
        for (Resource resource : resources) {
            names.add(resource.getName());
        }
        return String.join(", ", names);
    }
}
