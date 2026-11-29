package linkedlistviz.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Hashtable;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;

import linkedlistviz.step.Step;

/** Bottom bar: the caption for the current step, and every playback and step-skipping control. */
final class PlaybackBar extends JPanel {

    private final StepPlayer player;
    private final JTextArea caption = new JTextArea(2, 40);
    private final JPanel captionCard = new JPanel(new BorderLayout());
    private final FlatButton startButton = button("|<", "Jump to the first step (Home)");
    private final FlatButton backButton = button("<  Back", "Previous step (Left arrow)");
    private final FlatButton playButton = new FlatButton("Play", FlatButton.Style.PRIMARY);
    private final FlatButton nextButton = button("Next  >", "Next step (Right arrow)");
    private final FlatButton endButton = button(">|", "Skip to the final state (End)");
    private final JLabel stepLabel = new JLabel("Step 0 / 0");
    private final JSlider stepSlider = new JSlider(0, 0, 0);
    private final JSlider delaySlider = new JSlider(25, 250, 90);
    private final JCheckBox instantBox = new JCheckBox("Instant mode");
    private final JCheckBox autoplayBox = new JCheckBox("Auto-play", true);
    private boolean updating;

    PlaybackBar(StepPlayer player) {
        this.player = player;
        setLayout(new BorderLayout());
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(10, 12, 8, 12)));

        caption.setFont(Theme.CAPTION);
        caption.setLineWrap(true);
        caption.setWrapStyleWord(true);
        caption.setEditable(false);
        caption.setFocusable(false);
        caption.setOpaque(false);
        caption.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        captionCard.setBackground(new Color(0xF8FAFC));
        captionCard.add(caption, BorderLayout.CENTER);
        setCaptionColor(Theme.ACCENT);
        add(captionCard, BorderLayout.NORTH);

        // row 1: moving through the steps
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        controls.setOpaque(false);
        playButton.setToolTipText("Play or pause (Space)");
        playButton.setPreferredSize(new Dimension(92, playButton.getPreferredSize().height));
        controls.add(startButton);
        controls.add(backButton);
        controls.add(playButton);
        controls.add(nextButton);
        controls.add(endButton);
        stepLabel.setFont(Theme.BODY_BOLD);
        stepLabel.setForeground(Theme.INK);
        stepLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 4));
        controls.add(stepLabel);
        stepSlider.setFocusable(false);
        stepSlider.setOpaque(false);
        stepSlider.setPreferredSize(new Dimension(300, 28));
        stepSlider.setToolTipText("Drag to jump to any step");
        controls.add(stepSlider);

        // row 2: how playback behaves
        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        options.setOpaque(false);
        JLabel speed = new JLabel("Speed");
        speed.setFont(Theme.BODY);
        speed.setForeground(Theme.MUTED);
        options.add(speed);
        Hashtable<Integer, JLabel> marks = new Hashtable<>();
        marks.put(25, small("fast"));
        marks.put(250, small("slow"));
        delaySlider.setLabelTable(marks);
        delaySlider.setPaintLabels(true);
        delaySlider.setInverted(true);   // left = slow, right = fast
        delaySlider.setFocusable(false);
        delaySlider.setOpaque(false);
        delaySlider.setPreferredSize(new Dimension(150, 40));
        delaySlider.setToolTipText("Time between steps while playing: 0.25 s to 2.5 s");
        options.add(delaySlider);
        for (JCheckBox box : new JCheckBox[] {instantBox, autoplayBox}) {
            box.setFocusable(false);
            box.setOpaque(false);
            box.setFont(Theme.BODY);
            box.setForeground(Theme.INK);
            options.add(box);
        }
        instantBox.setToolTipText("Skip the animation: methods jump straight to their result");
        autoplayBox.setToolTipText("Start playing as soon as a method runs");

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.setAlignmentX(Component.LEFT_ALIGNMENT);
        rows.add(controls);
        rows.add(options);
        add(rows, BorderLayout.CENTER);

        startButton.addActionListener(e -> player.first());
        backButton.addActionListener(e -> player.back());
        playButton.addActionListener(e -> player.togglePlay());
        nextButton.addActionListener(e -> player.next());
        endButton.addActionListener(e -> player.last());
        stepSlider.addChangeListener(e -> {
            if (!updating) player.jump(stepSlider.getValue());
        });
        delaySlider.addChangeListener(e -> player.setDelay(delaySlider.getValue() * 10));
        player.setDelay(delaySlider.getValue() * 10);
    }

    boolean instant() {
        return instantBox.isSelected();
    }

    boolean autoplay() {
        return autoplayBox.isSelected();
    }

    /** Refreshes the caption and every control from the player's state. */
    void update() {
        updating = true;
        Step s = player.current();
        int count = player.count();
        if (s != null) {
            caption.setText(s.caption());
            Color c = switch (s.kind()) {
                case ERROR -> Theme.ERROR;
                case SUCCESS -> Theme.SUCCESS;
                default -> Theme.ACCENT;
            };
            caption.setForeground(s.kind() == Step.Kind.NORMAL ? Theme.INK : c);
            setCaptionColor(c);
        }
        stepLabel.setText("Step " + (count == 0 ? 0 : player.index() + 1) + " / " + count);
        stepSlider.setMaximum(Math.max(0, count - 1));
        stepSlider.setValue(player.index());
        stepSlider.setEnabled(count > 1);
        boolean atStart = player.index() == 0;
        startButton.setEnabled(!atStart);
        backButton.setEnabled(!atStart);
        nextButton.setEnabled(!player.atEnd());
        endButton.setEnabled(!player.atEnd());
        playButton.setEnabled(count > 1);
        playButton.setText(player.isPlaying() ? "Pause" : player.atEnd() && count > 1 ? "Replay" : "Play");
        updating = false;
    }

    /** Shows an input problem without changing the current step. */
    void showMessage(String message) {
        caption.setText(message);
        caption.setForeground(Theme.ERROR);
        setCaptionColor(Theme.ERROR);
    }

    private void setCaptionColor(Color c) {
        captionCard.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, c));
    }

    private static FlatButton button(String text, String tip) {
        FlatButton b = new FlatButton(text, FlatButton.Style.SECONDARY);
        b.setToolTipText(tip);
        return b;
    }

    private static JLabel small(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.SMALL);
        l.setForeground(Theme.MUTED);
        return l;
    }
}
