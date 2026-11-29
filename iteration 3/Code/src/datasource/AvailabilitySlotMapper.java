package datasource;

import domain.AvailabilitySlot;
import domain.ClinicLocationCatalog;
import domain.ProfessionalCatalog;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AvailabilitySlotMapper {

    private Database database;

    public AvailabilitySlotMapper(Database database) {
        this.database = database;
    }

    public List<AvailabilitySlot> findAll(ProfessionalCatalog professionals, ClinicLocationCatalog locations) {
        List<AvailabilitySlot> slots = new ArrayList<>();
        for (Map<String, String> row : database.query("SELECT * FROM availability_slot ORDER BY rowid")) {
            slots.add(new AvailabilitySlot(row.get("slot_id"),
                    professionals.findProfessional(row.get("professional_id")),
                    locations.findLocation(row.get("location_id")),
                    LocalDate.parse(row.get("date")),
                    LocalTime.parse(row.get("start_time")),
                    LocalTime.parse(row.get("end_time"))));
        }
        return slots;
    }

    public void insert(AvailabilitySlot slot) {
        database.update("INSERT INTO availability_slot VALUES (?, ?, ?, ?, ?, ?)",
                slot.getSlotId(),
                slot.getProfessional().getProfessionalId(),
                slot.getLocation().getLocationId(),
                slot.getDate().toString(),
                slot.getStartTime().toString(),
                slot.getEndTime().toString());
    }
}
