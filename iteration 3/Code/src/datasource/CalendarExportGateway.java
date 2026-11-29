package datasource;

import domain.Appointment;
import domain.AvailabilitySlot;
import domain.Status;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class CalendarExportGateway {
    private static final DateTimeFormatter UTC_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT)
                    .withZone(ZoneId.of("UTC"));
    private final Clock clock;

    public CalendarExportGateway() {
        this(Clock.systemUTC());
    }

    public CalendarExportGateway(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Writes one VCALENDAR containing a VEVENT for each non-cancelled appointment. */
    public int exportAppointments(List<Appointment> appointments, Path output, ZoneId clinicZone)
            throws IOException {
        Objects.requireNonNull(appointments, "appointments");
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(clinicZone, "clinicZone");
        if (output.getFileName() == null ||
                !output.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ics")) {
            throw new IllegalArgumentException("Output filename must end in .ics");
        }

        List<Appointment> events = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment == null || appointment.getStatus() == Status.CANCELLED) {
                continue;
            }
            AvailabilitySlot slot = Objects.requireNonNull(appointment.getSlot(), "appointment slot");
            if (!slot.getEndTime().isAfter(slot.getStartTime())) {
                throw new IllegalArgumentException("Invalid time interval for appointment "
                        + appointment.getAppointmentId());
            }
            events.add(appointment);
        }
        events.sort(Comparator.comparing(a -> a.getSlot().getDate().atTime(a.getSlot().getStartTime())));

        Path directory = output.toAbsolutePath().getParent();
        if (directory != null) {
            Files.createDirectories(directory);
        }
        try (Writer writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            writeLine(writer, "BEGIN:VCALENDAR");
            writeLine(writer, "VERSION:2.0");
            writeLine(writer, "PRODID:-//SOEN342//Appointment Tracking System//EN");
            writeLine(writer, "CALSCALE:GREGORIAN");
            writeLine(writer, "METHOD:PUBLISH");
            for (Appointment appointment : events) {
                writeEvent(writer, appointment, clinicZone);
            }
            writeLine(writer, "END:VCALENDAR");
        }
        return events.size();
    }

    private void writeEvent(Writer writer, Appointment appointment, ZoneId clinicZone)
            throws IOException {
        AvailabilitySlot slot = appointment.getSlot();
        Instant start = slot.getDate().atTime(slot.getStartTime()).atZone(clinicZone).toInstant();
        Instant end = slot.getDate().atTime(slot.getEndTime()).atZone(clinicZone).toInstant();
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Invalid event interval for appointment "
                    + appointment.getAppointmentId());
        }
        String stableId = UUID.nameUUIDFromBytes(
                ("soen342:appointment:" + appointment.getAppointmentId())
                        .getBytes(StandardCharsets.UTF_8)).toString();

        writeLine(writer, "BEGIN:VEVENT");
        writeLine(writer, "UID:" + stableId + "@soen342.local");
        writeLine(writer, "DTSTAMP:" + UTC_TIME.format(clock.instant()));
        writeLine(writer, "DTSTART:" + UTC_TIME.format(start));
        writeLine(writer, "DTEND:" + UTC_TIME.format(end));
        writeLine(writer, "SUMMARY:Medical appointment");
        writeLine(writer, "CLASS:PRIVATE");
        writeLine(writer, "STATUS:CONFIRMED");
        if (slot.getLocation() != null) {
            String clinicName = slot.getLocation().getName();
            if (clinicName != null && !clinicName.isBlank()) {
                writeLine(writer, "LOCATION:" + escapeText(clinicName));
            }
        }
        writeLine(writer, "END:VEVENT");
    }

    private static String escapeText(String value) {
        return value.replace("\\", "\\\\")
                .replace("\r\n", "\n").replace("\r", "\n")
                .replace("\n", "\\n")
                .replace(",", "\\,")
                .replace(";", "\\;");
    }

    private static void writeLine(Writer writer, String logicalLine) throws IOException {
        int currentBytes = 0;
        for (int i = 0; i < logicalLine.length();) {
            int codePoint = logicalLine.codePointAt(i);
            String next = new String(Character.toChars(codePoint));
            int byteCount = next.getBytes(StandardCharsets.UTF_8).length;
            if (currentBytes + byteCount > 75) {
                writer.write("\r\n ");
                currentBytes = 1; // the continuation space counts toward 75 octets
            }
            writer.write(next);
            currentBytes += byteCount;
            i += Character.charCount(codePoint);
        }
        writer.write("\r\n");
    }
}
