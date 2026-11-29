package domain;

import datasource.CalendarExportGateway;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CalendarExportController {
    private final AppointmentCatalog appointmentCatalog;
    private final CalendarExportGateway gateway;
    private final ZoneId clinicZone;

    public CalendarExportController(AppointmentCatalog appointmentCatalog,
                                    CalendarExportGateway gateway, ZoneId clinicZone) {
        this.appointmentCatalog = Objects.requireNonNull(appointmentCatalog);
        this.gateway = Objects.requireNonNull(gateway);
        this.clinicZone = Objects.requireNonNull(clinicZone);
    }

    public int exportForProfessional(String professionalId, LocalDate fromDate, Path output)
            throws IOException {
        requireId(professionalId);
        List<Appointment> selected = upcoming(fromDate);
        selected.removeIf(a -> !a.getProfessional().getProfessionalId().equalsIgnoreCase(professionalId));
        return gateway.exportAppointments(selected, output, clinicZone);
    }

    public int exportForPatient(String patientId, LocalDate fromDate, Path output)
            throws IOException {
        requireId(patientId);
        List<Appointment> selected = upcoming(fromDate);
        selected.removeIf(a -> !a.getPatient().getPatientId().equalsIgnoreCase(patientId));
        return gateway.exportAppointments(selected, output, clinicZone);
    }

    public int exportForReferralSpecialty(String specialty, LocalDate fromDate, Path output)
            throws IOException {
        requireId(specialty);
        String name = specialty.trim();
        List<Appointment> selected = upcoming(fromDate);
        selected.removeIf(a -> a.getReferral() == null || a.getReferral().getSpecialty() == null
                || !a.getReferral().getSpecialty().getName().equalsIgnoreCase(name));
        return gateway.exportAppointments(selected, output, clinicZone);
    }

    private List<Appointment> upcoming(LocalDate requestedDate) {
        LocalDate startDate = requestedDate == null ? LocalDate.now(clinicZone) : requestedDate;
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointmentCatalog.getAppointments()) {
            if (appointment.getStatus() != Status.CANCELLED &&
                    !appointment.getSlot().getDate().isBefore(startDate)) {
                result.add(appointment);
            }
        }
        return result;
    }

    private static void requireId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Please enter an ID");
        }
    }
}
