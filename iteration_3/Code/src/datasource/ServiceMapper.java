package datasource;

import domain.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ServiceMapper {

    private Database database;

    public ServiceMapper(Database database) {
        this.database = database;
    }

    public List<Service> findAll() {
        List<Service> services = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM service ORDER BY rowid")) {
            services.add(new Service(row.get("service_id"), row.get("name"),
                    row.get("requires_referral").equals("1"), row.get("is_insured").equals("1")));
        }
        return services;
    }
}
