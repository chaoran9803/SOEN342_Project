package datasource;

import domain.Appointment;
import domain.AvailabilitySlot;
import domain.Status;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.DtEnd;
import net.fortuna.ical4j.model.property.DtStamp;
import net.fortuna.ical4j.model.property.DtStart;
import net.fortuna.ical4j.model.property.Location;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.Summary;
import net.fortuna.ical4j.model.property.Uid;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableClazz;
import net.fortuna.ical4j.model.property.immutable.ImmutableMethod;
import net.fortuna.ical4j.model.property.immutable.ImmutableStatus;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Gateway between the domain layer and the iCal4j library.
 * The domain only calls {@link #exportAppointments}; everything that depends on iCal4j stays in this class.
 * Only non-confidential data is written: the time, a generic summary and the clinic location
 * (no patient name, RAMQ number, insurance, diagnosis or notes).
 */
public final class CalendarExportGateway {
    private static final String PRODUCT_ID = "-//SOEN342//Appointment Tracking System//EN";
    private static final String SUMMARY = "Medical appointment";

    private final Clock clock;

    public CalendarExportGateway() {
        this(Clock.systemUTC());
    }

    public CalendarExportGateway(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Writes one VCALENDAR containing a VEVENT for each non-cancelled appointment. Returns the number of events. */
    public int exportAppointments(List<Appointment> appointments, Path output, ZoneId clinicZone)
            throws IOException {
        Objects.requireNonNull(appointments, "appointments");
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(clinicZone, "clinicZone");
        if (output.getFileName() == null ||
                !output.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ics")) {
            throw new IllegalArgumentException("Output filename must end in .ics");
        }

        List<Appointment> selected = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment != null && appointment.getStatus() != Status.CANCELLED) {
                selected.add(appointment);
            }
        }
        selected.sort(Comparator.comparing(a -> a.getSlot().getDate().atTime(a.getSlot().getStartTime())));

        Calendar calendar = new Calendar();
        calendar.add(new ProdId(PRODUCT_ID));
        calendar.add(ImmutableVersion.VERSION_2_0);
        calendar.add(ImmutableCalScale.GREGORIAN);
        calendar.add(ImmutableMethod.PUBLISH);
        for (Appointment appointment : selected) {
            calendar.add(toEvent(appointment, clinicZone));
        }

        Path directory = output.toAbsolutePath().getParent();
        if (directory != null) {
            Files.createDirectories(directory);
        }
        try (Writer writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            // validating=false: an empty calendar (no matching appointment) is still written as a valid file
            new CalendarOutputter(false).output(calendar, writer);
        }
        return selected.size();
    }

    private VEvent toEvent(Appointment appointment, ZoneId clinicZone) {
        AvailabilitySlot slot = Objects.requireNonNull(appointment.getSlot(), "appointment slot");
        Instant start = slot.getDate().atTime(slot.getStartTime()).atZone(clinicZone).toInstant();
        Instant end = slot.getDate().atTime(slot.getEndTime()).atZone(clinicZone).toInstant();
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Invalid time interval for appointment "
                    + appointment.getAppointmentId());
        }
        String uid = UUID.nameUUIDFromBytes(("soen342:appointment:" + appointment.getAppointmentId())
                .getBytes(StandardCharsets.UTF_8)) + "@soen342.local";

        VEvent event = new VEvent(false);
        event.add(new Uid(uid));
        event.add(new DtStamp(clock.instant()));
        event.add(new DtStart<>(start));
        event.add(new DtEnd<>(end));
        event.add(new Summary(SUMMARY));
        event.add(ImmutableClazz.PRIVATE);
        event.add(ImmutableStatus.VEVENT_CONFIRMED);
        if (slot.getLocation() != null && slot.getLocation().getName() != null
                && !slot.getLocation().getName().isBlank()) {
            event.add(new Location(slot.getLocation().getName()));
        }
        return event;
    }
}
