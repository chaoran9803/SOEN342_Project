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
        if (!slot.isAvailable()) {
            return null;
        }
        Appointment appointment = new Appointment(generateId(), patient, professional, service, slot, initialStatus, referral);
        slot.occupy(appointment);
        appointments.add(appointment);
        return appointment;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    private String generateId() {
        return "A" + (appointments.size() + 1);
    }
}
