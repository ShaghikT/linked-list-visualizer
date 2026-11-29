package linkedlistviz.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import linkedlistviz.step.Linkable;
import linkedlistviz.step.OperationRun;

/**
 * Circularly linked list, following the lecture implementation: we store tail but not head,
 * because the head is always tail.next.
 * The only additions are the rec.* calls, which record a step for the animation.
 */
public final class CircularlyLinkedList<E> extends VisualLinkedList<E> {

    //---------------- nested Node class (identical to that of the SinglyLinkedList) ----------------
    private static class Node<E> implements Linkable {
        private final E element;            // reference to the element stored at this node
        private Node<E> next;               // reference to the subsequent node in the list
        private final int id = VisualLinkedList.newId();   // only used by the visualizer

        public Node(E e, Node<E> n) {
            element = e;
            next = n;
        }

        public E getElement() { return element; }

        public Node<E> getNext() { return next; }

        public void setNext(Node<E> n) { next = n; }

        // what the visualizer reads
        @Override public int id() { return id; }

        @Override public String label() { return String.valueOf(element); }

        @Override public Linkable nextLink() { return next; }

        @Override public Linkable prevLink() { return null; }

        @Override public boolean isSentinel() { return false; }
    } //----------- end of nested Node class -----------

    // instance variables of the CircularlyLinkedList
    private Node<E> tail = null;            // we store tail (but not head)

    public CircularlyLinkedList() { }       // constructs an initially empty list

    // ---------------------------------------------------------------- pseudocode shown in the UI

    static final String[] FIRST = {
        "if isEmpty(): return null",
        "return tail.next.element  // the head",
    };
    static final String[] LAST = {
        "if isEmpty(): return null",
        "return tail.element",
    };
    static final String[] ROTATE = {
        "if tail != null:",
        "    tail = tail.next",
    };
    static final String[] ADD_FIRST = {
        "if size == 0:",
        "    tail = new Node(e, null)",
        "    tail.next = tail      // link to itself",
        "else:",
        "    newest = new Node(e, tail.next)",
        "    tail.next = newest",
        "size++",
    };
    static final String[] ADD_LAST = {
        "addFirst(e)        // right after tail",
        "tail = tail.next   // now it is the tail",
    };
    static final String[] REMOVE_FIRST = {
        "if isEmpty(): return null",
        "head = tail.next",
        "if head == tail: tail = null  // only node",
        "else: tail.next = head.next",
        "size--",
        "return head.element",
    };
    static final String[] REMOVE_LAST = {
        "if isEmpty(): return null",
        "if size == 1: return removeFirst()",
        "walk = tail.next",
        "while walk.next != tail: walk = walk.next",
        "answer = tail.element",
        "walk.next = tail.next",
        "tail = walk",
        "size--",
        "return answer",
    };
    static final String[] ADD_AT = {
        "if i == 0: return addFirst(e)",
        "if i == size: return addLast(e)",
        "walk = tail.next          // the head",
        "repeat i - 1 times: walk = walk.next",
        "newest = new Node(e, walk.next)",
        "walk.next = newest",
        "size++",
    };
    static final String[] REMOVE_AT = {
        "if i == 0: return removeFirst()",
        "walk = tail.next",
        "repeat i - 1 times: walk = walk.next",
        "old = walk.next",
        "walk.next = old.next",
        "if old == tail: tail = walk",
        "size--",
        "return old.element",
    };
    static final String[] REMOVE_VALUE = {
        "if isEmpty(): return false",
        "prev = tail; curr = tail.next",
        "repeat size times:",
        "    if curr.element.equals(e):",
        "        if size == 1: tail = null",
        "        else: prev.next = curr.next",
        "              if curr == tail: tail = prev",
        "        size--; return true",
        "    prev = curr; curr = curr.next",
        "return false",
    };
    static final String[] SEARCH = {
        "walk = tail.next; index = 0",
        "repeat size times:",
        "    if walk.element.equals(e): return index",
        "    walk = walk.next; index++",
        "return -1",
    };
    static final String[] TRAVERSE = {
        "if isEmpty(): return",
        "walk = tail.next",
        "do:",
        "    visit(walk.element)",
        "    walk = walk.next",
        "while walk != tail.next",
    };
    static final String[] REVERSE = {
        "if size <= 1: return",
        "prev = tail; curr = tail.next; first = curr",
        "repeat size times:",
        "    next = curr.next",
        "    curr.next = prev",
        "    prev = curr; curr = next",
        "tail = first",
    };

    // ---------------------------------------------------------------- StructureView

    @Override
    public ListKind kind() {
        return ListKind.CIRCULAR;
    }

    @Override
    public Linkable chainStart() {
        return tail == null ? null : tail.getNext();
    }

    @Override
    public Map<String, Linkable> fieldPointers() {
        Map<String, Linkable> m = new LinkedHashMap<>();
        m.put("tail", tail);
        return m;
    }

    @Override
    public boolean hasPrevLinks() {
        return false;
    }

    // ---------------------------------------------------------------- access methods

    @Override
    public OperationRun first() {
        rec.begin("first()", "O(1)", FIRST);
        if (isEmpty()) {
            rec.result(null);
            rec.done(1, "The list is empty (tail is null), so first() returns null.");
            return rec.end();
        }
        rec.result(tail.getNext().getElement());
        rec.doneFound(2, "The head is *after* the tail: tail.next holds " + val(tail.getNext()) + ". O(1).",
                tail.getNext());
        return rec.end();
    }

    @Override
    public OperationRun last() {
        rec.begin("last()", "O(1)", LAST);
        if (isEmpty()) {
            rec.result(null);
            rec.done(1, "The list is empty (tail is null), so last() returns null.");
            return rec.end();
        }
        rec.result(tail.getElement());
        rec.doneFound(2, "last() returns " + val(tail) + ", the node tail points to. O(1).", tail);
        return rec.end();
    }

    // ---------------------------------------------------------------- update methods

    @Override
    public OperationRun rotate() {
        rec.begin("rotate()", "O(1)", ROTATE);
        if (tail == null) {
            rec.done(1, "The list is empty, so there is nothing to rotate.");
            return rec.end();
        }
        rec.step(1, "rotate moves the first element to the back without creating or deleting any node.",
                "head", tail.getNext());
        tail = tail.getNext();
        rec.done(2, "tail = tail.next: the old head (" + val(tail) + ") becomes the new tail, and "
                + val(tail.getNext()) + " is the new head. Only one pointer changed: O(1).");
        return rec.end();
    }

    @Override
    public OperationRun addFirst(E e) {
        rec.begin("addFirst(" + e + ")", "O(1)", ADD_FIRST);
        if (isFull()) return fail(fullMessage());
        addFirstSteps(e, false);
        rec.done(7, "Done. The new node sits right after tail, so it is the new head (tail.next). O(1).");
        return rec.end();
    }

    @Override
    public OperationRun addLast(E e) {
        rec.begin("addLast(" + e + ")", "O(1)", ADD_LAST);
        if (isFull()) return fail(fullMessage());
        addFirstSteps(e, true);
        tail = tail.getNext();
        rec.step(2, "tail = tail.next: the new node becomes the tail. That one extra line turns addFirst into addLast.");
        rec.done(2, "Done. size = " + size + ". O(1).");
        return rec.end();
    }

    /**
     * The body of addFirst. When called from addLast, every step is shown on addLast's line 1 ("addFirst(e)").
     */
    private void addFirstSteps(E e, boolean insideAddLast) {
        String prefix = insideAddLast ? "addFirst: " : "";
        if (size == 0) {
            tail = new Node<>(e, null);
            rec.step(insideAddLast ? 1 : 2, prefix + "The list is empty: create the node and make tail point to it.");
            tail.setNext(tail);
            rec.step(insideAddLast ? 1 : 3, prefix + "tail.next = tail: the node links to itself. A circle of one.");
        } else {
            Node<E> newest = new Node<>(e, tail.getNext());
            rec.step(insideAddLast ? 1 : 5, prefix + "Create the new node pointing at the current head ("
                    + val(tail.getNext()) + ").", "newest", newest);
            tail.setNext(newest);
            rec.step(insideAddLast ? 1 : 6, prefix + "tail.next = newest: the circle now passes through the new node.",
                    "newest", newest);
        }
        size++;
    }

    @Override
    public OperationRun removeFirst() {
        rec.begin("removeFirst()", "O(1)", REMOVE_FIRST);
        if (isEmpty()) {
            rec.error(1, "The list is empty (tail is null). removeFirst() returns null.");
            return rec.end();
        }
        Node<E> head = tail.getNext();
        rec.found(2, "head = tail.next (" + val(head) + ").", head, "head", head);
        if (head == tail) {
            tail = null;
            rec.removed(3, "head is also tail, so it must be the only node left. tail = null: the list is empty.",
                    head, "head", head);
        } else {
            tail.setNext(head.getNext());
            rec.removed(4, "tail.next = head.next: the circle now skips the old head.", head, "head", head);
        }
        size--;
        rec.result(head.getElement());
        rec.done(6, "Return " + head.getElement() + ". O(1).");
        return rec.end();
    }

    @Override
    public OperationRun removeLast() {
        rec.begin("removeLast()", "O(n)", REMOVE_LAST);
        if (isEmpty()) {
            rec.error(1, "The list is empty (tail is null). removeLast() returns null.");
            return rec.end();
        }
        if (size == 1) return removeFirst();

        Node<E> walk = tail.getNext();
        rec.step(3, "Like a singly linked list, we must walk around to the node before tail.", "walk", walk);
        int moves = 0;
        while (walk.getNext() != tail) {
            walk = walk.getNext();
            moves++;
            rec.step(4, "walk.next is not tail yet: walk = walk.next (now at " + val(walk) + ").", "walk", walk);
        }
        Node<E> oldTail = tail;
        E answer = tail.getElement();
        rec.found(5, "walk.next is tail. answer = " + answer + ".", oldTail, "walk", walk);
        walk.setNext(tail.getNext());
        rec.removed(6, "walk.next = tail.next: close the circle without the old tail.", oldTail, "walk", walk);
        tail = walk;
        rec.removed(7, "tail = walk.", oldTail, "walk", walk);
        size--;
        rec.result(answer);
        rec.done(9, "Return " + answer + ". The walk took " + plural(moves + 1, "step") + ": O(n).");
        return rec.end();
    }

    // ---------------------------------------------------------------- extra operations

    @Override
    public OperationRun add(int i, E e) {
        String title = "add(" + i + ", " + e + ")";
        if (i < 0 || i > size) {
            rec.begin(title, "O(n)", ADD_AT);
            return fail("Index " + i + " is out of range. You can insert at positions 0 to " + size + ".");
        }
        if (isFull()) {
            rec.begin(title, "O(n)", ADD_AT);
            return fail(fullMessage());
        }
        if (i == 0) return addFirst(e);
        if (i == size) return addLast(e);

        rec.begin(title, "O(n)", ADD_AT);
        Node<E> walk = tail.getNext();
        rec.step(3, "Start at the head (tail.next). We need the node at index " + (i - 1) + ".", "walk", walk);
        for (int k = 1; k <= i - 1; k++) {
            walk = walk.getNext();
            rec.step(4, "walk = walk.next: walk is now at index " + k + " (" + val(walk) + ").", "walk", walk);
        }
        Node<E> newest = new Node<>(e, walk.getNext());
        rec.step(5, "Create the new node pointing at " + val(walk.getNext()) + ".", "walk", walk, "newest", newest);
        walk.setNext(newest);
        rec.step(6, "walk.next = newest: the new node is now at index " + i + ".", "walk", walk, "newest", newest);
        size++;
        rec.done(7, "Done. size = " + size + ". O(n) because of the walk.");
        return rec.end();
    }

    @Override
    public OperationRun remove(int i) {
        String title = "remove(" + i + ")";
        if (isEmpty() || i < 0 || i >= size) {
            rec.begin(title, "O(n)", REMOVE_AT);
            return fail(isEmpty() ? "The list is empty, so there is no index " + i + "."
                    : "Index " + i + " is out of range. Valid indexes are 0 to " + (size - 1) + ".");
        }
        if (i == 0) return removeFirst();

        rec.begin(title, "O(n)", REMOVE_AT);
        Node<E> walk = tail.getNext();
        rec.step(2, "Start at the head (tail.next). We need the node before index " + i + ".", "walk", walk);
        for (int k = 1; k <= i - 1; k++) {
            walk = walk.getNext();
            rec.step(3, "walk = walk.next: walk is now at index " + k + " (" + val(walk) + ").", "walk", walk);
        }
        Node<E> old = walk.getNext();
        rec.found(4, "old = walk.next (" + val(old) + ").", old, "walk", walk, "old", old);
        walk.setNext(old.getNext());
        rec.removed(5, "walk.next = old.next: skip over " + val(old) + ".", old, "walk", walk, "old", old);
        if (old == tail) {
            tail = walk;
            rec.removed(6, "We removed the tail, so tail = walk.", old, "walk", walk, "old", old);
        }
        size--;
        rec.result(old.getElement());
        rec.done(8, "Return " + old.getElement() + ". size = " + size + ".");
        return rec.end();
    }

    @Override
    public OperationRun removeValue(E e) {
        rec.begin("removeValue(" + e + ")", "O(n)", REMOVE_VALUE);
        if (isEmpty()) {
            rec.result(false);
            rec.error(1, "The list is empty, so " + e + " is not in it. Returns false.");
            return rec.end();
        }
        Node<E> prev = tail;
        Node<E> curr = tail.getNext();
        rec.step(2, "Start with prev = tail and curr = head. Because the list is a circle, the head has a "
                + "predecessor too, so no special case is needed.", "prev", prev, "curr", curr);
        for (int k = 0; k < size; k++) {
            if (curr.getElement().equals(e)) {
                rec.found(4, "curr holds " + e + ".", curr, "prev", prev, "curr", curr);
                if (size == 1) {
                    tail = null;
                    rec.removed(5, "It is the only node, so tail = null.", curr, "prev", prev, "curr", curr);
                } else {
                    prev.setNext(curr.getNext());
                    rec.removed(6, "prev.next = curr.next: skip over " + e + ".", curr, "prev", prev, "curr", curr);
                    if (curr == tail) {
                        tail = prev;
                        rec.removed(7, "We removed the tail, so tail = prev.", curr, "prev", prev, "curr", curr);
                    }
                }
                size--;
                rec.result(true);
                rec.done(8, "Removed " + e + ". size = " + size + ". Returns true.");
                return rec.end();
            }
            rec.step(4, val(curr) + " is not " + e + ".", "prev", prev, "curr", curr);
            prev = curr;
            curr = curr.getNext();
            rec.step(9, "prev = curr; curr = curr.next.", "prev", prev, "curr", curr);
        }
        rec.result(false);
        rec.error(10, "We went all the way around (size steps) without finding " + e + ". Returns false.",
                "prev", prev, "curr", curr);
        return rec.end();
    }

    @Override
    public OperationRun search(E e) {
        rec.begin("search(" + e + ")", "O(n)", SEARCH);
        if (isEmpty()) {
            rec.result(-1);
            rec.done(5, "The list is empty, so " + e + " is not in it. Returns -1.");
            return rec.end();
        }
        Node<E> walk = tail.getNext();
        rec.step(1, "Start at the head (tail.next). There is no null at the end, so we count size steps instead.",
                "walk", walk);
        for (int index = 0; index < size; index++) {
            if (walk.getElement().equals(e)) {
                rec.result(index);
                rec.doneFound(3, "Found " + e + " at index " + index + " after "
                        + plural(index + 1, "comparison") + ". Returns " + index + ".", walk, "walk", walk);
                return rec.end();
            }
            rec.step(3, val(walk) + " is not " + e + ".", "walk", walk);
            walk = walk.getNext();
            rec.step(4, "walk = walk.next, index = " + (index + 1) + ".", "walk", walk);
        }
        rec.result(-1);
        rec.done(5, "We are back at the head after " + plural(size, "step") + ": " + e
                + " is not in the list. Returns -1.", "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun traverse() {
        rec.begin("traverse()", "O(n)", TRAVERSE);
        if (isEmpty()) {
            rec.done(1, "The list is empty, nothing to visit.");
            return rec.end();
        }
        Node<E> start = tail.getNext();
        Node<E> walk = start;
        List<String> visited = new ArrayList<>();
        rec.step(2, "Start at the head (tail.next). We stop when we come back to it.", "walk", walk);
        do {
            visited.add(val(walk));
            rec.found(4, "Visit " + val(walk) + ". Visited so far: " + visited, walk, "walk", walk);
            walk = walk.getNext();
            rec.step(5, "walk = walk.next.", "walk", walk);
        } while (walk != start);
        rec.done(6, "walk is back at tail.next, so we have gone all the way around. Visited "
                + plural(visited.size(), "node") + ": " + visited + ".", "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun reverse() {
        rec.begin("reverse()", "O(n)", REVERSE);
        if (size <= 1) {
            rec.done(1, "A list with " + plural(size, "node") + " is already its own reverse.");
            return rec.end();
        }
        Node<E> prev = tail;
        Node<E> curr = tail.getNext();
        Node<E> first = curr;
        rec.step(2, "prev starts at tail (the head's predecessor in the circle). first remembers the old head.",
                "prev", prev, "curr", curr, "first", first);
        for (int k = 0; k < size; k++) {
            Node<E> next = curr.getNext();
            rec.step(4, "next = curr.next: save the rest before breaking the link.",
                    "prev", prev, "curr", curr, "next", next, "first", first);
            curr.setNext(prev);
            rec.step(5, "curr.next = prev: " + val(curr) + " now points backward to " + val(prev) + ".",
                    "prev", prev, "curr", curr, "next", next, "first", first);
            prev = curr;
            curr = next;
            rec.step(6, "prev = curr; curr = next.", "prev", prev, "curr", curr, "first", first);
        }
        tail = first;
        rec.done(7, "All links flipped. The old head is the new tail: tail = first. O(n).");
        return rec.end();
    }

    // ---------------------------------------------------------------- helpers

    @Override
    public List<E> toList() {
        List<E> out = new ArrayList<>();
        if (tail == null) return out;
        Node<E> n = tail.getNext();
        do {
            out.add(n.getElement());
            n = n.getNext();
        } while (n != tail.getNext());
        return out;
    }

    @Override
    void checkInvariants() {
        if (size == 0) {
            if (tail != null) throw new IllegalStateException("empty list but tail is set");
            return;
        }
        if (tail == null) throw new IllegalStateException("non-empty list without tail");
        Node<E> head = tail.getNext();
        Node<E> n = head;
        for (int k = 0; k < size; k++) {
            if (n == null) throw new IllegalStateException("null link in circular list");
            if (k == size - 1 && n != tail) throw new IllegalStateException("tail is not the last node");
            n = n.getNext();
        }
        if (n != head) throw new IllegalStateException("circle does not close after size nodes");
    }
}
