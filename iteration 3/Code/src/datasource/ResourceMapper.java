package datasource;

import domain.Equipment;
import domain.HumanRole;
import domain.Resource;
import domain.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ResourceMapper {

    private Database database;

    public ResourceMapper(Database database) {
        this.database = database;
    }

    public List<Resource> findAll() {
        List<Resource> resources = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM resource ORDER BY rowid")) {
            String id = row.get("resource_id");
            String name = row.get("name");
            String type = row.get("type");
            if (type.equals("ROOM")) {
                resources.add(new Room(id, name, row.get("room_number")));
            } else if (type.equals("EQUIPMENT")) {
                resources.add(new Equipment(id, name));
            } else {
                resources.add(new HumanRole(id, name, row.get("role_name")));
            }
        }
        return resources;
    }
}
