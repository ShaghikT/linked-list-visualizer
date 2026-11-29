package linkedlistviz.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import linkedlistviz.step.Linkable;
import linkedlistviz.step.OperationRun;

/**
 * Singly linked list, following the lecture implementation (head, tail and size).
 * The only additions are the rec.* calls, which record a step for the animation.
 */
public final class SinglyLinkedList<E> extends VisualLinkedList<E> {

    //---------------- nested Node class ----------------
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

    // instance variables of the SinglyLinkedList
    private Node<E> head = null;            // head node of the list (or null if empty)
    private Node<E> tail = null;            // last node of the list (or null if empty)

    public SinglyLinkedList() { }           // constructs an initially empty list

    // ---------------------------------------------------------------- pseudocode shown in the UI

    static final String[] FIRST = {
        "if isEmpty(): return null",
        "return head.element",
    };
    static final String[] LAST = {
        "if isEmpty(): return null",
        "return tail.element",
    };
    static final String[] ADD_FIRST = {
        "newest = new Node(e)",
        "newest.next = head",
        "head = newest",
        "if size == 0: tail = head",
        "size++",
    };
    static final String[] ADD_LAST = {
        "newest = new Node(e, null)",
        "if isEmpty(): head = newest",
        "else: tail.next = newest",
        "tail = newest",
        "size++",
    };
    static final String[] REMOVE_FIRST = {
        "if isEmpty(): return null",
        "answer = head.element",
        "head = head.next",
        "size--",
        "if size == 0: tail = null",
        "return answer",
    };
    static final String[] REMOVE_LAST = {
        "if isEmpty(): return null",
        "if size == 1: return removeFirst()",
        "walk = head",
        "while walk.next != tail: walk = walk.next",
        "answer = tail.element",
        "walk.next = null",
        "tail = walk",
        "size--",
        "return answer",
    };
    static final String[] ADD_AT = {
        "if i == 0: return addFirst(e)",
        "if i == size: return addLast(e)",
        "walk = head",
        "repeat i - 1 times: walk = walk.next",
        "newest = new Node(e)",
        "newest.next = walk.next",
        "walk.next = newest",
        "size++",
    };
    static final String[] REMOVE_AT = {
        "if i == 0: return removeFirst()",
        "walk = head",
        "repeat i - 1 times: walk = walk.next",
        "old = walk.next",
        "walk.next = old.next",
        "if old == tail: tail = walk",
        "size--",
        "return old.element",
    };
    static final String[] REMOVE_VALUE = {
        "if isEmpty(): return false",
        "if head.element.equals(e):",
        "    removeFirst(); return true",
        "walk = head",
        "while walk.next != null and",
        "      !walk.next.element.equals(e):",
        "    walk = walk.next",
        "if walk.next == null: return false",
        "old = walk.next",
        "walk.next = old.next",
        "if old == tail: tail = walk",
        "size--; return true",
    };
    static final String[] SEARCH = {
        "walk = head; index = 0",
        "while walk != null:",
        "    if walk.element.equals(e): return index",
        "    walk = walk.next; index++",
        "return -1",
    };
    static final String[] TRAVERSE = {
        "walk = head",
        "while walk != null:",
        "    visit(walk.element)",
        "    walk = walk.next",
    };
    static final String[] REVERSE = {
        "prev = null; curr = head",
        "tail = head",
        "while curr != null:",
        "    next = curr.next",
        "    curr.next = prev",
        "    prev = curr",
        "    curr = next",
        "head = prev",
    };

    // ---------------------------------------------------------------- StructureView

    @Override
    public ListKind kind() {
        return ListKind.SINGLY;
    }

    @Override
    public Linkable chainStart() {
        return head;
    }

    @Override
    public Map<String, Linkable> fieldPointers() {
        Map<String, Linkable> m = new LinkedHashMap<>();
        m.put("head", head);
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
            rec.done(1, "The list is empty, so first() returns null.");
            return rec.end();
        }
        rec.result(head.getElement());
        rec.doneFound(2, "first() returns " + val(head) + " without removing it. head points straight at it: O(1).",
                head);
        return rec.end();
    }

    @Override
    public OperationRun last() {
        rec.begin("last()", "O(1)", LAST);
        if (isEmpty()) {
            rec.result(null);
            rec.done(1, "The list is empty, so last() returns null.");
            return rec.end();
        }
        rec.result(tail.getElement());
        rec.doneFound(2, "last() returns " + val(tail) + " without removing it. The tail reference makes this O(1).",
                tail);
        return rec.end();
    }

    // ---------------------------------------------------------------- update methods

    @Override
    public OperationRun addFirst(E e) {
        rec.begin("addFirst(" + e + ")", "O(1)", ADD_FIRST);
        if (isFull()) return fail(fullMessage());
        Node<E> newest = new Node<>(e, null);
        rec.step(1, "Create a new node holding " + e + ". Nothing points to it yet.", "newest", newest);
        newest.setNext(head);
        rec.step(2, head == null
                ? "The list is empty, so newest.next stays null."
                : "newest.next = head: the new node points at the current first node (" + val(head) + ").",
                "newest", newest);
        head = newest;
        rec.step(3, "head = newest: the new node is now the first node.", "newest", newest);
        if (size == 0) {
            tail = head;
            rec.step(4, "Special case: it is the only node, so tail points to it too.", "newest", newest);
        }
        size++;
        rec.done(5, "Done. size = " + size + ". No walking was needed, so addFirst is O(1).");
        return rec.end();
    }

    @Override
    public OperationRun addLast(E e) {
        rec.begin("addLast(" + e + ")", "O(1)", ADD_LAST);
        if (isFull()) return fail(fullMessage());
        Node<E> newest = new Node<>(e, null);
        rec.step(1, "Create a new node holding " + e + ". It will be the tail, so its next is null.",
                "newest", newest);
        if (isEmpty()) {
            head = newest;
            rec.step(2, "Special case: the list was empty, so head = newest.", "newest", newest);
        } else {
            tail.setNext(newest);
            rec.step(3, "tail.next = newest: the old last node (" + val(tail) + ") now points to the new node.",
                    "newest", newest);
        }
        tail = newest;
        rec.step(4, "tail = newest: thanks to the tail reference we never had to walk the list.", "newest", newest);
        size++;
        rec.done(5, "Done. size = " + size + ". addLast is O(1) because we keep a tail reference.");
        return rec.end();
    }

    @Override
    public OperationRun removeFirst() {
        rec.begin("removeFirst()", "O(1)", REMOVE_FIRST);
        if (isEmpty()) {
            rec.error(1, "The list is empty, so there is nothing to remove. removeFirst() returns null.");
            return rec.end();
        }
        Node<E> oldHead = head;             // kept only so the drawing can show the node leaving
        E answer = head.getElement();
        rec.found(2, "answer = head.element: remember " + answer + " so we can return it.", oldHead);
        head = head.getNext();
        rec.removed(3, "head = head.next: head skips to " + val(head) + ". Nothing points to the old first node now.",
                oldHead);
        size--;
        if (size == 0) {
            tail = null;
            rec.removed(5, "Special case: the list is now empty, so tail = null too.", oldHead);
        }
        rec.result(answer);
        rec.done(6, "Return " + answer + ". The unreachable node is garbage collected. O(1).");
        return rec.end();
    }

    @Override
    public OperationRun removeLast() {
        rec.begin("removeLast()", "O(n)", REMOVE_LAST);
        if (isEmpty()) {
            rec.error(1, "The list is empty, so there is nothing to remove. removeLast() returns null.");
            return rec.end();
        }
        if (size == 1) return removeFirst();

        Node<E> walk = head;
        rec.step(3, "We must find the node BEFORE tail, and a singly linked list can only walk forward from head.",
                "walk", walk);
        int moves = 0;
        while (walk.getNext() != tail) {
            walk = walk.getNext();
            moves++;
            rec.step(4, "walk.next is not tail yet, so walk = walk.next (now at " + val(walk) + ").", "walk", walk);
        }
        Node<E> oldTail = tail;
        E answer = tail.getElement();
        rec.found(5, "walk.next is tail, so walk is the second-to-last node. answer = " + answer + ".", oldTail,
                "walk", walk);
        walk.setNext(null);
        rec.removed(6, "walk.next = null: cut the last node off.", oldTail, "walk", walk);
        tail = walk;
        rec.removed(7, "tail = walk: " + val(walk) + " is the new last node.", oldTail, "walk", walk);
        size--;
        rec.result(answer);
        rec.done(9, "Return " + answer + ". The walk took " + plural(moves + 1, "step")
                + ". This is why the lecture says removing from the tail of a singly linked list is not efficient.");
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
        Node<E> walk = head;
        rec.step(3, "Start at head. We need the node just before position " + i + ", at index " + (i - 1) + ".",
                "walk", walk);
        for (int k = 1; k <= i - 1; k++) {
            walk = walk.getNext();
            rec.step(4, "walk = walk.next: walk is now at index " + k + " (" + val(walk) + ").", "walk", walk);
        }
        Node<E> newest = new Node<>(e, null);
        rec.step(5, "Create the new node holding " + e + ".", "walk", walk, "newest", newest);
        newest.setNext(walk.getNext());
        rec.step(6, "newest.next = walk.next: link the new node to " + val(walk.getNext())
                + " FIRST, so the rest of the list is not lost.", "walk", walk, "newest", newest);
        walk.setNext(newest);
        rec.step(7, "walk.next = newest: the new node is now at index " + i + ".", "walk", walk, "newest", newest);
        size++;
        rec.done(8, "Done. size = " + size + ". We walked " + plural(i - 1, "step") + ", so add(i, e) is O(n).");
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
        Node<E> walk = head;
        rec.step(2, "Start at head. We need the node before index " + i + ".", "walk", walk);
        for (int k = 1; k <= i - 1; k++) {
            walk = walk.getNext();
            rec.step(3, "walk = walk.next: walk is now at index " + k + " (" + val(walk) + ").", "walk", walk);
        }
        Node<E> old = walk.getNext();
        rec.found(4, "old = walk.next: this is the node at index " + i + " (" + val(old) + ").", old,
                "walk", walk, "old", old);
        walk.setNext(old.getNext());
        rec.removed(5, "walk.next = old.next: the list now skips over " + val(old) + ".", old,
                "walk", walk, "old", old);
        if (old == tail) {
            tail = walk;
            rec.removed(6, "We removed the last node, so tail = walk.", old, "walk", walk, "old", old);
        }
        size--;
        rec.result(old.getElement());
        rec.done(8, "Return " + old.getElement() + ". size = " + size + ". O(n) because of the walk.");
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
        if (head.getElement().equals(e)) {
            Node<E> old = head;
            rec.found(2, "The first node already holds " + e + ", so this is just removeFirst().", old, "old", old);
            head = head.getNext();
            size--;
            if (size == 0) tail = null;
            rec.removed(3, "head = head.next" + (size == 0 ? " (and tail = null, the list is now empty)." : "."),
                    old, "old", old);
            rec.result(true);
            rec.done(3, "Removed " + e + ". Returns true.");
            return rec.end();
        }
        Node<E> walk = head;
        rec.step(4, "We look one node ahead (walk.next) so that walk stops on the node BEFORE the match.",
                "walk", walk);
        while (walk.getNext() != null && !walk.getNext().getElement().equals(e)) {
            rec.step(5, "walk.next holds " + val(walk.getNext()) + ", not " + e + ".", "walk", walk);
            walk = walk.getNext();
            rec.step(7, "walk = walk.next (now at " + val(walk) + ").", "walk", walk);
        }
        if (walk.getNext() == null) {
            rec.result(false);
            rec.error(8, "walk.next is null: we reached the end without finding " + e + ". Returns false.",
                    "walk", walk);
            return rec.end();
        }
        Node<E> old = walk.getNext();
        rec.found(9, "walk.next holds " + e + ". old = walk.next.", old, "walk", walk, "old", old);
        walk.setNext(old.getNext());
        rec.removed(10, "walk.next = old.next: skip over the node holding " + e + ".", old,
                "walk", walk, "old", old);
        if (old == tail) {
            tail = walk;
            rec.removed(11, "It was the last node, so tail = walk.", old, "walk", walk, "old", old);
        }
        size--;
        rec.result(true);
        rec.done(12, "Removed " + e + ". size = " + size + ". Returns true.");
        return rec.end();
    }

    @Override
    public OperationRun search(E e) {
        rec.begin("search(" + e + ")", "O(n)", SEARCH);
        Node<E> walk = head;
        int index = 0;
        rec.step(1, "Start at head, index 0. A linked list has no random access, so we check nodes one by one.",
                "walk", walk);
        while (walk != null) {
            if (walk.getElement().equals(e)) {
                rec.result(index);
                rec.doneFound(3, "Found " + e + " at index " + index + " after " + plural(index + 1, "comparison")
                        + ". Returns " + index + ".", walk, "walk", walk);
                return rec.end();
            }
            rec.step(3, val(walk) + " is not " + e + ".", "walk", walk);
            walk = walk.getNext();
            index++;
            rec.step(4, "walk = walk.next, index = " + index + ".", "walk", walk);
        }
        rec.result(-1);
        rec.done(5, "walk is null: " + e + " is not in the list. Returns -1 after checking every node. O(n).",
                "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun traverse() {
        rec.begin("traverse()", "O(n)", TRAVERSE);
        Node<E> walk = head;
        List<String> visited = new ArrayList<>();
        rec.step(1, "Start at head.", "walk", walk);
        while (walk != null) {
            visited.add(val(walk));
            rec.found(3, "Visit " + val(walk) + ". Visited so far: " + visited, walk, "walk", walk);
            walk = walk.getNext();
            rec.step(4, "walk = walk.next.", "walk", walk);
        }
        rec.done(2, "walk is null, so the traversal stops. Visited " + plural(visited.size(), "node") + ": "
                + visited + ".", "walk", walk);
        return rec.end();
    }

    @Override
    public OperationRun reverse() {
        rec.begin("reverse()", "O(n)", REVERSE);
        Node<E> prev = null;
        Node<E> curr = head;
        rec.step(1, "Three pointers: prev (already reversed part), curr (node being flipped), next (the rest).",
                "prev", prev, "curr", curr);
        tail = head;
        rec.step(2, "The first node will end up last, so tail = head.", "prev", prev, "curr", curr);
        while (curr != null) {
            Node<E> next = curr.getNext();
            rec.step(4, "next = curr.next: save the rest of the list before we break the link.",
                    "prev", prev, "curr", curr, "next", next);
            curr.setNext(prev);
            rec.step(5, "curr.next = prev: " + val(curr) + " now points backward to " + val(prev) + ".",
                    "prev", prev, "curr", curr, "next", next);
            prev = curr;
            curr = next;
            rec.step(7, "Move both pointers one node forward: prev = curr, curr = next.",
                    "prev", prev, "curr", curr);
        }
        head = prev;
        rec.done(8, "curr is null, so every link is flipped. head = prev. One pass: O(n), no extra list needed.");
        return rec.end();
    }

    // ---------------------------------------------------------------- helpers

    @Override
    public List<E> toList() {
        List<E> out = new ArrayList<>();
        for (Node<E> n = head; n != null; n = n.getNext()) out.add(n.getElement());
        return out;
    }

    @Override
    void checkInvariants() {
        int count = 0;
        Node<E> lastSeen = null;
        for (Node<E> n = head; n != null; n = n.getNext()) {
            lastSeen = n;
            if (++count > MAX_SIZE + 1) throw new IllegalStateException("cycle in singly linked list");
        }
        if (count != size) throw new IllegalStateException("size " + size + " but counted " + count);
        if (lastSeen != tail) throw new IllegalStateException("tail is not the last node");
        if (size == 0 && (head != null || tail != null)) throw new IllegalStateException("empty list with pointers");
    }
}
