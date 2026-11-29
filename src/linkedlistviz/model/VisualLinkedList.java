package linkedlistviz.model;

import java.util.List;

import linkedlistviz.step.Linkable;
import linkedlistviz.step.OperationRun;
import linkedlistviz.step.Recorder;
import linkedlistviz.step.StructureView;

/**
 * Base class for the three linked lists. Every operation really changes the list and
 * returns the recorded steps so the UI can replay them.
 *
 * @param <E> the type of element stored in the list
 */
public abstract class VisualLinkedList<E> implements StructureView {

    /** Kept small so every node stays readable on a projector. */
    public static final int MAX_SIZE = 16;

    private static int idCounter = 0;

    protected final Recorder rec = new Recorder(this);
    protected int size = 0;                          // number of nodes in the list

    /** A unique id for every node, so the visualizer can follow a node while it moves. */
    static int newId() {
        return ++idCounter;
    }

    public static <E> VisualLinkedList<E> create(ListKind kind) {
        return switch (kind) {
            case SINGLY -> new SinglyLinkedList<>();
            case DOUBLY -> new DoublyLinkedList<>();
            case CIRCULAR -> new CircularlyLinkedList<>();
        };
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public abstract ListKind kind();

    /** The elements from first to last. */
    public abstract List<E> toList();

    /** Throws IllegalStateException if any pointer or the size is inconsistent. Used by the tests. */
    abstract void checkInvariants();

    // ---- access methods (from the lecture's interface)

    public abstract OperationRun first();

    public abstract OperationRun last();

    // ---- update methods (from the lecture's interface)

    public abstract OperationRun addFirst(E e);

    public abstract OperationRun addLast(E e);

    public abstract OperationRun removeFirst();

    public abstract OperationRun removeLast();

    // ---- extra operations for the visualizer

    public abstract OperationRun add(int i, E e);

    public abstract OperationRun remove(int i);

    public abstract OperationRun removeValue(E e);

    public abstract OperationRun search(E e);

    public abstract OperationRun traverse();

    public abstract OperationRun reverse();

    /** Only the circularly linked list supports rotate. */
    public OperationRun rotate() {
        rec.begin("rotate()", "n/a", new String[] {"// only for circularly linked lists"});
        return fail("rotate() only exists for a circularly linked list. Switch the list type to try it.");
    }

    /** A one-step run that just shows the current list with a message. */
    public OperationRun describe(String caption) {
        rec.begin("", "", new String[0]);
        rec.step(0, caption);
        return rec.end();
    }

    /** Adds values at the end without keeping the recorded steps (used to build or convert a list). */
    public void fill(List<E> values) {
        for (E v : values) {
            if (size < MAX_SIZE) addLast(v);
        }
    }

    // ---- helpers shared by the subclasses

    protected OperationRun fail(String message) {
        rec.error(0, message);
        return rec.end();
    }

    protected boolean isFull() {
        return size >= MAX_SIZE;
    }

    protected static String fullMessage() {
        return "The list is full (" + MAX_SIZE + " nodes at most, so the drawing stays readable). Remove something first.";
    }

    /** How a node is named in captions. */
    protected static String val(Linkable n) {
        if (n == null) return "null";
        if (n.isSentinel()) return "a sentinel";
        return n.label();
    }

    protected static String plural(int n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }
}
