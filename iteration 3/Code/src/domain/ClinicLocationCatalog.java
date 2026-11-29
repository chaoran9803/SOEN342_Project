package domain;

import java.util.ArrayList;
import java.util.List;

public class ClinicLocationCatalog {

    private List<ClinicLocation> locations = new ArrayList<>();

    public ClinicLocation findLocation(String locationId) {
        for (ClinicLocation location : locations) {
            if (location.getLocationId().equalsIgnoreCase(locationId)) {
                return location;
            }
        }
        return null;
    }

    public void add(ClinicLocation location) {
        locations.add(location);
    }

    public List<ClinicLocation> getLocations() {
        return locations;
    }
}
