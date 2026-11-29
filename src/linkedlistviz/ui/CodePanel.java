package linkedlistviz.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import linkedlistviz.model.ListKind;
import linkedlistviz.step.OperationRun;

/**
 * Right-hand panel: the running method with its complexity, why it has that cost, how the other list types
 * compare, the pseudocode with the current line highlighted, and a short note about the list type.
 */
final class CodePanel extends JPanel {

    /** Cost of each method for singly, doubly and circular lists. */
    private static final Map<String, String[]> COSTS = Map.ofEntries(
            Map.entry("first", new String[] {"O(1)", "O(1)", "O(1)"}),
            Map.entry("last", new String[] {"O(1)", "O(1)", "O(1)"}),
            Map.entry("addFirst", new String[] {"O(1)", "O(1)", "O(1)"}),
            Map.entry("addLast", new String[] {"O(1)", "O(1)", "O(1)"}),
            Map.entry("add", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("removeFirst", new String[] {"O(1)", "O(1)", "O(1)"}),
            Map.entry("removeLast", new String[] {"O(n)", "O(1)", "O(n)"}),
            Map.entry("remove", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("removeValue", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("search", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("traverse", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("reverse", new String[] {"O(n)", "O(n)", "O(n)"}),
            Map.entry("rotate", new String[] {"-", "-", "O(1)"}));

    private static final Map<ListKind, String> NOTES = Map.of(
        ListKind.SINGLY,
            "Each node stores an element and a reference to the next node. The list keeps head, tail and size. "
            + "Adding at either end is O(1), but removing the last node needs a walk from head to find the node "
            + "before it, so it is O(n).",
        ListKind.DOUBLY,
            "Each node also stores a reference to the previous node. Two sentinels, header and trailer (grey), "
            + "hold no data and sit at the ends, so every insert and remove happens between two existing nodes "
            + "with no special cases. Both ends are O(1).",
        ListKind.CIRCULAR,
            "The last node points back to the first instead of null. Only tail is stored: the head is always "
            + "tail.next. rotate() moves the first element to the back in O(1), which is handy for round-robin "
            + "scheduling.");

    private final JLabel title = new JLabel("Pick a method");
    private final Badge badge = new Badge();
    private final JTextArea why = textArea(Theme.BODY, Theme.INK);
    private final JLabel compare = new JLabel(" ");
    private final DefaultListModel<String> lines = new DefaultListModel<>();
    private final JList<String> codeList = new JList<>(lines);
    private final JTextArea note = textArea(Theme.BODY, Theme.INK);
    private int currentLine = 0;
    private ListKind kind = ListKind.SINGLY;

    CodePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // top: method name, its cost, why, and how the other list types compare
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(title, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);
        why.setForeground(Theme.MUTED);
        compare.setFont(Theme.SMALL);
        compare.setForeground(Theme.MUTED);
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(why, BorderLayout.CENTER);
        top.add(compare, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // middle: the pseudocode
        codeList.setFont(Theme.CODE);
        codeList.setFocusable(false);
        codeList.setCellRenderer(new CodeRenderer());
        codeList.setBackground(new Color(0xF8FAFC));
        JScrollPane codeScroll = new JScrollPane(codeList);
        codeScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        JPanel code = new JPanel(new BorderLayout(0, 6));
        code.setOpaque(false);
        code.add(section("CODE"), BorderLayout.NORTH);
        code.add(codeScroll, BorderLayout.CENTER);
        add(code, BorderLayout.CENTER);

        // bottom: what this list type is
        JPanel about = new JPanel(new BorderLayout(0, 6));
        about.setOpaque(false);
        about.add(section("ABOUT THIS LIST"), BorderLayout.NORTH);
        about.add(note, BorderLayout.CENTER);
        add(about, BorderLayout.SOUTH);

        setKind(ListKind.SINGLY);
        setRun(new OperationRun("", "", java.util.List.of(), java.util.List.of(), null), ListKind.SINGLY);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(430, 300);
    }

    void setRun(OperationRun run, ListKind listKind) {
        kind = listKind;
        String t = run.title();
        String op = t.contains("(") ? t.substring(0, t.indexOf('(')) : t;
        boolean known = COSTS.containsKey(op);
        title.setText(t.isEmpty() ? "Pick a method" : t);
        badge.setCost(known ? run.cost() : "");
        why.setText(known ? reason(op, listKind) : "Each method shows its cost here when it runs.");
        if (known) {
            String[] c = COSTS.get(op);
            compare.setText("<html>Singly " + bold(c[0], listKind == ListKind.SINGLY)
                    + "&nbsp;&nbsp;·&nbsp;&nbsp;Doubly " + bold(c[1], listKind == ListKind.DOUBLY)
                    + "&nbsp;&nbsp;·&nbsp;&nbsp;Circular " + bold(c[2], listKind == ListKind.CIRCULAR) + "</html>");
        } else {
            compare.setText(" ");
        }
        lines.clear();
        for (String line : run.code()) lines.addElement(line);
        currentLine = 0;
    }

    void setLine(int line) {
        currentLine = line;
        codeList.repaint();
        if (line > 0 && line <= lines.size()) codeList.ensureIndexIsVisible(line - 1);
    }

    void setKind(ListKind newKind) {
        kind = newKind;
        note.setText(NOTES.get(newKind));
    }

    /** One line saying why the method costs what it costs, for this list type. */
    static String reason(String op, ListKind kind) {
        return switch (op) {
            case "first" -> kind == ListKind.CIRCULAR ? "tail.next is the head, so no walking is needed."
                    : kind == ListKind.DOUBLY ? "header.next is the first node, so no walking is needed."
                    : "head points straight at it, so no walking is needed.";
            case "last" -> kind == ListKind.DOUBLY ? "trailer.prev is the last node, so no walking is needed."
                    : "tail points straight at it, so no walking is needed.";
            case "addFirst" -> "Only a few pointers change, however long the list is.";
            case "addLast" -> kind == ListKind.CIRCULAR ? "addFirst plus one pointer move: still constant time."
                    : kind == ListKind.DOUBLY ? "trailer.prev gives the last node directly."
                    : "The tail reference means we never walk the list.";
            case "add" -> kind == ListKind.DOUBLY ? "Walks from the closer end, but that is still up to n/2 steps."
                    : "We must walk to position i before linking.";
            case "removeFirst" -> "Only the links around the first node change.";
            case "removeLast" -> kind == ListKind.DOUBLY ? "trailer.prev gives the last node directly: no walk."
                    : "We must walk to the node before tail, because nodes do not know their previous node.";
            case "remove" -> "We must walk to position i before unlinking.";
            case "removeValue" -> "In the worst case we check every node.";
            case "search" -> "No random access: nodes are checked one by one.";
            case "traverse" -> "Every node is visited once.";
            case "reverse" -> "One pass over all the nodes.";
            case "rotate" -> "One pointer move: tail = tail.next.";
            default -> "";
        };
    }

    private static String bold(String cost, boolean on) {
        return on ? "<b><font color='#0F172A'>" + cost + "</font></b>" : cost;
    }

    private static JTextArea textArea(java.awt.Font font, Color color) {
        JTextArea a = new JTextArea();
        a.setFont(font);
        a.setForeground(color);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        a.setOpaque(false);
        a.setBorder(BorderFactory.createEmptyBorder());
        return a;
    }

    private static JLabel section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.SECTION);
        l.setForeground(Theme.MUTED);
        return l;
    }

    /** Green pill for O(1), amber for O(n). */
    private static final class Badge extends JComponent {
        private String cost = "";

        void setCost(String c) {
            cost = c == null ? "" : c;
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            if (cost.isEmpty()) return new Dimension(0, 28);
            FontMetrics fm = getFontMetrics(Theme.mono(java.awt.Font.BOLD, 15));
            return new Dimension(fm.stringWidth(cost) + 24, 28);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (cost.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean fast = cost.equals("O(1)");
            boolean none = !cost.startsWith("O(");
            g.setColor(none ? new Color(0xF1F5F9) : fast ? Theme.FAST_SOFT : Theme.SLOW_SOFT);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g.setFont(Theme.mono(java.awt.Font.BOLD, 15));
            g.setColor(none ? Theme.MUTED : fast ? Theme.FAST : Theme.SLOW);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(cost, (getWidth() - fm.stringWidth(cost)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    /** Numbers each line and highlights the one that is running. */
    private final class CodeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            String text = String.format("%2d  %s", index + 1, value);
            JLabel l = (JLabel) super.getListCellRendererComponent(list, text, index, false, false);
            boolean current = index + 1 == currentLine;
            l.setFont(current ? Theme.CODE_BOLD : Theme.CODE);
            l.setOpaque(true);
            l.setBackground(current ? Theme.ACCENT_SOFT_HOVER : new Color(0xF8FAFC));
            l.setForeground(current ? Theme.ACCENT_DARK : new Color(0x334155));
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, current ? Theme.ACCENT : new Color(0xF8FAFC)),
                    BorderFactory.createEmptyBorder(3, 6, 3, 6)));
            return l;
        }
    }
}
