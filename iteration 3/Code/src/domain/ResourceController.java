package domain;

import datasource.AppointmentMapper;

import java.util.ArrayList;
import java.util.List;

public class ResourceController {

    private AppointmentCatalog appointmentCatalog;
    private ResourceCatalog resourceCatalog;
    private AppointmentMapper appointmentMapper;

    public ResourceController(AppointmentCatalog appointmentCatalog, ResourceCatalog resourceCatalog,
                              AppointmentMapper appointmentMapper) {
        this.appointmentCatalog = appointmentCatalog;
        this.resourceCatalog = resourceCatalog;
        this.appointmentMapper = appointmentMapper;
    }

    public List<Resource> getAvailableResources(String appointmentId) {
        Appointment appointment = findAppointment(appointmentId);
        List<Resource> available = new ArrayList<>();
        for (Resource resource : resourceCatalog.getResources()) {
            if (!appointment.hasResource(resource) && appointmentCatalog.isResourceFree(resource, appointment)) {
                available.add(resource);
            }
        }
        return available;
    }

    public void assignResources(String appointmentId, List<String> resourceIds) {
        Appointment appointment = findAppointment(appointmentId);
        List<Resource> selected = new ArrayList<>();
        for (String resourceId : resourceIds) {
            Resource resource = resourceCatalog.findResource(resourceId.trim());
            if (resource == null) {
                throw new IllegalArgumentException("Resource " + resourceId.trim() + " not found");
            }
            if (selected.contains(resource)) {
                continue;
            }
            if (appointment.hasResource(resource) || !appointmentCatalog.isResourceFree(resource, appointment)) {
                throw new IllegalArgumentException(resource.getName() + " is already booked at that time");
            }
            selected.add(resource);
        }
        for (Resource resource : selected) {
            appointment.addResource(resource);
            appointmentMapper.insertResource(appointment, resource);
        }
    }

    private Appointment findAppointment(String appointmentId) {
        Appointment appointment = appointmentCatalog.findAppointment(appointmentId);
        if (appointment == null || !appointment.isActive()) {
            throw new IllegalArgumentException("Appointment " + appointmentId + " not found");
        }
        return appointment;
    }
}
