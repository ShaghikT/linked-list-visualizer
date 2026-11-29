package linkedlistviz.step;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Records the steps of one operation while it runs on the real list.
 *
 * Usage inside an operation:
 * <pre>
 *   rec.begin("addFirst(7)", "O(1)", CODE);
 *   ...change pointers...
 *   rec.step(2, "newest.next = head", "newest", newest);   // name/node pairs for local variables
 *   ...
 *   rec.done(5, "Done");
 *   return rec.end();
 * </pre>
 * Every call to step(), found(), removed(), done() or error() takes a full snapshot of the structure,
 * so the animation can never disagree with what the code actually did.
 */
public final class Recorder {

    private final StructureView view;
    private String title = "";
    private String cost = "";
    private List<String> code = List.of();
    private final List<Step> steps = new ArrayList<>();
    private List<Integer> beginChain = List.of();
    private Object result;

    public Recorder(StructureView view) {
        this.view = view;
    }

    public void begin(String title, String cost, String[] code) {
        this.title = title;
        this.cost = cost;
        this.code = List.of(code);
        steps.clear();
        result = null;
        beginChain = capture(null).chain();
    }

    public void step(int line, String caption, Object... locals) {
        add(line, caption, Step.Kind.NORMAL, null, Step.Emphasis.NONE, locals);
    }

    public void found(int line, String caption, Linkable node, Object... locals) {
        add(line, caption, Step.Kind.NORMAL, node, Step.Emphasis.FOUND, locals);
    }

    public void removed(int line, String caption, Linkable node, Object... locals) {
        add(line, caption, Step.Kind.NORMAL, node, Step.Emphasis.REMOVED, locals);
    }

    public void done(int line, String caption, Object... locals) {
        add(line, caption, Step.Kind.SUCCESS, null, Step.Emphasis.NONE, locals);
    }

    public void doneFound(int line, String caption, Linkable node, Object... locals) {
        add(line, caption, Step.Kind.SUCCESS, node, Step.Emphasis.FOUND, locals);
    }

    public void error(int line, String caption, Object... locals) {
        add(line, caption, Step.Kind.ERROR, null, Step.Emphasis.NONE, locals);
    }

    /** The value the operation returns (shown in tests; null when there is none). */
    public void result(Object value) {
        result = value;
    }

    private void add(int line, String caption, Step.Kind kind, Linkable emphasis,
                     Step.Emphasis emphasisKind, Object[] locals) {
        Snapshot snap = capture(emphasis, locals);
        int emphasisId = emphasis == null ? NodeView.NONE : emphasis.id();
        steps.add(new Step(snap, caption, line, kind, emphasisId, emphasisKind, Map.of()));
    }

    /** Finishes the operation and works out a stable layout for all of its steps. */
    public OperationRun end() {
        if (steps.isEmpty()) {
            step(0, "Nothing to do.");
        }
        Step last = steps.get(steps.size() - 1);
        List<Integer> finalChain = last.snapshot().chain();

        // One column order for the whole operation, so nodes do not jump around between steps.
        List<Integer> order = merge(beginChain, finalChain);
        for (Step s : steps) {
            for (NodeView n : s.snapshot().nodes()) {
                if (!order.contains(n.id())) order.add(n.id());
            }
        }
        Set<Integer> before = new HashSet<>(beginChain);
        Set<Integer> stable = new HashSet<>(beginChain);
        stable.retainAll(finalChain);

        List<Step> out = new ArrayList<>();
        for (Step s : steps) {
            out.add(s.withSlots(slots(s.snapshot(), order, stable, before)));
        }

        // If the chain order itself changed (reverse, rotate), add one step that redraws it in the new order.
        List<Integer> lastOrder = present(order, last.snapshot());
        if (!isSubsequence(finalChain, lastOrder)) {
            List<Integer> newOrder = new ArrayList<>(finalChain);
            for (int id : lastOrder) {
                if (!newOrder.contains(id)) newOrder.add(id);
            }
            Set<Integer> all = new HashSet<>(newOrder);
            out.add(new Step(last.snapshot(),
                    "Redrawn left to right in the new order. Only the drawing moved: the links are exactly the same.",
                    0, last.kind(), NodeView.NONE, Step.Emphasis.NONE, Map.copyOf(slots(last.snapshot(), newOrder, all, all))));
        }
        return new OperationRun(title, cost, code, List.copyOf(out), result);
    }

    // ---------------------------------------------------------------- snapshots

    private Snapshot capture(Linkable emphasis, Object... locals) {
        Map<String, Linkable> fields = view.fieldPointers();
        Map<String, Linkable> localMap = new LinkedHashMap<>();
        for (int i = 0; i + 1 < locals.length; i += 2) {
            localMap.put((String) locals[i], (Linkable) locals[i + 1]);
        }

        // 1. Walk the main chain, stopping at null or when we come back to a node we have seen (a cycle).
        Map<Integer, Linkable> seen = new LinkedHashMap<>();
        List<Integer> chain = new ArrayList<>();
        for (Linkable n = view.chainStart(); n != null && !seen.containsKey(n.id()); n = n.nextLink()) {
            seen.put(n.id(), n);
            chain.add(n.id());
        }

        // 2. Every other node we can still reach, through next OR prev links, from the chain or from a
        //    pointer variable (a new node, an unlinked node, nodes mid-reverse) is added as detached.
        java.util.ArrayDeque<Linkable> queue = new java.util.ArrayDeque<>(seen.values());
        for (Linkable root : fields.values()) if (root != null) queue.add(root);
        for (Linkable root : localMap.values()) if (root != null) queue.add(root);
        if (emphasis != null) queue.add(emphasis);
        while (!queue.isEmpty()) {
            Linkable n = queue.poll();
            if (!seen.containsKey(n.id())) seen.put(n.id(), n);
            for (Linkable link : new Linkable[] {n.nextLink(), n.prevLink()}) {
                if (link != null && !seen.containsKey(link.id())) {
                    seen.put(link.id(), link);
                    queue.add(link);
                }
            }
        }

        Set<Integer> chainSet = new HashSet<>(chain);
        List<NodeView> nodes = new ArrayList<>();
        for (Linkable n : seen.values()) {
            nodes.add(new NodeView(n.id(), n.label(), idOf(n.nextLink()), idOf(n.prevLink()),
                    n.isSentinel(), chainSet.contains(n.id())));
        }

        Map<Integer, List<String>> fieldLabels = new LinkedHashMap<>();
        List<String> nullFields = new ArrayList<>();
        labels(fields, fieldLabels, nullFields);
        Map<Integer, List<String>> localLabels = new LinkedHashMap<>();
        List<String> nullLocals = new ArrayList<>();
        labels(localMap, localLabels, nullLocals);

        return new Snapshot(List.copyOf(nodes), List.copyOf(chain), fieldLabels, localLabels,
                nullFields, nullLocals, view.hasPrevLinks());
    }

    private static void labels(Map<String, Linkable> pointers, Map<Integer, List<String>> out, List<String> nulls) {
        for (Map.Entry<String, Linkable> e : pointers.entrySet()) {
            if (e.getValue() == null) {
                nulls.add(e.getKey());
            } else {
                out.computeIfAbsent(e.getValue().id(), k -> new ArrayList<>()).add(e.getKey());
            }
        }
    }

    private static int idOf(Linkable n) {
        return n == null ? NodeView.NONE : n.id();
    }

    // ---------------------------------------------------------------- layout

    private static Map<Integer, Slot> slots(Snapshot snap, List<Integer> order, Set<Integer> stable, Set<Integer> before) {
        List<Integer> cols = present(order, snap);
        Set<Integer> inChain = new HashSet<>(snap.chain());
        Map<Integer, Slot> map = new HashMap<>();
        for (NodeView n : snap.nodes()) {
            int row;
            if (inChain.contains(n.id()) || stable.contains(n.id())) {
                row = 0;            // on the chain, or a node that belongs to the list before and after
            } else if (before.contains(n.id())) {
                row = 1;            // was in the list and is being removed: drop below
            } else {
                row = -1;           // new node waiting to be linked in: float above
            }
            map.put(n.id(), new Slot(cols.indexOf(n.id()), row));
        }
        return map;
    }

    /** The ids from order that exist in this snapshot, in order. */
    private static List<Integer> present(List<Integer> order, Snapshot snap) {
        Set<Integer> ids = new HashSet<>();
        for (NodeView n : snap.nodes()) ids.add(n.id());
        List<Integer> result = new ArrayList<>();
        for (int id : order) {
            if (ids.contains(id)) result.add(id);
        }
        return result;
    }

    /** Old order, with each new node inserted right after its predecessor in the new order. */
    static List<Integer> merge(List<Integer> oldOrder, List<Integer> newOrder) {
        List<Integer> result = new ArrayList<>(oldOrder);
        for (int i = 0; i < newOrder.size(); i++) {
            int id = newOrder.get(i);
            if (result.contains(id)) continue;
            int pos = 0;
            for (int j = i - 1; j >= 0; j--) {
                int p = result.indexOf(newOrder.get(j));
                if (p >= 0) {
                    pos = p + 1;
                    break;
                }
            }
            result.add(pos, id);
        }
        return result;
    }

    static boolean isSubsequence(List<Integer> sub, List<Integer> full) {
        int i = 0;
        for (int id : full) {
            if (i < sub.size() && sub.get(i) == id) i++;
        }
        return i == sub.size();
    }
}
