package presentation;

import domain.Appointment;
import domain.AvailabilityController;
import domain.AvailabilitySlot;
import domain.BookingController;
import domain.ClinicLocation;
import domain.HealthcareProfessional;
import domain.MonthlyPattern;
import domain.Patient;
import domain.Referral;
import domain.RepetitionPattern;
import domain.Resource;
import domain.ResourceController;
import domain.Service;
import domain.WeeklyPattern;
import domain.AvailabilityResult;
import domain.WaitlistController;
import domain.WaitlistEntry;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import domain.CalendarExportController;
import java.nio.file.Path;


public class ConsoleUI {

    private Scanner scanner = new Scanner(System.in);
    private BookingController bookingController;
    private AvailabilityController availabilityController;
    private CalendarExportController calendarExportController;
    private ResourceController resourceController;
    private WaitlistController waitlistController;

    public ConsoleUI(BookingController bookingController, AvailabilityController availabilityController,
                     CalendarExportController calendarExportController, ResourceController resourceController,
                     WaitlistController waitlistController) {
        this.bookingController = bookingController;
        this.availabilityController = availabilityController;
        this.calendarExportController = calendarExportController;
        this.resourceController = resourceController;
        this.waitlistController = waitlistController;
    }

    public void start() {
        String choice = "";
        while (!choice.equals("0")) {
            printMenu();
            try {
                choice = read("Choose an option");
                switch (choice) {
                    case "1":
                        importAvailabilities();
                        break;
                    case "2":
                        importAppointments();
                        break;
                    case "3":
                        exportAvailabilities();
                        break;
                    case "4":
                        searchAvailability();
                        break;
                    case "5":
                        makeAvailability();
                        break;
                    case "6":
                        bookAppointment();
                        break;
                    case "7":
                        createReferral();
                        break;
                    case "8":
                        viewAppointments();
                        break;
                    case "9":
                        exportCalendar();
                        break;
                    case "10":
                        assignResources();
                        break;
                    case "11":
                        cancelAppointment();
                        break;
                    case "12":
                        closeAppointment();
                        break;
                    case "13":
                        requestWaitlist();
                        break;
                    case "14":
                        viewWaitlist();
                        break;
                    case "15":
                        changeWaitlistPriority();
                        break;
                    case "16":
                        removeFromWaitlist();
                        break;
                    case "17":
                        offerSlotToWaitlist();
                        break;
                    case "0":
                        break;
                    default:
                        System.out.println("Unknown option.");
                }
            } catch (NoSuchElementException e) {
                choice = "0";
            } catch (IOException e) {
                System.out.println("Could not read or write file: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Appointment Tracking System ===");
        System.out.println("1. Import availabilities from CSV");
        System.out.println("2. Import booked appointments from CSV");
        System.out.println("3. Export availabilities to CSV");
        System.out.println("4. Search availability");
        System.out.println("5. Make availability");
        System.out.println("6. Book appointment");
        System.out.println("7. Create referral");
        System.out.println("8. View appointments");
        System.out.println("9. Export appointments to iCalendar (.ics)");
        System.out.println("10. Assign resources to an appointment");
        System.out.println("11. Cancel appointment");
        System.out.println("12. Close appointment (with additional notes)");
        System.out.println("13. Request waitlist");
        System.out.println("14. View waitlist");
        System.out.println("15. Change waitlist priority");
        System.out.println("16. Remove from waitlist");
        System.out.println("17. Offer a slot to a waitlisted patient");
        System.out.println("0. Exit");
    }

    private void importAvailabilities() throws IOException {
        String fileName = read("File name (e.g. data/availabilities.csv)");
        int count = availabilityController.importAvailabilities(fileName);
        System.out.println("Imported " + count + " availability slot(s).");
    }

    private void importAppointments() throws IOException {
        String fileName = read("File name (e.g. data/appointments.csv)");
        int count = bookingController.importAppointments(fileName);
        System.out.println("Imported " + count + " appointment(s).");
    }

    private void exportAvailabilities() throws IOException {
        String fileName = read("File name (e.g. data/export.csv)");
        int count = availabilityController.exportAvailabilities(fileName);
        System.out.println("Exported " + count + " slot(s) to " + fileName);
    }

    private List<AvailabilitySlot> searchAvailability() {
        printProfessionals();
        String professionalId = readOptional("Professional ID (blank for all)");
        LocalDate startDate = readDate("From date YYYY-MM-DD (blank for no limit)");
        LocalDate endDate = readDate("To date YYYY-MM-DD (blank for no limit)");
        List<AvailabilitySlot> slots = availabilityController.searchAvailability(professionalId, startDate, endDate, null);
        if (slots.isEmpty()) {
            System.out.println("No available slots found.");
        }
        for (AvailabilitySlot slot : slots) {
            System.out.println(slot);
        }
        return slots;
    }

    private void makeAvailability() {
        printProfessionals();
        String professionalId = read("Professional ID");
        for (ClinicLocation location : availabilityController.getLocations()) {
            System.out.println(location);
        }
        String locationId = read("Location ID");
        LocalDate startDate = LocalDate.parse(read("Start date YYYY-MM-DD"));
        LocalDate endDate = LocalDate.parse(read("End date YYYY-MM-DD"));
        RepetitionPattern pattern = readPattern();
        LocalTime startTime = LocalTime.parse(read("Start time HH:MM"));
        LocalTime endTime = LocalTime.parse(read("End time HH:MM"));
        AvailabilityResult result = availabilityController.makeAvailability(professionalId, locationId,
                startDate, endDate, pattern, startTime, endTime);
        System.out.println("Created " + result.getCreatedSlots().size() + " availability slot(s).");
        for (AvailabilitySlot slot : result.getCreatedSlots()) {
            System.out.println("  + " + slot);
        }
        if (!result.getSkipped().isEmpty()) {
            System.out.println("Not created (" + result.getSkipped().size() + "):");
            for (String reason : result.getSkipped()) {
                System.out.println("  - " + reason);
            }
        }
    }

    private void bookAppointment() {
        String patientId = selectPatient();
        List<AvailabilitySlot> slots = searchAvailability();
        if (slots.isEmpty()) {
            return;
        }
        String slotId = read("Slot ID");
        AvailabilitySlot slot = null;
        for (AvailabilitySlot s : slots) {
            if (s.getSlotId().equalsIgnoreCase(slotId)) {
                slot = s;
                break;
            }
        }
        if (slot == null) {
            System.out.println("Slot " + slotId + " is not in the list.");
            return;
        }
        for (Service service : bookingController.getServices()) {
            System.out.println(service);
        }
        String serviceId = read("Service ID");
        Appointment appointment = bookingController.bookAppointment(patientId,
                slot.getProfessional().getProfessionalId(), serviceId, slot.getLocation().getLocationId(), slotId);
        System.out.println("Appointment booked: " + appointment);
    }

    private void createReferral() {
        String patientId = selectPatient();
        String referringProfessional = read("Referring professional (name)");
        String specialty = read("Requested specialty");
        String reason = read("Clinical reason");
        String priority = read("Priority (e.g. Routine, Urgent)");
        Referral referral = bookingController.createReferral(patientId, referringProfessional, reason, priority,
                specialty);
        System.out.println("Referral created: " + referral);
    }

    private void viewAppointments() {
        if (bookingController.getAppointments().isEmpty()) {
            System.out.println("No appointments.");
        }
        for (Appointment appointment : bookingController.getAppointments()) {
            System.out.println(appointment);
        }
    }

    private void exportCalendar() throws IOException {
        String type = read(
                "Export by: 1) Professional  2) Patient  3) Referral specialty"
        );

        String id = read(type.equals("3")
                ? "Requested referral specialty (e.g. Cardiology)"
                : "Professional ID or Patient ID");

        LocalDate fromDate = readDate(
                "Start date YYYY-MM-DD (blank = today)"
        );

        Path destination = Path.of(
                read("Output file (e.g. data/appointments.ics)")
        );

        int count;

        if (type.equals("1")) {
            count = calendarExportController.exportForProfessional(
                    id, fromDate, destination
            );
        } else if (type.equals("2")) {
            count = calendarExportController.exportForPatient(
                    id, fromDate, destination
            );
        } else if (type.equals("3")) {
            count = calendarExportController.exportForReferralSpecialty(
                    id, fromDate, destination
            );
        } else {
            System.out.println("Unknown export type.");
            return;
        }

        System.out.println(
                "Exported " + count + " appointment(s) to " + destination
        );
    }

    private void assignResources() {
        viewAppointments();
        String appointmentId = read("Appointment ID");
        List<Resource> available = resourceController.getAvailableResources(appointmentId);
        if (available.isEmpty()) {
            System.out.println("No resources are available at that time.");
            return;
        }
        for (Resource resource : available) {
            System.out.println(resource);
        }
        List<String> resourceIds = Arrays.asList(read("Resource IDs (e.g. RS1,RS4)").split(","));
        resourceController.assignResources(appointmentId, resourceIds);
        System.out.println("Resources assigned.");
    }

    private boolean printOpenAppointments() {
        List<Appointment> open = bookingController.getOpenAppointments();
        if (open.isEmpty()) {
            System.out.println("No open appointments.");
            return false;
        }
        for (Appointment appointment : open) {
            System.out.println(appointment);
        }
        return true;
    }

    private void cancelAppointment() {
        if (!printOpenAppointments()) {
            return;
        }
        String appointmentId = read("Appointment ID to cancel");
        AvailabilitySlot freed = bookingController.cancelAppointment(appointmentId);
        System.out.println("Appointment " + appointmentId + " cancelled. Slot " + freed.getSlotId() + " is free again.");
        List<WaitlistEntry> eligible = waitlistController.getEligibleEntries(freed);
        if (eligible.isEmpty()) {
            System.out.println("No waitlisted patient matches this slot.");
            return;
        }
        System.out.println("Eligible waitlisted patients (highest priority first):");
        for (WaitlistEntry entry : eligible) {
            System.out.println("  " + entry);
        }
        if (read("Offer the slot now? (y/n)").equalsIgnoreCase("y")) {
            offerSlot(freed, eligible);
        }
    }

    private void closeAppointment() {
        if (!printOpenAppointments()) {
            return;
        }
        String appointmentId = read("Appointment ID to close");
        String notes = read("Additional notes (fees, prescriptions, follow-up..., blank for none)");
        Appointment appointment = bookingController.closeAppointment(appointmentId, notes);
        System.out.println("Appointment closed: " + appointment);
    }

    private void requestWaitlist() {
        String patientId = selectPatient();
        printProfessionals();
        String professionalId = readOptional("Professional ID (blank for any)");
        String specialty = readOptional("Specialty (blank for any)");
        LocalDate startDate = readDate("From date YYYY-MM-DD (blank for no limit)");
        LocalDate endDate = readDate("To date YYYY-MM-DD (blank for no limit)");
        String priorityText = readOptional("Priority (1 = highest, blank = 3)");
        int priority = priorityText == null ? 3 : Integer.parseInt(priorityText);
        WaitlistEntry entry = waitlistController.requestWaitlist(patientId, professionalId, specialty, startDate,
                endDate, priority);
        System.out.println("Added to waitlist: " + entry);
    }

    private boolean viewWaitlist() {
        List<WaitlistEntry> entries = waitlistController.getWaitlist();
        if (entries.isEmpty()) {
            System.out.println("The waitlist is empty.");
            return false;
        }
        for (WaitlistEntry entry : entries) {
            System.out.println(entry);
        }
        return true;
    }

    private void changeWaitlistPriority() {
        if (!viewWaitlist()) {
            return;
        }
        String entryId = read("Waitlist entry ID");
        int priority = Integer.parseInt(read("New priority (1 = highest)"));
        waitlistController.changePriority(entryId, priority);
        System.out.println("Priority updated.");
    }

    private void removeFromWaitlist() {
        if (!viewWaitlist()) {
            return;
        }
        String entryId = read("Waitlist entry ID to remove");
        waitlistController.removeFromWaitlist(entryId);
        System.out.println("Removed from the waitlist.");
    }

    private void offerSlotToWaitlist() {
        List<AvailabilitySlot> slots = searchAvailability();
        if (slots.isEmpty()) {
            return;
        }
        AvailabilitySlot slot = waitlistController.findSlot(read("Slot ID to offer"));
        List<WaitlistEntry> eligible = waitlistController.getEligibleEntries(slot);
        if (eligible.isEmpty()) {
            System.out.println("No waitlisted patient matches this slot.");
            return;
        }
        for (WaitlistEntry entry : eligible) {
            System.out.println("  " + entry);
        }
        offerSlot(slot, eligible);
    }

    /** The offer is made by phone; staff records the answer. */
    private void offerSlot(AvailabilitySlot slot, List<WaitlistEntry> eligible) {
        String entryId = read("Waitlist entry ID to call (blank = " + eligible.get(0).getEntryId() + ")");
        if (entryId.isEmpty()) {
            entryId = eligible.get(0).getEntryId();
        }
        if (read("Did the patient accept the slot? (y/n)").equalsIgnoreCase("y")) {
            for (Service service : bookingController.getServices()) {
                System.out.println(service);
            }
            Appointment appointment = waitlistController.acceptOffer(entryId, slot.getSlotId(), read("Service ID"));
            System.out.println("Appointment booked: " + appointment);
        } else if (read("Remove the patient from the waitlist? (y/n)").equalsIgnoreCase("y")) {
            waitlistController.removeFromWaitlist(entryId);
            System.out.println("Removed from the waitlist.");
        }
    }

    private String selectPatient() {
        String text = read("Search patient by name, phone or RAMQ (blank for all)");
        for (Patient patient : bookingController.searchPatients(text)) {
            System.out.println(patient);
        }
        String patientId = readOptional("Patient ID (blank to register a new patient)");
        if (patientId != null) {
            return patientId;
        }
        String firstName = read("First name");
        String lastName = read("Last name");
        LocalDate dateOfBirth = readDate("Date of birth YYYY-MM-DD (blank if unknown)");
        String phone = read("Telephone");
        String ramqNumber = read("RAMQ number (blank if none)");
        Patient patient = bookingController.registerPatient(firstName, lastName, dateOfBirth, phone, ramqNumber);
        System.out.println("Registered: " + patient);
        return patient.getPatientId();
    }

    private RepetitionPattern readPattern() {
        String type = read("Repeat 1) on days of the week  2) monthly");
        if (type.equals("2")) {
            return new MonthlyPattern(Integer.parseInt(read("Day of the month (1-31)")));
        }
        List<DayOfWeek> days = new ArrayList<>();
        for (String day : read("Days of the week (e.g. MON,WED,FRI)").toUpperCase().split(",")) {
            days.add(toDayOfWeek(day.trim()));
        }
        return new WeeklyPattern(days);
    }

    private DayOfWeek toDayOfWeek(String text) {
        for (DayOfWeek day : DayOfWeek.values()) {
            if (text.length() >= 3 && day.name().startsWith(text)) {
                return day;
            }
        }
        throw new IllegalArgumentException("Unknown day: " + text);
    }

    private void printProfessionals() {
        for (HealthcareProfessional professional : availabilityController.getProfessionals()) {
            System.out.println(professional);
        }
    }

    private String read(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private String readOptional(String label) {
        String value = read(label);
        return value.isEmpty() ? null : value;
    }

    private LocalDate readDate(String label) {
        String value = read(label);
        return value.isEmpty() ? null : LocalDate.parse(value);
    }
}
