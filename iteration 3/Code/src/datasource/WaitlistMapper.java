package datasource;

import domain.HealthcareProfessional;
import domain.PatientCatalog;
import domain.ProfessionalCatalog;
import domain.Specialty;
import domain.WaitlistEntry;
import domain.WaitlistStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WaitlistMapper {

    private Database database;

    public WaitlistMapper(Database database) {
        this.database = database;
    }

    public List<WaitlistEntry> findAll(PatientCatalog patients, ProfessionalCatalog professionals) {
        List<WaitlistEntry> entries = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM waitlist_entry ORDER BY rowid")) {
            HealthcareProfessional professional = row.get("professional_id") == null ? null
                    : professionals.findProfessional(row.get("professional_id"));
            entries.add(new WaitlistEntry(row.get("entry_id"),
                    patients.findPatient(row.get("patient_id")),
                    professional,
                    row.get("specialty_name") == null ? null : new Specialty(row.get("specialty_name")),
                    toDate(row.get("start_date")),
                    toDate(row.get("end_date")),
                    Integer.parseInt(row.get("priority")),
                    LocalDate.parse(row.get("requested_on")),
                    WaitlistStatus.valueOf(row.get("status"))));
        }
        return entries;
    }

    public void insert(WaitlistEntry entry) {
        database.update("INSERT INTO waitlist_entry (entry_id, patient_id, professional_id, specialty_name, "
                        + "start_date, end_date, priority, requested_on, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                entry.getEntryId(),
                entry.getPatient().getPatientId(),
                entry.getProfessional() == null ? null : entry.getProfessional().getProfessionalId(),
                entry.getSpecialty() == null ? null : entry.getSpecialty().getName(),
                entry.getStartDate() == null ? null : entry.getStartDate().toString(),
                entry.getEndDate() == null ? null : entry.getEndDate().toString(),
                entry.getPriority(),
                entry.getRequestedOn().toString(),
                entry.getStatus().name());
    }

    public void update(WaitlistEntry entry) {
        database.update("UPDATE waitlist_entry SET priority = ?, status = ? WHERE entry_id = ?",
                entry.getPriority(), entry.getStatus().name(), entry.getEntryId());
    }

    private static LocalDate toDate(String value) {
        return value == null ? null : LocalDate.parse(value);
    }
}
