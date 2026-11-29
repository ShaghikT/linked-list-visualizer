package linkedlistviz.model;

public enum ListKind {
    SINGLY("Singly linked list"),
    DOUBLY("Doubly linked list"),
    CIRCULAR("Circularly linked list");

    private final String label;

    ListKind(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
