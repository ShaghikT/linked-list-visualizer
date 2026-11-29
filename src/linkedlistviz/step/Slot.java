package linkedlistviz.step;

/** Where a node is drawn: a column, and a row (-1 above the chain, 0 on it, 1 below it). */
public record Slot(int col, int row) {
}
