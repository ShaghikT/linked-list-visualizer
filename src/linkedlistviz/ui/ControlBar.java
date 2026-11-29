package linkedlistviz.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import linkedlistviz.model.ListKind;

/**
 * Top bar: the list type, and one "chip" per method. A chip that needs input has its own boxes,
 * e.g. addFirst( [value] ) or add( [i], [value] ), so every method asks only for what it needs.
 */
final class ControlBar extends JPanel {

    /** Runs an operation. Returns "value" or "index" if that input was invalid, or null if it ran. */
    interface Runner {
        String run(String op, String value, String index);
    }

    private final Runner runner;
    private final Map<ListKind, FlatButton> kindButtons = new EnumMap<>(ListKind.class);
    private final Map<String, FlatButton> opButtons = new HashMap<>();

    ControlBar(Runner runner, Consumer<ListKind> onKind, Runnable onRandom, Runnable onClear) {
        this.runner = runner;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.APP_BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(6, 8, 4, 8)));

        // row 1: list type, and the methods that only read the list
        JPanel types = row(4);
        for (ListKind kind : ListKind.values()) {
            String label = switch (kind) {
                case SINGLY -> "Singly";
                case DOUBLY -> "Doubly";
                case CIRCULAR -> "Circular";
            };
            FlatButton b = new FlatButton(label, FlatButton.Style.SECONDARY);
            b.setToolTipText(kind.toString());
            b.addActionListener(e -> onKind.accept(kind));
            kindButtons.put(kind, b);
            types.add(b);
        }
        types.add(gap(10));
        FlatButton random = new FlatButton("Random list", FlatButton.Style.SECONDARY);
        random.setToolTipText("Replace the list with a few random values");
        random.addActionListener(e -> onRandom.run());
        FlatButton clear = new FlatButton("Clear", FlatButton.Style.SECONDARY);
        clear.setToolTipText("Empty the list");
        clear.addActionListener(e -> onClear.run());
        types.add(random);
        types.add(clear);

        JPanel explore = row(6);
        explore.add(chip("first", "Return (but do not remove) the first element"));
        explore.add(chip("last", "Return (but do not remove) the last element"));
        explore.add(chip("search", "Find the index of a value", "value"));
        explore.add(chip("traverse", "Visit every node from first to last"));
        explore.add(chip("reverse", "Reverse the list in place"));
        explore.add(chip("rotate", "Move the first element to the back (circular list only)"));

        JPanel row1 = row(10);
        row1.add(card("LIST TYPE", types));
        row1.add(card("ACCESS & EXPLORE", explore));
        add(row1);

        // row 2: the methods that change the list
        JPanel insert = row(6);
        insert.add(chip("addFirst", "Insert a value at the front", "value"));
        insert.add(chip("addLast", "Insert a value at the end", "value"));
        insert.add(chip("add", "Insert a value at position i (0 = front)", "i", "value"));

        JPanel remove = row(6);
        remove.add(chip("removeFirst", "Remove the first element"));
        remove.add(chip("removeLast", "Remove the last element"));
        remove.add(chip("remove", "Remove the element at position i (0 = front)", "i"));
        remove.add(chip("removeValue", "Remove the first node holding the value", "value"));

        JPanel row2 = row(10);
        row2.add(card("INSERT", insert));
        row2.add(card("REMOVE", remove));
        add(row2);

        setKind(ListKind.SINGLY);
    }

    /** Highlights the selected list type; rotate() is only enabled for the circular list. */
    void setKind(ListKind kind) {
        kindButtons.forEach((k, b) -> b.setStyle(k == kind ? FlatButton.Style.SELECTED : FlatButton.Style.SECONDARY));
        FlatButton rotate = opButtons.get("rotate");
        rotate.setEnabled(kind == ListKind.CIRCULAR);
        rotate.setToolTipText(kind == ListKind.CIRCULAR
                ? "Move the first element to the back: tail = tail.next"
                : "Only available for the circularly linked list");
    }

    // ---------------------------------------------------------------- building blocks

    /**
     * One method: its name is the button, followed by its own input boxes, e.g.  add( [i], [value] ).
     * Pressing Enter in a box runs the method too.
     */
    private JComponent chip(String op, String tip, String... params) {
        HintField indexField = null;
        HintField valueField = null;
        JPanel chip = new RoundPanel(Theme.ACCENT_SOFT, null, 10);
        chip.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chip.setToolTipText(tip);

        FlatButton name = new FlatButton(params.length == 0 ? op + "()" : op, FlatButton.Style.OPERATION);
        name.setToolTipText(tip);
        name.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, params.length == 0 ? 10 : 2));
        opButtons.put(op, name);
        chip.add(name);
        if (params.length > 0) {
            chip.add(code("( "));
            for (int k = 0; k < params.length; k++) {
                if (k > 0) chip.add(code(", "));
                HintField f = params[k].equals("i") ? new HintField("i", 2) : new HintField("value", 4);
                f.setToolTipText(params[k].equals("i") ? "Position, starting at 0" : "Up to 4 characters, e.g. 7");
                if (params[k].equals("i")) indexField = f;
                else valueField = f;
                chip.add(f);
            }
            chip.add(code(" )"));
            chip.add(gap(8));
        }

        HintField vf = valueField;
        HintField xf = indexField;
        Runnable run = () -> {
            String bad = runner.run(op, vf == null ? null : vf.getText(), xf == null ? null : xf.getText());
            if ("value".equals(bad) && vf != null) vf.requestFocusInWindow();
            if ("index".equals(bad) && xf != null) xf.requestFocusInWindow();
            if (bad == null) {             // the method ran: empty its boxes, ready for the next one
                if (vf != null) vf.setText("");
                if (xf != null) xf.setText("");
            }
        };
        name.addActionListener(e -> run.run());
        if (vf != null) vf.addActionListener(e -> run.run());
        if (xf != null) xf.addActionListener(e -> run.run());
        return chip;
    }

    private static JComponent card(String title, JComponent content) {
        JPanel card = new RoundPanel(Theme.PANEL, Theme.LINE, 12);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        JLabel label = new JLabel(title);
        label.setFont(Theme.SECTION);
        label.setForeground(Theme.MUTED);
        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private static JPanel row(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 2));
        p.setOpaque(false);
        return p;
    }

    private static JLabel code(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.OP);
        l.setForeground(Theme.ACCENT_DARK);
        return l;
    }

    private static JComponent gap(int width) {
        JLabel l = new JLabel();
        l.setPreferredSize(new java.awt.Dimension(width, 1));
        return l;
    }

    /** A panel with a rounded background (and an optional border). */
    static final class RoundPanel extends JPanel {
        private final java.awt.Color fill;
        private final java.awt.Color border;
        private final int radius;

        RoundPanel(java.awt.Color fill, java.awt.Color border, int radius) {
            this.fill = fill;
            this.border = border;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, radius, radius);
            g.setColor(fill);
            g.fill(r);
            if (border != null) {
                g.setColor(border);
                g.draw(r);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }
}
