package datasource;

import domain.Patient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PatientMapper {

    private Database database;

    public PatientMapper(Database database) {
        this.database = database;
    }

    public List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM patient ORDER BY rowid")) {
            String dateOfBirth = row.get("date_of_birth");
            patients.add(new Patient(row.get("patient_id"), row.get("first_name"), row.get("last_name"),
                    dateOfBirth == null ? null : LocalDate.parse(dateOfBirth),
                    row.get("phone"), row.get("ramq_number")));
        }
        return patients;
    }

    public void insert(Patient patient) {
        database.update("INSERT INTO patient VALUES (?, ?, ?, ?, ?, ?)",
                patient.getPatientId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getDateOfBirth() == null ? null : patient.getDateOfBirth().toString(),
                patient.getPhone(),
                patient.getRamqNumber());
    }
}
