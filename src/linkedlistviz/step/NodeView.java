package linkedlistviz.step;

/** An immutable copy of one node at one moment. */
public record NodeView(int id, String label, int nextId, int prevId, boolean sentinel, boolean inChain) {
    public static final int NONE = -1;
}
