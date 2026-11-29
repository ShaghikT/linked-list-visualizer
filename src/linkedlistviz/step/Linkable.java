package linkedlistviz.step;

/**
 * What the step engine needs to know about a node in order to draw it.
 * Keeping this as an interface means the step package does not depend on the model.
 */
public interface Linkable {
    int id();               // permanent, unique id used to animate the node
    String label();         // text shown in the value cell
    Linkable nextLink();
    Linkable prevLink();    // null for singly and circular nodes
    boolean isSentinel();
}
