package datasource;

import domain.PatientCatalog;
import domain.Referral;
import domain.Specialty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReferralMapper {

    private Database database;

    public ReferralMapper(Database database) {
        this.database = database;
    }

    public List<Referral> findAll(PatientCatalog patients) {
        List<Referral> referrals = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM referral ORDER BY rowid")) {
            Referral referral = new Referral(row.get("referral_id"),
                    patients.findPatient(row.get("patient_id")),
                    new Specialty(row.get("specialty_name")),
                    row.get("clinical_reason"),
                    row.get("priority"));
            referral.setStatus(row.get("status"));
            referrals.add(referral);
        }
        return referrals;
    }

    public void insert(Referral referral) {
        database.update("INSERT OR IGNORE INTO specialty VALUES (?)", referral.getSpecialty().getName());
        database.update("INSERT INTO referral VALUES (?, ?, ?, ?, ?, ?)",
                referral.getReferralId(),
                referral.getPatient().getPatientId(),
                referral.getSpecialty().getName(),
                referral.getClinicalReason(),
                referral.getPriority(),
                referral.getStatus());
    }
}
