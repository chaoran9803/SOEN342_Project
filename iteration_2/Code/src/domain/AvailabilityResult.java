package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Outcome of creating or importing availability: the slots that were created and,
 * for every slot that was not created, the reason why (e.g. it overlaps an existing slot).
 */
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

    public int getCreatedCount() {
        return createdSlots.size();
    }

    public boolean hasSkipped() {
        return !skipped.isEmpty();
    }
}
