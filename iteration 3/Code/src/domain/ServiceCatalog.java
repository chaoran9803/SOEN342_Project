package domain;

import java.util.ArrayList;
import java.util.List;

public class ServiceCatalog {

    private List<Service> services = new ArrayList<>();

    public Service findService(String serviceId) {
        for (Service service : services) {
            if (service.getServiceId().equalsIgnoreCase(serviceId)) {
                return service;
            }
        }
        return null;
    }

    public void add(Service service) {
        services.add(service);
    }

    public List<Service> getServices() {
        return services;
    }
}
