package linkedlistviz.step;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The whole structure at one moment: every node that can be reached, the order of the main chain,
 * and which pointer variables point where.
 */
public record Snapshot(List<NodeView> nodes,
                       List<Integer> chain,
                       Map<Integer, List<String>> fieldLabels,
                       Map<Integer, List<String>> localLabels,
                       List<String> nullFields,
                       List<String> nullLocals,
                       boolean hasPrevLinks) {

    public NodeView node(int id) {
        for (NodeView n : nodes) {
            if (n.id() == id) return n;
        }
        return null;
    }

    /** Labels of the data nodes in chain order (sentinels skipped). */
    public List<String> chainLabels() {
        List<String> result = new ArrayList<>();
        for (int id : chain) {
            NodeView n = node(id);
            if (!n.sentinel()) result.add(n.label());
        }
        return result;
    }
}
