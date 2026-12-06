package datasource;

import domain.HealthcareProfessional;
import domain.Specialty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProfessionalMapper {

    private Database database;

    public ProfessionalMapper(Database database) {
        this.database = database;
    }

    public List<HealthcareProfessional> findAll() {
        List<HealthcareProfessional> professionals = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM professional ORDER BY rowid")) {
            HealthcareProfessional professional = new HealthcareProfessional(row.get("professional_id"),
                    row.get("name"), row.get("type"));
            for (Map<String, String> specialty : database.query(
                    "SELECT specialty_name FROM professional_specialty WHERE professional_id = ? ORDER BY rowid",
                    professional.getProfessionalId())) {
                professional.addSpecialty(new Specialty(specialty.get("specialty_name")));
            }
            professionals.add(professional);
        }
        return professionals;
    }

    public void save(HealthcareProfessional professional) {
        database.update("INSERT OR IGNORE INTO professional VALUES (?, ?, ?, ?)",
                professional.getProfessionalId(), professional.getName(),
                professional.getLicenseNumber(), professional.getType());
        for (Specialty specialty : professional.getSpecialties()) {
            database.update("INSERT OR IGNORE INTO specialty VALUES (?)", specialty.getName());
            database.update("INSERT OR IGNORE INTO professional_specialty VALUES (?, ?)",
                    professional.getProfessionalId(), specialty.getName());
        }
    }
}
