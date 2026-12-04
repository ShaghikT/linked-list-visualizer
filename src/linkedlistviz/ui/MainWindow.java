package linkedlistviz.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

import linkedlistviz.model.ListKind;
import linkedlistviz.model.VisualLinkedList;
import linkedlistviz.step.OperationRun;
import linkedlistviz.step.Slot;
import linkedlistviz.step.Step;

/** Wires the list, the player and the panels together. */
public final class MainWindow extends JFrame {

    private VisualLinkedList<String> list = VisualLinkedList.create(ListKind.SINGLY);
    private final StepPlayer player = new StepPlayer();
    private final ListCanvas canvas = new ListCanvas();
    private final CodePanel codePanel = new CodePanel();
    private final ControlBar controls;
    private final PlaybackBar playback;
    private final Random random = new Random();

    public MainWindow() {
        super("Linked List Visualizer");
        controls = new ControlBar(this::runOperation, this::changeKind, this::randomList, this::clearList);
        playback = new PlaybackBar(player);
        player.setListener(new StepPlayer.Listener() {
            @Override
            public void stepChanged() {
                showCurrentStep();
            }

            @Override
            public void playStateChanged() {
                playback.update();
            }
        });

        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(BorderFactory.createEmptyBorder());
        canvasScroll.getHorizontalScrollBar().setUnitIncrement(20);
        JPanel center = new JPanel(new BorderLayout());
        center.add(canvasScroll, BorderLayout.CENTER);
        center.add(playback, BorderLayout.SOUTH);

        JScrollPane codeScroll = new JScrollPane(codePanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        codeScroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE));

        getContentPane().setBackground(Theme.APP_BACKGROUND);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(controls, BorderLayout.NORTH);
        getContentPane().add(center, BorderLayout.CENTER);
        getContentPane().add(codeScroll, BorderLayout.EAST);
        installKeys();

        list.fill(List.of("8", "15", "23", "42"));
        codePanel.setKind(list.kind());
        show(list.describe("Welcome! Type a value inside a method, for example addFirst( 7 ), and press Enter "
                + "or click the method name. Then step through it with the controls below."));

        // start with nothing focused, so no input box is highlighted and Space plays right away
        canvas.setFocusable(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                canvas.requestFocusInWindow();
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 880);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- actions

    /** Runs one method. Returns "value" or "index" if that input was invalid (nothing runs), else null. */
    String runOperation(String op, String valueText, String indexText) {
        String value = null;
        int index = 0;
        if (valueText != null) {
            value = readValue(op, valueText);
            if (value == null) return "value";
        }
        if (indexText != null) {
            Integer i = readIndex(op, indexText);
            if (i == null) return "index";
            index = i;
        }
        player.stop();
        OperationRun run = switch (op) {
            case "first" -> list.first();
            case "last" -> list.last();
            case "addFirst" -> list.addFirst(value);
            case "addLast" -> list.addLast(value);
            case "add" -> list.add(index, value);
            case "removeFirst" -> list.removeFirst();
            case "removeLast" -> list.removeLast();
            case "remove" -> list.remove(index);
            case "removeValue" -> list.removeValue(value);
            case "search" -> list.search(value);
            case "traverse" -> list.traverse();
            case "reverse" -> list.reverse();
            case "rotate" -> list.rotate();
            default -> throw new IllegalArgumentException(op);
        };
        show(run);
        return null;
    }

    void changeKind(ListKind kind) {
        if (kind == list.kind()) return;
        List<String> values = list.toList();
        list = VisualLinkedList.create(kind);
        list.fill(values);
        controls.setKind(kind);
        codePanel.setKind(kind);
        String extra = switch (kind) {
            case SINGLY -> "Each node only knows the next node.";
            case DOUBLY -> "Each node also knows the previous node. The grey boxes are the header and trailer sentinels.";
            case CIRCULAR -> "The last node points back to the first, and the list only stores tail.";
        };
        show(list.describe("Switched to a " + kind.toString().toLowerCase() + " with the same values. " + extra));
    }

    void randomList() {
        int n = 4 + random.nextInt(4);
        List<String> values = new ArrayList<>();
        for (int i = 0; i < n; i++) values.add(String.valueOf(1 + random.nextInt(99)));
        list = VisualLinkedList.create(list.kind());
        list.fill(values);
        show(list.describe("New random list with " + n + " values."));
    }

    void clearList() {
        list = VisualLinkedList.create(list.kind());
        show(list.describe("Cleared. The list is empty."));
    }

    // ---------------------------------------------------------------- plumbing

    // Accessor used by automated UI checks.
    StepPlayer player() {
        return player;
    }

    private void show(OperationRun run) {
        codePanel.setRun(run, list.kind());
        player.load(run, playback.autoplay(), playback.instant());
    }

    private void showCurrentStep() {
        Step s = player.current();
        if (s == null) return;
        int cols = 1;
        for (Step any : player.run().steps()) {
            for (Slot slot : any.slots().values()) cols = Math.max(cols, slot.col() + 1);
        }
        canvas.setColumns(cols);
        canvas.show(s, true);
        codePanel.setLine(s.line());
        playback.update();
    }

    /** A value is any short text (up to 4 characters), usually a number. */
    private String readValue(String op, String text) {
        String value = text.trim();
        String problem = null;
        if (value.isEmpty()) problem = "Type a value inside " + op + "( ) first, for example 7.";
        else if (value.length() > 4) problem = "Keep values to 4 characters or fewer, so they fit in a node.";
        else if (value.contains(" ")) problem = "Values cannot contain spaces.";
        if (problem != null) {
            playback.showMessage(problem);
            return null;
        }
        // Numbers are stored in their shortest form, so 07, +7 and 7 are the same value.
        if (value.matches("[+-]?\\d+(\\.\\d+)?")) {
            return new java.math.BigDecimal(value).stripTrailingZeros().toPlainString();
        }
        return value;
    }

    private Integer readIndex(String op, String text) {
        String t = text.trim();
        try {
            int n = Integer.parseInt(t);
            if (n < -999 || n > 999) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            playback.showMessage(t.isEmpty()
                    ? "Type a position i inside " + op + "( ) first. Positions start at 0."
                    : "\"" + t + "\" is not a valid position. Use a whole number, starting at 0.");
            return null;
        }
    }

    private void installKeys() {
        JComponent root = getRootPane();
        InputMap in = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = root.getActionMap();
        bind(in, actions, "RIGHT", "next", player::next);
        bind(in, actions, "LEFT", "back", player::back);
        bind(in, actions, "SPACE", "play", player::togglePlay);
        bind(in, actions, "HOME", "first", player::first);
        bind(in, actions, "END", "last", player::last);
    }

    private static void bind(InputMap in, ActionMap actions, String key, String name, Runnable r) {
        in.put(KeyStroke.getKeyStroke(key), name);
        actions.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        });
    }
}
