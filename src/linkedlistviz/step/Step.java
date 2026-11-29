package linkedlistviz.step;

import java.util.Map;

/** One frame of an operation: what the structure looks like, what to say, which code line runs. */
public record Step(Snapshot snapshot,
                   String caption,
                   int line,              // 1-based pseudocode line, 0 for none
                   Kind kind,
                   int emphasisId,        // node to emphasise, or NodeView.NONE
                   Emphasis emphasis,
                   Map<Integer, Slot> slots) {

    public enum Kind { NORMAL, SUCCESS, ERROR }

    public enum Emphasis { NONE, FOUND, REMOVED }

    Step withSlots(Map<Integer, Slot> newSlots) {
        return new Step(snapshot, caption, line, kind, emphasisId, emphasis, Map.copyOf(newSlots));
    }
}
