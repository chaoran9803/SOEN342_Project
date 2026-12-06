package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Waitlist {

    private List<WaitlistEntry> entries = new ArrayList<>();

    public WaitlistEntry addEntry(Patient patient, HealthcareProfessional professional, Specialty specialty,
                                  LocalDate startDate, LocalDate endDate, int priority, LocalDate requestedOn) {
        WaitlistEntry entry = new WaitlistEntry("W" + (entries.size() + 1), patient, professional, specialty,
                startDate, endDate, priority, requestedOn, WaitlistStatus.WAITING);
        entries.add(entry);
        return entry;
    }

    public void add(WaitlistEntry entry) {
        entries.add(entry);
    }

    public WaitlistEntry findEntry(String entryId) {
        for (WaitlistEntry entry : entries) {
            if (entry.getEntryId().equalsIgnoreCase(entryId)) {
                return entry;
            }
        }
        return null;
    }

    /** Waiting entries, highest priority first, then oldest request first. */
    public List<WaitlistEntry> getWaitingEntries() {
        List<WaitlistEntry> waiting = new ArrayList<>();
        for (WaitlistEntry entry : entries) {
            if (entry.isWaiting()) {
                waiting.add(entry);
            }
        }
        waiting.sort(Comparator.comparingInt(WaitlistEntry::getPriority)
                .thenComparing(WaitlistEntry::getRequestedOn));
        return waiting;
    }

    /** Waiting entries that would accept the slot, in priority order. */
    public List<WaitlistEntry> findEligible(AvailabilitySlot slot) {
        List<WaitlistEntry> eligible = new ArrayList<>();
        for (WaitlistEntry entry : getWaitingEntries()) {
            if (entry.matches(slot)) {
                eligible.add(entry);
            }
        }
        return eligible;
    }
}
