package domain;

import java.util.ArrayList;
import java.util.List;

/** Slots created by Make Availability and, for each slot not created, the reason why. */
public class AvailabilityResult {

    private List<AvailabilitySlot> createdSlots = new ArrayList<>();
    private List<String> skipped = new ArrayList<>();

    public void addCreated(AvailabilitySlot slot) {
        createdSlots.add(slot);
    }

    public void addSkipped(String reason) {
        skipped.add(reason);
    }

    public List<AvailabilitySlot> getCreatedSlots() {
        return createdSlots;
    }

    public List<String> getSkipped() {
        return skipped;
    }
}
