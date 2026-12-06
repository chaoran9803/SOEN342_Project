import datasource.AppointmentMapper;
import datasource.AvailabilitySlotMapper;
import datasource.CalendarExportGateway;
import datasource.ClinicLocationMapper;
import datasource.CsvGateway;
import datasource.Database;
import datasource.PatientMapper;
import datasource.ProfessionalMapper;
import datasource.ReferralMapper;
import datasource.ResourceMapper;
import datasource.ServiceMapper;
import datasource.WaitlistMapper;
import domain.Appointment;
import domain.AppointmentCatalog;
import domain.AvailabilityController;
import domain.AvailabilitySlot;
import domain.BookingController;
import domain.CalendarExportController;
import domain.ClinicLocation;
import domain.ClinicLocationCatalog;
import domain.DateController;
import domain.HealthcareProfessional;
import domain.Patient;
import domain.PatientCatalog;
import domain.ProfessionalCatalog;
import domain.Referral;
import domain.ReferralCatalog;
import domain.Resource;
import domain.ResourceCatalog;
import domain.ResourceController;
import domain.Service;
import domain.ServiceCatalog;
import domain.Waitlist;
import domain.WaitlistController;
import domain.WaitlistEntry;
import presentation.ConsoleUI;

import java.time.ZoneId;

public class Main {

    public static void main(String[] args) throws Exception {
        Database database;
        try {
            database = new Database("db/clinic.db");
            database.createSchema("db/schema.sql");
            // upgrade a clinic.db created before these columns existed
            database.addColumnIfMissing("appointment", "notes", "TEXT");
            database.addColumnIfMissing("referral", "referring_professional", "TEXT NOT NULL DEFAULT 'Unknown'");
        } catch (Exception e) {
            System.out.println("Could not open the database: " + e.getMessage());
            System.out.println("Run from the Code folder with lib/* on the classpath (see README).");
            return;
        }

        ClinicLocationMapper locationMapper = new ClinicLocationMapper(database);
        ServiceMapper serviceMapper = new ServiceMapper(database);
        ResourceMapper resourceMapper = new ResourceMapper(database);
        ProfessionalMapper professionalMapper = new ProfessionalMapper(database);
        AvailabilitySlotMapper slotMapper = new AvailabilitySlotMapper(database);
        PatientMapper patientMapper = new PatientMapper(database);
        ReferralMapper referralMapper = new ReferralMapper(database);
        AppointmentMapper appointmentMapper = new AppointmentMapper(database);
        WaitlistMapper waitlistMapper = new WaitlistMapper(database);

        ClinicLocationCatalog locationCatalog = new ClinicLocationCatalog();
        ServiceCatalog serviceCatalog = new ServiceCatalog();
        ResourceCatalog resourceCatalog = new ResourceCatalog();
        ProfessionalCatalog professionalCatalog = new ProfessionalCatalog();
        PatientCatalog patientCatalog = new PatientCatalog();
        ReferralCatalog referralCatalog = new ReferralCatalog();
        AppointmentCatalog appointmentCatalog = new AppointmentCatalog();
        Waitlist waitlist = new Waitlist();

        for (ClinicLocation location : locationMapper.findAll()) {
            locationCatalog.add(location);
        }
        for (Service service : serviceMapper.findAll()) {
            serviceCatalog.add(service);
        }
        for (Resource resource : resourceMapper.findAll()) {
            resourceCatalog.add(resource);
        }
        for (HealthcareProfessional professional : professionalMapper.findAll()) {
            professionalCatalog.add(professional);
        }
        for (AvailabilitySlot slot : slotMapper.findAll(professionalCatalog, locationCatalog)) {
            slot.getProfessional().addSlot(slot);
        }
        for (Patient patient : patientMapper.findAll()) {
            patientCatalog.add(patient);
        }
        for (Referral referral : referralMapper.findAll(patientCatalog)) {
            referralCatalog.add(referral);
        }
        for (Appointment appointment : appointmentMapper.findAll(patientCatalog, professionalCatalog,
                serviceCatalog, referralCatalog, resourceCatalog)) {
            appointmentCatalog.add(appointment);
        }
        for (WaitlistEntry entry : waitlistMapper.findAll(patientCatalog, professionalCatalog)) {
            waitlist.add(entry);
        }

        CsvGateway csvGateway = new CsvGateway();
        BookingController bookingController = new BookingController(patientCatalog, professionalCatalog,
                serviceCatalog, appointmentCatalog, referralCatalog, csvGateway, patientMapper, referralMapper,
                appointmentMapper);
        AvailabilityController availabilityController = new AvailabilityController(professionalCatalog,
                locationCatalog, new DateController(), csvGateway, professionalMapper, slotMapper);
        CalendarExportController calendarExportController = new CalendarExportController(appointmentCatalog,
                new CalendarExportGateway(), ZoneId.of("America/Toronto"));
        ResourceController resourceController = new ResourceController(appointmentCatalog, resourceCatalog,
                appointmentMapper);

        WaitlistController waitlistController = new WaitlistController(waitlist, patientCatalog, professionalCatalog,
                bookingController, waitlistMapper);

        new ConsoleUI(bookingController, availabilityController, calendarExportController, resourceController,
                waitlistController).start();
        database.close();
    }
}
