package linkedlistviz.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import linkedlistviz.step.Linkable;
import linkedlistviz.step.OperationRun;

/**
 * Doubly linked list with header and trailer sentinels, following the lecture implementation.
 * Every insertion and deletion happens between two existing nodes, so there are no special cases.
 * The only additions are the rec.* calls, which record a step for the animation.
 */
public final class DoublyLinkedList<E> extends VisualLinkedList<E> {

    //---------------- nested Node class ----------------
    private static class Node<E> implements Linkable {
        private final E element;            // reference to the element stored at this node
        private Node<E> prev;               // reference to the previous node in the list
        private Node<E> next;               // reference to the subsequent node in the list
        private final int id = VisualLinkedList.newId();   // only used by the visualizer

        public Node(E e, Node<E> p, Node<E> n) {
            element = e;
            prev = p;
            next = n;
        }

        public E getElement() { return element; }

        public Node<E> getPrev() { return prev; }

        public Node<E> getNext() { return next; }

        public void setPrev(Node<E> p) { prev = p; }

        public void setNext(Node<E> n) { next = n; }

        // what the visualizer reads
        @Override public int id() { return id; }

        @Override public String label() { return element == null ? "" : String.valueOf(element); }

        @Override public Linkable nextLink() { return next; }

        @Override public Linkable prevLink() { return prev; }

        @Override public boolean isSentinel() { return element == null; }   // only the sentinels store null
    } //----------- end of nested Node class -----------

    // instance variables of the DoublyLinkedList
    private final Node<E> header;           // header sentinel
    private final Node<E> trailer;          // trailer sentinel

    /** Constructs a new empty list. */
    public DoublyLinkedList() {
        header = new Node<>(null, null, null);          // create header
        trailer = new Node<>(null, header, null);       // trailer is preceded by header
        header.setNext(trailer);                        // header is followed by trailer
    }

    // ---------------------------------------------------------------- pseudocode shown in the UI

    static final String[] FIRST = {
        "if isEmpty(): return null",
        "return header.next.element",
    };
    static final String[] LAST = {
        "if isEmpty(): return null",
        "return trailer.prev.element",
    };
    static final String[] ADD_FIRST = {
        "addBetween(e, header, header.next):",
        "  newest = new Node(e, predecessor, successor)",
        "  predecessor.next = newest",
        "  successor.prev = newest",
        "  size++",
    };
    static final String[] ADD_LAST = {
        "addBetween(e, trailer.prev, trailer):",
        "  newest = new Node(e, predecessor, successor)",
        "  predecessor.next = newest",
        "  successor.prev = newest",
        "  size++",
    };
    static final String[] REMOVE_FIRST = {
        "if isEmpty(): return null",
        "remove(header.next):",
        "  predecessor = node.prev",
        "  successor = node.next",
        "  predecessor.next = successor",
        "  successor.prev = predecessor",
        "  size--",
        "  return node.element",
    };
    static final String[] REMOVE_LAST = {
        "if isEmpty(): return null",
        "remove(trailer.prev):",
        "  predecessor = node.prev",
        "  successor = node.next",
        "  predecessor.next = successor",
        "  successor.prev = predecessor",
        "  size--",
        "  return node.element",
    };
    static final String[] ADD_AT = {
        "if i <= size / 2:            // front half",
        "    walk = header.next",
        "    repeat i times: walk = walk.next",
        "else:                        // back half",
        "    walk = trailer",
        "    repeat size - i times: walk = walk.prev",
        "addBetween(e, walk.prev, walk):",
        "  newest = new Node(e, predecessor, successor)",
        "  predecessor.next = newest",
        "  successor.prev = newest",
        "  size++",
    };
    static final String[] REMOVE_AT = {
        "if i < size / 2:             // front half",
        "    walk = header.next",
        "    repeat i times: walk = walk.next",
        "else:                        // back half",
        "    walk = trailer.prev",
        "    repeat size-1-i times: walk = walk.prev",
        "remove(walk):",
        "  predecessor = node.prev",
        "  successor = node.next",
        "  predecessor.next = successor",
        "  successor.prev = predecessor",
        "  size--",
        "  return node.element",
    };
    static final String[] REMOVE_VALUE = {
        "walk = header.next",
        "while walk != trailer:",
        "    if walk.element.equals(e):",
        "        remove(walk); return true",
        "    walk = walk.next",
        "return false",
        "remove(node):",
        "  predecessor = node.prev",
        "  successor = node.next",
        "  predecessor.next = successor",
        "  successor.prev = predecessor",
        "  size--",
    };
    static final String[] SEARCH = {
        "walk = header.next; index = 0",
        "while walk != trailer:",
        "    if walk.element.equals(e): return index",
        "    walk = walk.next; index++",
        "return -1",
    };
    static final String[] TRAVERSE = {
        "walk = header.next",
        "while walk != trailer:",
        "    visit(walk.element)",
        "    walk = walk.next",
    };
    static final String[] REVERSE = {
        "walk = header.next",
        "while walk != trailer:",
        "    swap(walk.next, walk.prev)",
        "    walk = walk.prev      // the old next",
        "first = header.next; last = trailer.prev",
        "header.next = last; last.prev = header",
        "trailer.prev = first; first.next = trailer",
    };

    // ---------------------------------------------------------------- StructureView

    @Override
    public ListKind kind() {
        return ListKind.DOUBLY;
    }

    @Override
    public Linkable chainStart() {
        return header;
    }

    @Override
    public Map<String, Linkable> fieldPointers() {
        Map<String, Linkable> m = new LinkedHashMap<>();
        m.put("header", header);
        m.put("trailer", trailer);
        return m;
    }

    @Override
    public boolean hasPrevLinks() {
        return true;
    }

    private String name(Node<E> n) {
        if (n == header) return "header";
        if (n == trailer) return "trailer";
        return val(n);
    }

    // ---------------------------------------------------------------- access methods

    @Override
    public OperationRun first() {
        rec.begin("first()", "O(1)", FIRST);
        if (isEmpty()) {
            rec.result(null);
            rec.done(1, "The list is empty (header.next is trailer), so first() returns null.");
            return rec.end();
        }
        Node<E> first = header.getNext();
        rec.result(first.getElement());
        rec.doneFound(2, "The first element is just after the header: " + val(first) + ". O(1).", first);
        return rec.end();
    }

    @Override
    public OperationRun last() {
        rec.begin("last()", "O(1)", LAST);
        if (isEmpty()) {
            rec.result(null);
            rec.done(1, "The list is empty (trailer.prev is header), so last() returns null.");
            return rec.end();
        }
        Node<E> last = trailer.getPrev();
        rec.result(last.getElement());
        rec.doneFound(2, "The last element is just before the trailer: " + val(last) + ". O(1).", last);
        return rec.end();
    }

    // ---------------------------------------------------------------- public update methods

    @Override
    public OperationRun addFirst(E e) {
        rec.begin("addFirst(" + e + ")", "O(1)", ADD_FIRST);
        if (isFull()) return fail(fullMessage());
        rec.step(1, "Place it just after the header: between header and " + name(header.getNext()) + ".",
                "predecessor", header, "successor", header.getNext());
        addBetween(e, header, header.getNext(), 2);
        rec.done(5, "Done. size = " + size + ". Thanks to the sentinels, an empty list needs no special case. O(1).");
        return rec.end();
    }

    @Override
    public OperationRun addLast(E e) {
        rec.begin("addLast(" + e + ")", "O(1)", ADD_LAST);
        if (isFull()) return fail(fullMessage());
        rec.step(1, "Place it just before the trailer: between " + name(trailer.getPrev()) + " and trailer.",
                "predecessor", trailer.getPrev(), "successor", trailer);
        addBetween(e, trailer.getPrev(), trailer, 2);
        rec.done(5, "Done. size = " + size + ". O(1): trailer.prev gives us the last node directly.");
        return rec.end();
    }

    @Override
    public OperationRun removeFirst() {
        rec.begin("removeFirst()", "O(1)", REMOVE_FIRST);
        if (isEmpty()) {
            rec.error(1, "The list is empty (header.next is trailer). removeFirst() returns null.");
            return rec.end();
        }
        Node<E> node = header.getNext();
        rec.found(2, "The first element is beyond the header: remove(" + val(node) + ").", node, "node", node);
        E answer = remove(node, 3);
        rec.result(answer);
        rec.done(8, "Return " + answer + ". O(1).");
        return rec.end();
    }

    @Override
    public OperationRun removeLast() {
        rec.begin("removeLast()", "O(1)", REMOVE_LAST);
        if (isEmpty()) {
            rec.error(1, "The list is empty (trailer.prev is header). removeLast() returns null.");
            return rec.end();
        }
        Node<E> node = trailer.getPrev();
        rec.found(2, "The last element is before the trailer: remove(" + val(node)
                + "). No walking needed, the prev link takes us straight there.", node, "node", node);
        E answer = remove(node, 3);
        rec.result(answer);
        rec.done(8, "Return " + answer + ". O(1), compared with O(n) for a singly linked list.");
        return rec.end();
    }

    // ---------------------------------------------------------------- private update methods

    /** Adds element e between the given nodes. Records the addBetween lines starting at the given line. */
    private void addBetween(E e, Node<E> predecessor, Node<E> successor, int line) {
        // create and link a new node
        Node<E> newest = new Node<>(e, predecessor, successor);
        rec.step(line, "Create the new node with prev = " + name(predecessor) + " and next = " + name(successor)
                + ". The neighbours do not point to it yet.",
                "predecessor", predecessor, "successor", successor, "newest", newest);
        predecessor.setNext(newest);
        rec.step(line + 1, "predecessor.next = newest: walking forward now reaches the new node.",
                "predecessor", predecessor, "successor", successor, "newest", newest);
        successor.setPrev(newest);
        rec.step(line + 2, "successor.prev = newest: walking backward reaches it too.",
                "predecessor", predecessor, "successor", successor, "newest", newest);
        size++;
    }

    /** Removes the given node from the list and returns its element. Records the remove lines from the given line. */
    private E remove(Node<E> node, int line) {
        Node<E> predecessor = node.getPrev();
        Node<E> successor = node.getNext();
        rec.found(line + 1, "Removing " + val(node) + ". predecessor = " + name(predecessor) + " and successor = "
                + name(successor) + " are its neighbours.", node,
                "node", node, "predecessor", predecessor, "successor", successor);
        predecessor.setNext(successor);
        rec.removed(line + 2, "predecessor.next = successor: walking forward now skips " + val(node) + ".", node,
                "node", node, "predecessor", predecessor, "successor", successor);
        successor.setPrev(predecessor);
        rec.removed(line + 3, "successor.prev = predecessor: walking backward skips it too. The node is unlinked.",
                node, "node", node, "predecessor", predecessor, "successor", successor);
        size--;
        return node.getElement();
    }

    // ---------------------------------------------------------------- extra operations

    @Override
    public OperationRun add(int i, E e) {
        rec.begin("add(" + i + ", " + e + ")", "O(n)", ADD_AT);
        if (i < 0 || i > size) {
            return fail("Index " + i + " is out of range. You can insert at positions 0 to " + size + ".");
        }
        if (isFull()) return fail(fullMessage());

        Node<E> walk;
        if (i <= size / 2) {
            walk = header.getNext();
            rec.step(2, "Index " + i + " is in the front half, so walk forward from header.next.", "walk", walk);
            for (int k = 1; k <= i; k++) {
                walk = walk.getNext();
                rec.step(3, "walk = walk.next (" + plural(k, "move") + ").", "walk", walk);
            }
        } else {
            walk = trailer;
            rec.step(5, "Index " + i + " is in the back half, so start from trailer and walk backward. "
                    + "That is the doubly linked list's advantage.", "walk", walk);
            for (int k = 1; k <= size - i; k++) {
                walk = walk.getPrev();
                rec.step(6, "walk = walk.prev (" + plural(k, "move") + ").", "walk", walk);
            }
        }
        rec.step(7, "The new node goes between " + name(walk.getPrev()) + " and " + name(walk) + ".",
                "predecessor", walk.getPrev(), "successor", walk);
        addBetween(e, walk.getPrev(), walk, 8);
        rec.done(11, "Done. size = " + size + ". At most size/2 moves, still O(n) in the worst case.");
        return rec.end();
    }

    @Override
    public OperationRun remove(int i) {
        rec.begin("remove(" + i + ")", "O(n)", REMOVE_AT);
        if (isEmpty() || i < 0 || i >= size) {
            return fail(isEmpty() ? "The list is empty, so there is no index " + i + "."
                    : "Index " + i + " is out of range. Valid indexes are 0 to " + (size - 1) + ".");
        }
        Node<E> walk;
        if (i < size / 2) {
            walk = header.getNext();
            rec.step(2, "Index " + i + " is in the front half, so walk forward from header.next.", "walk", walk);
            for (int k = 1; k <= i; k++) {
                walk = walk.getNext();
                rec.step(3, "walk = walk.next (" + plural(k, "move") + ").", "walk", walk);
            }
        } else {
            walk = trailer.getPrev();
            rec.step(5, "Index " + i + " is in the back half, so walk backward from trailer.prev.", "walk", walk);
            for (int k = 1; k <= size - 1 - i; k++) {
                walk = walk.getPrev();
                rec.step(6, "walk = walk.prev (" + plural(k, "move") + ").", "walk", walk);
            }
        }
        E answer = remove(walk, 8);
        rec.result(answer);
        rec.done(13, "Return " + answer + ". size = " + size + ".");
        return rec.end();
    }

    @Override
    public OperationRun removeValue(E e) {
        rec.begin("removeValue(" + e + ")", "O(n)", REMOVE_VALUE);
        Node<E> walk = header.getNext();
        rec.step(1, "Start at the first real node, header.next.", "walk", walk);
        while (walk != trailer) {
            if (walk.getElement().equals(e)) {
                rec.found(4, "walk holds " + e + ", so remove(walk).", walk, "walk", walk);
                remove(walk, 8);
                rec.result(true);
                rec.done(4, "Removed " + e + ". size = " + size + ". Returns true.");
                return rec.end();
            }
            rec.step(3, val(walk) + " is not " + e + ".", "walk", walk);
            walk = walk.getNext();
            rec.step(5, "walk = walk.next.", "walk", walk);
        }
        rec.result(false);
        rec.error(6, "walk reached trailer: " + e + " is not in the list. Returns false.", "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun search(E e) {
        rec.begin("search(" + e + ")", "O(n)", SEARCH);
        Node<E> walk = header.getNext();
        int index = 0;
        rec.step(1, "Start at header.next, index 0.", "walk", walk);
        while (walk != trailer) {
            if (walk.getElement().equals(e)) {
                rec.result(index);
                rec.doneFound(3, "Found " + e + " at index " + index + " after "
                        + plural(index + 1, "comparison") + ". Returns " + index + ".", walk, "walk", walk);
                return rec.end();
            }
            rec.step(3, val(walk) + " is not " + e + ".", "walk", walk);
            walk = walk.getNext();
            index++;
            rec.step(4, "walk = walk.next, index = " + index + ".", "walk", walk);
        }
        rec.result(-1);
        rec.done(5, "walk reached trailer: " + e + " is not in the list. Returns -1. O(n).", "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun traverse() {
        rec.begin("traverse()", "O(n)", TRAVERSE);
        Node<E> walk = header.getNext();
        List<String> visited = new ArrayList<>();
        rec.step(1, "Start at header.next. The sentinels hold no data, so they are not visited.", "walk", walk);
        while (walk != trailer) {
            visited.add(val(walk));
            rec.found(3, "Visit " + val(walk) + ". Visited so far: " + visited, walk, "walk", walk);
            walk = walk.getNext();
            rec.step(4, "walk = walk.next.", "walk", walk);
        }
        rec.done(2, "walk is trailer, so we stop. Visited " + plural(visited.size(), "node") + ": " + visited + ".",
                "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun reverse() {
        rec.begin("reverse()", "O(n)", REVERSE);
        Node<E> walk = header.getNext();
        rec.step(1, "In a doubly linked list, reversing means swapping next and prev in every real node.",
                "walk", walk);
        while (walk != trailer) {
            Node<E> oldNext = walk.getNext();
            walk.setNext(walk.getPrev());
            walk.setPrev(oldNext);
            rec.step(3, "Swap next and prev of " + val(walk) + ".", "walk", walk);
            walk = walk.getPrev();
            rec.step(4, "walk = walk.prev, which is the old next.", "walk", walk);
        }
        if (size > 0) {
            Node<E> first = header.getNext();
            Node<E> last = trailer.getPrev();
            rec.step(5, "Now fix the sentinels. first = " + val(first) + ", last = " + val(last) + ".",
                    "first", first, "last", last);
            header.setNext(last);
            last.setPrev(header);
            rec.step(6, "header.next = last and last.prev = header.", "first", first, "last", last);
            trailer.setPrev(first);
            first.setNext(trailer);
            rec.step(7, "trailer.prev = first and first.next = trailer.", "first", first, "last", last);
        }
        rec.done(7, "Done. Every node was visited once: O(n).");
        return rec.end();
    }

    // ---------------------------------------------------------------- helpers

    @Override
    public List<E> toList() {
        List<E> out = new ArrayList<>();
        for (Node<E> n = header.getNext(); n != trailer; n = n.getNext()) out.add(n.getElement());
        return out;
    }

    @Override
    void checkInvariants() {
        if (header.getPrev() != null || trailer.getNext() != null) {
            throw new IllegalStateException("sentinel has an outer link");
        }
        int count = 0;
        for (Node<E> n = header; n != trailer; n = n.getNext()) {
            if (n.getNext() == null) throw new IllegalStateException("chain ends before trailer");
            if (n.getNext().getPrev() != n) throw new IllegalStateException("prev link does not mirror next link");
            if (n != header) count++;
            if (count > MAX_SIZE + 1) throw new IllegalStateException("cycle in doubly linked list");
        }
        if (count != size) throw new IllegalStateException("size " + size + " but counted " + count);
    }
}
