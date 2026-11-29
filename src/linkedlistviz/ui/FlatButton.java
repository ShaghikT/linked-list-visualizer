package linkedlistviz.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/** A flat, rounded button drawn by hand, so it looks the same on every operating system. */
final class FlatButton extends JButton {

    enum Style {
        PRIMARY,     // filled accent: the main action
        SECONDARY,   // white with a border
        OPERATION,   // soft accent with code font: a list method
        SELECTED     // a selected segment (list type)
    }

    private Style style;

    FlatButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);              // so Space never re-clicks a button by accident
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(style == Style.OPERATION ? Theme.OP : Theme.BODY_BOLD);
        setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
    }

    void setStyle(Style newStyle) {
        style = newStyle;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ButtonModel m = getModel();
        boolean hover = m.isRollover() && isEnabled();
        boolean pressed = m.isPressed() && isEnabled();

        Color fill;
        Color border = null;
        Color text;
        if (!isEnabled()) {
            fill = new Color(0xF1F5F9);
            text = Theme.FAINT;
        } else {
            switch (style) {
                case PRIMARY, SELECTED -> {
                    fill = pressed ? Theme.ACCENT_DARK.darker() : hover ? Theme.ACCENT_DARK : Theme.ACCENT;
                    text = Color.WHITE;
                }
                case OPERATION -> {
                    fill = pressed ? new Color(0xC7D2FE) : hover ? Theme.ACCENT_SOFT_HOVER : Theme.ACCENT_SOFT;
                    text = Theme.ACCENT_DARK;
                }
                default -> {
                    fill = pressed ? new Color(0xE2E8F0) : hover ? new Color(0xF8FAFC) : Color.WHITE;
                    border = Theme.LINE_STRONG;
                    text = Theme.INK;
                }
            }
        }
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10);
        g.setColor(fill);
        g.fill(shape);
        if (border != null) {
            g.setColor(border);
            g.draw(shape);
        }
        g.setFont(getFont());
        g.setColor(text);
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(getText(), x, y);
        g.dispose();
    }
}
