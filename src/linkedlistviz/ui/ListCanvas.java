package linkedlistviz.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.Timer;

import linkedlistviz.step.NodeView;
import linkedlistviz.step.Slot;
import linkedlistviz.step.Snapshot;
import linkedlistviz.step.Step;

/**
 * Draws one step as the classic box-and-arrow diagram and animates between steps:
 * every node slides from where it was to where it is now, new nodes fade in, removed nodes fade out.
 */
final class ListCanvas extends JPanel implements Scrollable {

    private static final int NODE_H = 44;
    private static final int VALUE_W = 52;
    private static final int PTR_W = 22;
    private static final int LEFT = 60;
    private static final int CHAIN_Y = 215;
    private static final int ABOVE = 125;      // how far above the chain a new node floats
    private static final int BELOW = 150;      // how far below the chain a removed node drops
    private static final int ANIM_MS = 380;
    private static final double MIN_SCALE = 0.55;   // below this we scroll instead of shrinking

    private Step step;
    private int columns = 1;   // widest point of the current operation, so the zoom does not jump between steps
    private Step previous;
    private final Map<Integer, Point2D.Double> from = new HashMap<>();
    private final Map<Integer, Point2D.Double> to = new HashMap<>();
    private double t = 1;
    private long animStart;
    private final Timer anim;

    ListCanvas() {
        setBackground(Theme.CANVAS);
        anim = new Timer(15, e -> {
            t = Math.min(1, (System.nanoTime() - animStart) / 1e6 / ANIM_MS);
            if (t >= 1) ((Timer) e.getSource()).stop();
            repaint();
        });
    }

    void show(Step newStep, boolean animate) {
        Map<Integer, Point2D.Double> now = positions(ease(t));   // where things are right now, even mid-animation
        previous = step;
        step = newStep;
        boolean doubly = newStep.snapshot().hasPrevLinks();
        to.clear();
        for (NodeView n : newStep.snapshot().nodes()) {
            to.put(n.id(), slotCenter(newStep.slots().get(n.id()), doubly));
        }
        from.clear();
        from.putAll(now);
        if (animate && previous != null) {
            t = 0;
            animStart = System.nanoTime();
            anim.restart();
        } else {
            t = 1;
            anim.stop();
        }
        revalidate();
        repaint();
    }

    /** Number of columns the whole operation needs (set once per operation). */
    void setColumns(int cols) {
        columns = Math.max(1, cols);
    }

    private boolean doubly() {
        return step != null && step.snapshot().hasPrevLinks();
    }

    private int contentWidth() {
        return LEFT + columns * spacing(doubly()) + 30;
    }

    private static int contentHeight() {
        return CHAIN_Y + BELOW + 110;
    }

    /** Shrinks long lists to fit the window, down to MIN_SCALE. */
    private double scale() {
        double available = getParent() instanceof JViewport vp ? vp.getWidth() : contentWidth();
        return Math.max(MIN_SCALE, Math.min(1.0, available / contentWidth()));
    }

    @Override
    public Dimension getPreferredSize() {
        double s = scale();
        return new Dimension((int) Math.ceil(contentWidth() * s), (int) Math.ceil(contentHeight() * s));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return 200;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() instanceof JViewport vp && contentWidth() * MIN_SCALE <= vp.getWidth();
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport vp && contentHeight() * scale() <= vp.getHeight();
    }

    // ---------------------------------------------------------------- geometry

    private static int nodeW(boolean doubly) {
        return doubly ? 2 * PTR_W + VALUE_W : VALUE_W + PTR_W;
    }

    private static int spacing(boolean doubly) {
        return nodeW(doubly) + 52;
    }

    private static Point2D.Double slotCenter(Slot slot, boolean doubly) {
        double x = LEFT + slot.col() * spacing(doubly) + nodeW(doubly) / 2.0;
        double y = CHAIN_Y + (slot.row() < 0 ? -ABOVE : slot.row() > 0 ? BELOW : 0);
        return new Point2D.Double(x, y);
    }

    private Map<Integer, Point2D.Double> positions(double e) {
        Map<Integer, Point2D.Double> result = new HashMap<>();
        for (Map.Entry<Integer, Point2D.Double> entry : from.entrySet()) {
            if (!to.containsKey(entry.getKey())) result.put(entry.getKey(), entry.getValue());   // fading out
        }
        for (Map.Entry<Integer, Point2D.Double> entry : to.entrySet()) {
            Point2D.Double b = entry.getValue();
            Point2D.Double a = from.getOrDefault(entry.getKey(), b);
            result.put(entry.getKey(), new Point2D.Double(a.x + (b.x - a.x) * e, a.y + (b.y - a.y) * e));
        }
        return result;
    }

    private static double ease(double x) {
        return x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2;
    }

    // ---------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (step == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        Snapshot snap = step.snapshot();
        boolean doubly = snap.hasPrevLinks();
        double e = ease(t);
        Map<Integer, Point2D.Double> pos = positions(e);

        // a soft dot grid behind everything
        g.setColor(Theme.CANVAS_DOT);
        for (int gx = 12; gx < getWidth(); gx += 24) {
            for (int gy = 12; gy < getHeight(); gy += 24) g.fillRect(gx, gy, 2, 2);
        }

        // legend and null pointers stay full size; the diagram itself is zoomed to fit
        drawNullPointers(g, snap);
        drawLegend(g, doubly);
        double zoom = scale();
        double offsetY = Math.max(0, (getHeight() - 30 - contentHeight() * zoom) / 2);   // centre vertically
        g.translate(0, offsetY);
        g.scale(zoom, zoom);

        // 1. nodes that just disappeared fade out where they were
        if (previous != null && t < 1) {
            for (NodeView n : previous.snapshot().nodes()) {
                Point2D.Double p = pos.get(n.id());
                if (snap.node(n.id()) == null && p != null) {
                    boolean wasRemoved = previous.emphasisId() == n.id()
                            && previous.emphasis() == Step.Emphasis.REMOVED;
                    drawNode(g, n, p, doubly, wasRemoved ? Theme.REMOVED : Theme.NODE, wasRemoved, (float) (1 - e));
                }
            }
        }

        // 2. arrows under the nodes
        for (NodeView n : snap.nodes()) {
            Point2D.Double p = pos.get(n.id());
            float alpha = alpha(n.id(), e);
            if (n.nextId() != NodeView.NONE && pos.containsKey(n.nextId())) {
                drawNextArrow(g, p, pos.get(n.nextId()), doubly, alpha);
            }
            if (doubly && n.prevId() != NodeView.NONE && pos.containsKey(n.prevId())) {
                drawPrevArrow(g, p, pos.get(n.prevId()), alpha);
            }
        }

        // 3. the nodes
        Set<Integer> touched = snap.localLabels().keySet();
        for (NodeView n : snap.nodes()) {
            Theme.NodeStyle style = n.sentinel() ? Theme.SENTINEL : Theme.NODE;
            boolean dashed = false;
            if (touched.contains(n.id()) && !n.sentinel()) style = Theme.TOUCHED;
            if (n.id() == step.emphasisId()) {
                if (step.emphasis() == Step.Emphasis.FOUND) {
                    style = Theme.FOUND;
                } else if (step.emphasis() == Step.Emphasis.REMOVED) {
                    style = Theme.REMOVED;
                    dashed = true;
                }
            }
            drawNode(g, n, pos.get(n.id()), doubly, style, dashed, alpha(n.id(), e));
        }

        // 4. index numbers above the data nodes on the chain
        int index = 0;
        for (int id : snap.chain()) {
            NodeView n = snap.node(id);
            if (n.sentinel()) continue;
            Point2D.Double p = pos.get(id);
            g.setFont(Theme.SMALL);
            g.setColor(Theme.FAINT);
            g.drawString("[" + index + "]", (float) (p.x - nodeW(doubly) / 2.0 + 1), (float) (p.y - NODE_H / 2.0 - 5));
            index++;
        }

        // 5. pointer labels
        drawPointerLabels(g, snap, pos, e);

        // 6. empty list note
        if (snap.chainLabels().isEmpty() && snap.nodes().stream().noneMatch(n -> !n.sentinel())) {
            String text = doubly ? "No elements: header.next is trailer" : "The list is empty";
            double x = doubly ? LEFT + spacing(true) - 31 : LEFT + 90;
            double y = doubly ? CHAIN_Y + 75 : CHAIN_Y;
            drawCentered(g, text, x, y, Theme.sans(Font.BOLD, 16), Theme.FAINT);
        }
        g.dispose();
    }

    private float alpha(int id, double e) {
        return from.containsKey(id) ? 1f : (float) e;   // new nodes fade in
    }

    private void drawNode(Graphics2D g, NodeView n, Point2D.Double p, boolean doubly, Theme.NodeStyle style,
                          boolean dashed, float alpha) {
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        int w = nodeW(doubly);
        double x0 = p.x - w / 2.0;
        double y0 = p.y - NODE_H / 2.0;
        RoundRectangle2D box = new RoundRectangle2D.Double(x0, y0, w, NODE_H, 14, 14);
        double valueX = doubly ? x0 + PTR_W : x0;

        // soft shadow, then the value cell and the (slightly darker) pointer cells
        g.setColor(Theme.SHADOW);
        g.fill(new RoundRectangle2D.Double(x0 + 1, y0 + 4, w, NODE_H, 14, 14));
        g.setColor(style.cellFill());
        g.fill(box);
        java.awt.Shape oldClip = g.getClip();
        g.clip(box);
        g.setColor(style.fill());
        g.fill(new java.awt.geom.Rectangle2D.Double(valueX, y0, VALUE_W, NODE_H));
        g.setClip(oldClip);

        g.setColor(style.border());
        g.setStroke(dashed
                ? new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f, new float[] {6f, 4f}, 0f)
                : new BasicStroke(style == Theme.NODE || style == Theme.SENTINEL ? 1.6f : 2.2f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));
        Color divider = new Color(style.border().getRed(), style.border().getGreen(), style.border().getBlue(), 110);
        g.setColor(divider);
        if (doubly) g.draw(new Line2D.Double(valueX, y0 + 1, valueX, y0 + NODE_H - 1));
        g.draw(new Line2D.Double(valueX + VALUE_W, y0 + 1, valueX + VALUE_W, y0 + NODE_H - 1));

        if (!n.sentinel()) {
            Font font = Theme.NODE_VALUE;
            while (font.getSize2D() > 10 && g.getFontMetrics(font).stringWidth(n.label()) > VALUE_W - 8) {
                font = font.deriveFont(font.getSize2D() - 1f);   // shrink wide labels such as "WWWW"
            }
            drawCentered(g, n.label(), valueX + VALUE_W / 2.0, p.y, font, style.ink());
        }
        drawPointerCell(g, valueX + VALUE_W, y0, n.nextId() == NodeView.NONE, doubly ? p.y - 8 : p.y, style.border());
        if (doubly) drawPointerCell(g, x0, y0, n.prevId() == NodeView.NONE, p.y + 8, style.border());
        g.setComposite(old);
    }

    /** A null pointer is a diagonal slash; a real pointer is a dot where its arrow starts. */
    private static void drawPointerCell(Graphics2D g, double cellX, double y0, boolean isNull, double dotY, Color ink) {
        g.setColor(ink);
        if (isNull) {
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(cellX + 6, y0 + NODE_H - 8, cellX + PTR_W - 6, y0 + 8));
        } else {
            g.fill(new Ellipse2D.Double(cellX + PTR_W / 2.0 - 3.5, dotY - 3.5, 7, 7));
        }
    }

    private static void drawNextArrow(Graphics2D g, Point2D.Double p, Point2D.Double q, boolean doubly, float alpha) {
        int w = nodeW(doubly);
        double sx = p.x + w / 2.0 - PTR_W / 2.0;
        double sy = doubly ? p.y - 8 : p.y;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(Theme.NEXT_ARROW);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (q.x - p.x > w * 0.75) {
            // target is to the right: straight arrow into its left side
            double tx = q.x - w / 2.0;
            double ty = doubly ? q.y - 8 : q.y;
            g.draw(new Line2D.Double(sx, sy, tx, ty));
            arrowHead(g, sx, sy, tx, ty);
        } else {
            // target is behind us (or is us): curve underneath and come up into its bottom
            double dip = Math.max(p.y, q.y) + NODE_H / 2.0 + 34 + Math.min(40, Math.abs(p.x - q.x) * 0.05);
            double ex = q.x - w / 2.0 + 12;   // left part of the box, clear of the pointer labels
            double ey = q.y + NODE_H / 2.0;
            Path2D.Double path = new Path2D.Double();
            path.moveTo(sx, sy);
            path.curveTo(sx + 30, dip, ex, dip, ex, ey);
            g.draw(path);
            arrowHead(g, ex, dip, ex, ey);
        }
        g.setComposite(old);
    }

    private static void drawPrevArrow(Graphics2D g, Point2D.Double p, Point2D.Double q, float alpha) {
        int w = nodeW(true);
        double sx = p.x - w / 2.0 + PTR_W / 2.0;
        double sy = p.y + 8;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(Theme.PREV_ARROW);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (p.x - q.x > w * 0.75) {
            // target is to the left: straight arrow into its right side
            double tx = q.x + w / 2.0;
            double ty = q.y + 8;
            g.draw(new Line2D.Double(sx, sy, tx, ty));
            arrowHead(g, sx, sy, tx, ty);
        } else {
            // target is to the right (happens while reversing): curve over the top
            double top = Math.min(p.y, q.y) - NODE_H / 2.0 - 30 - Math.min(30, Math.abs(p.x - q.x) * 0.04);
            double ex = q.x + w / 2.0 - 12;   // right part of the box, clear of the pointer labels
            double ey = q.y - NODE_H / 2.0;
            Path2D.Double path = new Path2D.Double();
            path.moveTo(sx, sy);
            path.curveTo(sx - 30, top, ex, top, ex, ey);
            g.draw(path);
            arrowHead(g, ex, top, ex, ey);
        }
        g.setComposite(old);
    }

    private static void arrowHead(Graphics2D g, double fx, double fy, double tx, double ty) {
        double a = Math.atan2(ty - fy, tx - fx);
        double len = 10;
        double spread = 0.42;
        Path2D.Double head = new Path2D.Double();
        head.moveTo(tx, ty);
        head.lineTo(tx - len * Math.cos(a - spread), ty - len * Math.sin(a - spread));
        head.lineTo(tx - len * Math.cos(a + spread), ty - len * Math.sin(a + spread));
        head.closePath();
        g.fill(head);
    }

    // ---------------------------------------------------------------- labels

    private record Label(String text, Color color) {
    }

    private void drawPointerLabels(Graphics2D g, Snapshot snap, Map<Integer, Point2D.Double> pos, double e) {
        for (NodeView n : snap.nodes()) {
            Point2D.Double p = pos.get(n.id());
            Slot slot = step.slots().get(n.id());
            List<Label> fields = new ArrayList<>();
            for (String s : snap.fieldLabels().getOrDefault(n.id(), List.of())) fields.add(new Label(s, Theme.FIELD));
            List<Label> locals = new ArrayList<>();
            for (String s : snap.localLabels().getOrDefault(n.id(), List.of())) locals.add(new Label(s, Theme.LOCAL));
            float alpha = alpha(n.id(), e);
            if (slot.row() < 0) {
                List<Label> all = new ArrayList<>(fields);
                all.addAll(locals);
                stackAbove(g, p, all, alpha);
            } else if (slot.row() > 0) {
                List<Label> all = new ArrayList<>(fields);
                all.addAll(locals);
                stackBelow(g, p, all, alpha);
            } else {
                stackAbove(g, p, fields, alpha);
                stackBelow(g, p, locals, alpha);
            }
        }
    }

    private static void stackAbove(Graphics2D g, Point2D.Double p, List<Label> labels, float alpha) {
        if (labels.isEmpty()) return;
        double base = p.y - NODE_H / 2.0 - 34;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(labels.get(0).color());
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Line2D.Double(p.x, base + 9, p.x, p.y - NODE_H / 2.0 - 15));
        arrowHead(g, p.x, base + 9, p.x, p.y - NODE_H / 2.0 - 14);
        for (int i = 0; i < labels.size(); i++) pill(g, labels.get(i), p.x, base - i * 21);
        g.setComposite(old);
    }

    private static void stackBelow(Graphics2D g, Point2D.Double p, List<Label> labels, float alpha) {
        if (labels.isEmpty()) return;
        double base = p.y + NODE_H / 2.0 + 24;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(labels.get(0).color());
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Line2D.Double(p.x, base - 9, p.x, p.y + NODE_H / 2.0 + 3));
        arrowHead(g, p.x, base - 9, p.x, p.y + NODE_H / 2.0 + 2);
        for (int i = 0; i < labels.size(); i++) pill(g, labels.get(i), p.x, base + i * 21);
        g.setComposite(old);
    }

    private static void pill(Graphics2D g, Label label, double cx, double cy) {
        g.setFont(Theme.POINTER);
        FontMetrics fm = g.getFontMetrics();
        double w = fm.stringWidth(label.text()) + 14;
        RoundRectangle2D r = new RoundRectangle2D.Double(cx - w / 2, cy - 9, w, 18, 18, 18);
        g.setColor(label.color());
        g.fill(r);
        drawCentered(g, label.text(), cx, cy, Theme.POINTER, Color.WHITE);
    }

    private static void drawNullPointers(Graphics2D g, Snapshot snap) {
        double x = 16;
        double y = 20;
        List<Label> labels = new ArrayList<>();
        for (String s : snap.nullFields()) labels.add(new Label(s + " = null", Theme.FIELD));
        for (String s : snap.nullLocals()) labels.add(new Label(s + " = null", Theme.LOCAL));
        g.setFont(Theme.POINTER);
        for (Label l : labels) {
            double w = g.getFontMetrics().stringWidth(l.text()) + 14;
            pill(g, l, x + w / 2, y);
            x += w + 8;
        }
    }

    private void drawLegend(Graphics2D g, boolean doubly) {
        double y = getHeight() - 18;
        double x = 16;
        g.setFont(Theme.SMALL);
        x = legendLine(g, x, y, Theme.NEXT_ARROW, "next");
        if (doubly) x = legendLine(g, x, y, Theme.PREV_ARROW, "prev");
        x = legendPill(g, x, y, Theme.FIELD, "list field");
        x = legendPill(g, x, y, Theme.LOCAL, "local variable");
        x = legendBox(g, x, y, Theme.NODE.fill(), Theme.NODE.border(), "node");
        x = legendBox(g, x, y, Theme.TOUCHED.fill(), Theme.TOUCHED.border(), "a local points here");
        x = legendBox(g, x, y, Theme.FOUND.fill(), Theme.FOUND.border(), "found / current");
        legendBox(g, x, y, Theme.REMOVED.fill(), Theme.REMOVED.border(), "being removed");
    }

    private static double legendLine(Graphics2D g, double x, double y, Color c, String text) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new Line2D.Double(x, y, x + 22, y));
        arrowHead(g, x, y, x + 24, y);
        return legendText(g, x + 30, y, text);
    }

    private static double legendPill(Graphics2D g, double x, double y, Color c, String text) {
        g.setColor(c);
        g.fill(new RoundRectangle2D.Double(x, y - 6, 22, 12, 12, 12));
        return legendText(g, x + 28, y, text);
    }

    private static double legendBox(Graphics2D g, double x, double y, Color fill, Color border, String text) {
        RoundRectangle2D r = new RoundRectangle2D.Double(x, y - 7, 18, 14, 4, 4);
        g.setColor(fill);
        g.fill(r);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(r);
        return legendText(g, x + 24, y, text);
    }

    private static double legendText(Graphics2D g, double x, double y, String text) {
        g.setFont(Theme.SMALL);
        g.setColor(Theme.MUTED);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (float) x, (float) (y + fm.getAscent() / 2.0 - 1));
        return x + fm.stringWidth(text) + 18;
    }

    private static void drawCentered(Graphics2D g, String text, double cx, double cy, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        float x = (float) (cx - fm.stringWidth(text) / 2.0);
        float y = (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0);
        g.drawString(text, x, y);
    }
}
