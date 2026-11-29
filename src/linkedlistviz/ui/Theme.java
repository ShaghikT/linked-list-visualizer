package linkedlistviz.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Set;

/** Colours and fonts in one place, so the look can be changed without touching drawing code. */
final class Theme {

    // ---- surfaces and text
    static final Color APP_BACKGROUND = new Color(0xF1F5F9);
    static final Color CANVAS = new Color(0xF8FAFC);
    static final Color CANVAS_DOT = new Color(0xDDE3EA);
    static final Color PANEL = Color.WHITE;
    static final Color LINE = new Color(0xE2E8F0);
    static final Color LINE_STRONG = new Color(0xCBD5E1);
    static final Color INK = new Color(0x0F172A);
    static final Color MUTED = new Color(0x64748B);
    static final Color FAINT = new Color(0x94A3B8);

    // ---- accent (buttons, highlights)
    static final Color ACCENT = new Color(0x4F46E5);
    static final Color ACCENT_DARK = new Color(0x4338CA);
    static final Color ACCENT_SOFT = new Color(0xEEF2FF);
    static final Color ACCENT_SOFT_HOVER = new Color(0xE0E7FF);

    // ---- node states: fill of the value cell, fill of the pointer cells, border
    record NodeStyle(Color fill, Color cellFill, Color border, Color ink) {
    }

    static final NodeStyle NODE = new NodeStyle(new Color(0xEEF2FF), new Color(0xE0E7FF), new Color(0x6366F1), INK);
    static final NodeStyle SENTINEL = new NodeStyle(new Color(0xF1F5F9), new Color(0xE2E8F0), new Color(0x94A3B8), MUTED);
    static final NodeStyle TOUCHED = new NodeStyle(new Color(0xFEF3C7), new Color(0xFDE68A), new Color(0xF59E0B), INK);
    static final NodeStyle FOUND = new NodeStyle(new Color(0xDCFCE7), new Color(0xBBF7D0), new Color(0x16A34A), INK);
    static final NodeStyle REMOVED = new NodeStyle(new Color(0xFEE2E2), new Color(0xFECACA), new Color(0xDC2626), INK);

    // ---- arrows and pointer labels
    static final Color NEXT_ARROW = new Color(0x475569);
    static final Color PREV_ARROW = new Color(0xA855F7);
    static final Color FIELD = new Color(0x2563EB);          // head, tail, header, trailer
    static final Color LOCAL = new Color(0xEA580C);          // walk, newest, curr, ...
    static final Color SHADOW = new Color(15, 23, 42, 22);

    // ---- messages and complexity badges
    static final Color ERROR = new Color(0xDC2626);
    static final Color SUCCESS = new Color(0x16A34A);
    static final Color FAST = new Color(0x15803D);
    static final Color FAST_SOFT = new Color(0xDCFCE7);
    static final Color SLOW = new Color(0xB45309);
    static final Color SLOW_SOFT = new Color(0xFEF3C7);

    // ---- fonts: the first one installed wins
    private static final Set<String> INSTALLED = Set.of(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
    static final String SANS_NAME = pick("Segoe UI", "Inter", "Helvetica Neue", "SF Pro Text", "Arial", Font.SANS_SERIF);
    static final String MONO_NAME = pick("Cascadia Mono", "Consolas", "JetBrains Mono", "Menlo", "DejaVu Sans Mono",
            Font.MONOSPACED);

    static final Font BODY = sans(Font.PLAIN, 13);
    static final Font BODY_BOLD = sans(Font.BOLD, 13);
    static final Font SECTION = sans(Font.BOLD, 11);
    static final Font TITLE = mono(Font.BOLD, 16);
    static final Font CAPTION = sans(Font.PLAIN, 16);
    static final Font NODE_VALUE = sans(Font.BOLD, 16);
    static final Font POINTER = sans(Font.BOLD, 12);
    static final Font SMALL = sans(Font.PLAIN, 11);
    static final Font CODE = mono(Font.PLAIN, 12);
    static final Font CODE_BOLD = mono(Font.BOLD, 12);
    static final Font OP = mono(Font.BOLD, 13);

    static Font sans(int style, float size) {
        return new Font(SANS_NAME, style, 12).deriveFont(size);
    }

    static Font mono(int style, float size) {
        return new Font(MONO_NAME, style, 12).deriveFont(size);
    }

    private static String pick(String... names) {
        for (String n : names) {
            if (INSTALLED.contains(n)) return n;
        }
        return names[names.length - 1];
    }

    private Theme() {
    }
}
