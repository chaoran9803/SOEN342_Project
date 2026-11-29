package datasource;

import domain.ClinicLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ClinicLocationMapper {

    private Database database;

    public ClinicLocationMapper(Database database) {
        this.database = database;
    }

    public List<ClinicLocation> findAll() {
        List<ClinicLocation> locations = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM clinic_location ORDER BY rowid")) {
            locations.add(new ClinicLocation(row.get("location_id"), row.get("name"), row.get("address")));
        }
        return locations;
    }
}
