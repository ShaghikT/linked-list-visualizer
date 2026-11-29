package linkedlistviz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import linkedlistviz.step.OperationRun;
import linkedlistviz.step.Step;

/**
 * Randomized correctness tests. No JUnit needed: run with
 *   java -cp out linkedlistviz.model.ListTests
 *
 * For each list type, thousands of random operations run side by side with a java.util.ArrayList.
 * After every operation we check: same contents, same return value, internal invariants,
 * and that the last recorded snapshot matches the real list.
 */
public final class ListTests {

    private static final int OPERATIONS = 5000;
    private static int checks = 0;

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        for (ListKind kind : ListKind.values()) {
            runRandom(kind, seed);
            runEdgeCases(kind);
            System.out.println("PASS  " + kind);
        }
        System.out.println("All tests passed (" + checks + " checks).");
    }

    private static void runRandom(ListKind kind, long seed) {
        Random rnd = new Random(seed);
        VisualLinkedList<Integer> list = VisualLinkedList.create(kind);
        List<Integer> ref = new ArrayList<>();
        int opCount = 13;   // 0-9 below, 10 first, 11 last, 12 rotate

        for (int n = 0; n < OPERATIONS; n++) {
            int op = rnd.nextInt(opCount);
            int value = rnd.nextInt(20);                 // small range so search and removeValue often hit
            int index = rnd.nextInt(ref.size() + 3) - 1; // sometimes out of range on purpose
            boolean full = ref.size() >= VisualLinkedList.MAX_SIZE;
            if (op == 12 && kind != ListKind.CIRCULAR) op = 10;
            OperationRun run;
            Object expected;
            boolean checkResult = true;

            switch (op) {
                case 0 -> {
                    run = list.addFirst(value);
                    expected = null;
                    checkResult = false;
                    if (!full) ref.add(0, value);
                }
                case 1 -> {
                    run = list.addLast(value);
                    expected = null;
                    checkResult = false;
                    if (!full) ref.add(value);
                }
                case 2 -> {
                    run = list.add(index, value);
                    expected = null;
                    checkResult = false;
                    if (!full && index >= 0 && index <= ref.size()) ref.add(index, value);
                }
                case 3 -> {
                    run = list.removeFirst();
                    expected = ref.isEmpty() ? null : ref.remove(0);
                }
                case 4 -> {
                    run = list.removeLast();
                    expected = ref.isEmpty() ? null : ref.remove(ref.size() - 1);
                }
                case 5 -> {
                    run = list.remove(index);
                    boolean ok = index >= 0 && index < ref.size();
                    expected = ok ? ref.remove(index) : null;
                }
                case 6 -> {
                    run = list.removeValue(value);
                    expected = ref.remove(Integer.valueOf(value));
                }
                case 7 -> {
                    run = list.search(value);
                    expected = ref.indexOf(value);
                }
                case 8 -> {
                    run = list.traverse();
                    expected = null;
                    checkResult = false;
                }
                case 9 -> {
                    run = list.reverse();
                    expected = null;
                    checkResult = false;
                    java.util.Collections.reverse(ref);
                }
                case 10 -> {
                    run = list.first();
                    expected = ref.isEmpty() ? null : ref.get(0);
                }
                case 11 -> {
                    run = list.last();
                    expected = ref.isEmpty() ? null : ref.get(ref.size() - 1);
                }
                default -> {
                    run = list.rotate();
                    expected = null;
                    checkResult = false;
                    if (!ref.isEmpty()) ref.add(ref.remove(0));
                }
            }

            String where = kind + " op#" + n + " " + run.title();
            check(list.toList().equals(ref), where + ": contents " + list.toList() + " expected " + ref);
            check(list.size() == ref.size(), where + ": size");
            if (checkResult) {
                check(java.util.Objects.equals(run.result(), expected),
                        where + ": returned " + run.result() + " expected " + expected);
            }
            list.checkInvariants();
            checkRun(run, list, where);
        }
    }

    /** Every run has steps, and its last snapshot shows exactly the real list. */
    private static void checkRun(OperationRun run, VisualLinkedList<Integer> list, String where) {
        check(!run.steps().isEmpty(), where + ": no steps");
        List<String> expected = new ArrayList<>();
        for (int v : list.toList()) expected.add(String.valueOf(v));
        Step last = run.last();
        check(last.snapshot().chainLabels().equals(expected),
                where + ": last snapshot " + last.snapshot().chainLabels() + " but list is " + expected);
        int dataNodesBefore = run.steps().get(0).snapshot().nodes().size();
        for (Step s : run.steps()) {
            check(s.slots().size() == s.snapshot().nodes().size(), where + ": every node needs a slot");
            // A node may only leave the drawing once it is truly unreachable, never in the middle of a
            // reverse. So reverse must show the same nodes in every step.
            if (run.title().equals("reverse()")) {
                check(s.snapshot().nodes().size() == dataNodesBefore,
                        where + ": reverse lost a node from the drawing mid-way");
            }
            check(s.line() >= 0 && s.line() <= run.code().size(), where + ": code line out of range");
        }
    }

    private static void runEdgeCases(ListKind kind) {
        VisualLinkedList<Integer> list = VisualLinkedList.create(kind);
        // Removing from an empty list must fail politely and change nothing.
        check(list.removeFirst().failed(), kind + ": removeFirst on empty should be an error");
        check(list.removeLast().failed(), kind + ": removeLast on empty should be an error");
        check(list.remove(0).failed(), kind + ": remove(0) on empty should be an error");
        check(list.add(1, 5).failed(), kind + ": add(1) on empty should be an error");
        check(list.first().result() == null && list.last().result() == null, kind + ": first/last on empty");
        check(list.isEmpty(), kind + ": still empty");

        // Generic: the same class stores Strings too (the app uses Strings).
        VisualLinkedList<String> words = VisualLinkedList.create(kind);
        words.fill(List.of("LAX", "MSP", "ATL", "BOS"));
        check(words.search("ATL").result().equals(2), kind + ": search works with String.equals");
        check(words.removeValue("MSP").result().equals(true) && words.toList().equals(List.of("LAX", "ATL", "BOS")),
                kind + ": removeValue with Strings");
        words.checkInvariants();

        // Fill to the limit, then one more must fail.
        for (int i = 0; i < VisualLinkedList.MAX_SIZE; i++) list.addLast(i);
        check(list.addFirst(99).failed(), kind + ": adding to a full list should be an error");
        check(list.size() == VisualLinkedList.MAX_SIZE, kind + ": full list unchanged");
        list.checkInvariants();

        // Reverse twice gives the original list back.
        check(list.first().result().equals(0) && list.last().result().equals(VisualLinkedList.MAX_SIZE - 1),
                kind + ": first() and last()");
        List<Integer> before = list.toList();
        list.reverse();
        list.reverse();
        check(list.toList().equals(before), kind + ": reverse twice");
        list.checkInvariants();

        // Switching type keeps the values (what the UI does).
        VisualLinkedList<Integer> other = VisualLinkedList.create(ListKind.values()[(kind.ordinal() + 1) % 3]);
        other.fill(list.toList());
        check(other.toList().equals(list.toList()), kind + ": fill copies values");
        other.checkInvariants();
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
