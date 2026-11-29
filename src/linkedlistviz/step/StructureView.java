package linkedlistviz.step;

import java.util.Map;

/** What the recorder needs to know about a list in order to take a snapshot of it. */
public interface StructureView {
    /** First node of the chain: head, header or tail.next. Null when there is none. */
    Linkable chainStart();

    /** The list's own pointer fields in display order, e.g. head and tail. Values may be null. */
    Map<String, Linkable> fieldPointers();

    /** True when nodes have prev links that should be drawn (doubly linked list). */
    boolean hasPrevLinks();
}
