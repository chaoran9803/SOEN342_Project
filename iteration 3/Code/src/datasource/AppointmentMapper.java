package datasource;

import domain.Appointment;
import domain.HealthcareProfessional;
import domain.PatientCatalog;
import domain.ProfessionalCatalog;
import domain.ReferralCatalog;
import domain.Resource;
import domain.ResourceCatalog;
import domain.ServiceCatalog;
import domain.Status;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AppointmentMapper {

    private Database database;

    public AppointmentMapper(Database database) {
        this.database = database;
    }

    public List<Appointment> findAll(PatientCatalog patients, ProfessionalCatalog professionals,
                                     ServiceCatalog services, ReferralCatalog referrals,
                                     ResourceCatalog resources) {
        List<Appointment> appointments = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM appointment ORDER BY rowid")) {
            HealthcareProfessional professional = professionals.findProfessional(row.get("professional_id"));
            Appointment appointment = new Appointment(row.get("appointment_id"),
                    patients.findPatient(row.get("patient_id")),
                    professional,
                    services.findService(row.get("service_id")),
                    professional.findSlot(row.get("slot_id")),
                    Status.valueOf(row.get("status")),
                    referrals.findReferral(row.get("referral_id")));
            appointment.setNotes(row.get("notes"));
            for (Map<String, String> link : database.query(
                    "SELECT resource_id FROM appointment_resource WHERE appointment_id = ? ORDER BY rowid",
                    appointment.getAppointmentId())) {
                appointment.addResource(resources.findResource(link.get("resource_id")));
            }
            appointments.add(appointment);
        }
        return appointments;
    }

    public void insert(Appointment appointment) {
        database.update("INSERT INTO appointment (appointment_id, patient_id, professional_id, service_id, "
                        + "slot_id, referral_id, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                appointment.getAppointmentId(),
                appointment.getPatient().getPatientId(),
                appointment.getProfessional().getProfessionalId(),
                appointment.getService().getServiceId(),
                appointment.getSlot().getSlotId(),
                appointment.getReferral() == null ? null : appointment.getReferral().getReferralId(),
                appointment.getStatus().name(),
                appointment.getNotes());
    }

    /** Saves a status change (cancel / close) and the additional notes. */
    public void update(Appointment appointment) {
        database.update("UPDATE appointment SET status = ?, notes = ? WHERE appointment_id = ?",
                appointment.getStatus().name(), appointment.getNotes(), appointment.getAppointmentId());
    }

    public void insertResource(Appointment appointment, Resource resource) {
        database.update("INSERT INTO appointment_resource VALUES (?, ?)",
                appointment.getAppointmentId(), resource.getResourceId());
    }
}
