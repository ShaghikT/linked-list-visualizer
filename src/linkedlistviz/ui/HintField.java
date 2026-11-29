package linkedlistviz.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

/** A small rounded text box that shows a grey hint (like "value") while it is empty. */
final class HintField extends JTextField {

    private final String hint;

    HintField(String hint, int columns) {
        super(columns);
        this.hint = hint;
        setFont(Theme.mono(java.awt.Font.BOLD, 13));
        setForeground(Theme.INK);
        setHorizontalAlignment(CENTER);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                selectAll();
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        // Space is the play/pause shortcut; inside a box it should do nothing instead.
        getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "ignore-space");
        getActionMap().put("ignore-space", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 8, 8);
        g.setColor(Color.WHITE);
        g.fill(shape);
        g.setColor(hasFocus() ? Theme.ACCENT : Theme.LINE_STRONG);
        g.setStroke(new java.awt.BasicStroke(hasFocus() ? 1.6f : 1f));
        g.draw(shape);
        g.dispose();
        super.paintComponent(g0);
        if (getText().isEmpty()) {
            Graphics2D h = (Graphics2D) g0.create();
            h.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            h.setFont(Theme.mono(java.awt.Font.PLAIN, 12));
            h.setColor(Theme.FAINT);
            FontMetrics fm = h.getFontMetrics();
            h.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            h.dispose();
        }
    }
}
