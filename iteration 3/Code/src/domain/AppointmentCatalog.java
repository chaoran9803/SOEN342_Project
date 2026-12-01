package domain;

import java.util.ArrayList;
import java.util.List;

public class AppointmentCatalog {

    private List<Appointment> appointments = new ArrayList<>();

    public Appointment createIfAvailable(Patient patient, HealthcareProfessional professional, Service service,
                                         AvailabilitySlot slot, Status initialStatus) {
        return createIfAvailable(patient, professional, service, slot, initialStatus, null);
    }

    public Appointment createIfAvailable(Patient patient, HealthcareProfessional professional, Service service,
                                         AvailabilitySlot slot, Status initialStatus, Referral referral) {
        if (checkBooking(professional, slot) != null) {
            return null;
        }
        Appointment appointment = new Appointment(generateId(), patient, professional, service, slot, initialStatus, referral);
        slot.occupy(appointment);
        appointments.add(appointment);
        return appointment;
    }

    public void add(Appointment appointment) {
        if (appointment.isActive()) {
            appointment.getSlot().occupy(appointment);
        }
        appointments.add(appointment);
    }

    /**
     * Business rules for a new booking (also written as OCL constraints):
     * start time before end time, inside the professional's availability, and no double booking.
     * Returns null if the booking is allowed, otherwise the reason it is not.
     */
    public String checkBooking(HealthcareProfessional professional, AvailabilitySlot slot) {
        if (!slot.getStartTime().isBefore(slot.getEndTime())) {
            return "The start time must be before the end time";
        }
        if (slot.getProfessional() != professional || professional.findSlot(slot.getSlotId()) != slot) {
            return "The time is not within " + professional.getName() + "'s availability";
        }
        if (!slot.isAvailable()) {
            return "Slot " + slot.getSlotId() + " is already booked";
        }
        for (Appointment other : appointments) {
            if (other.isActive() && other.getProfessional() == professional
                    && other.getSlot().overlaps(slot.getDate(), slot.getStartTime(), slot.getEndTime())) {
                return professional.getName() + " is already booked at that time (appointment "
                        + other.getAppointmentId() + ")";
            }
        }
        return null;
    }

    public Appointment findAppointment(String appointmentId) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentId().equalsIgnoreCase(appointmentId)) {
                return appointment;
            }
        }
        return null;
    }

    public boolean isResourceFree(Resource resource, Appointment appointment) {
        for (Appointment other : appointments) {
            if (other != appointment && other.isActive() && other.hasResource(resource)
                    && other.overlaps(appointment)) {
                return false;
            }
        }
        return true;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    private String generateId() {
        return "A" + (appointments.size() + 1);
    }
}
