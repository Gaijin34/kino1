package by.bsuir.coursework.client.ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;


public final class UiTheme {

    public static final Color BG = new Color(0x0E0F12);
    public static final Color PANEL = new Color(0x14161B);
    public static final Color CARD = new Color(0x151821);
    public static final Color CARD2 = new Color(0x171A22);
    public static final Color STROKE = new Color(0x262B37);
    public static final Color MUTED = new Color(0x9AA3B2);
    public static final Color TEXT = new Color(0xE9EDF2);
    public static final Color ACCENT = new Color(0x4F6BFF);

    public static Border roundedStroke(int r) {
        return BorderFactory.createCompoundBorder(
                new RoundedBorder(STROKE, r, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }

    public static final class RoundedBorder implements Border {
        private final Color color;
        private final int radius;
        private final int thickness;

        public RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override public Insets getBorderInsets(Component c) {
            return new Insets(thickness+6, thickness+8, thickness+6, thickness+8);
        }

        @Override public boolean isBorderOpaque() { return false; }

        @Override
        public void paintBorder(Component c, Graphics g0, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(color);
                g.setStroke(new BasicStroke(thickness));
                int off = thickness;
                g.drawRoundRect(x+off, y+off, width-off*2-1, height-off*2-1, radius, radius);
            } finally {
                g.dispose();
            }
        }
    }

    public static JButton pillButton(String text) {
        JButton b = new JButton(text);
        b.setFocusable(false);
        b.setForeground(TEXT);
        b.setBackground(new Color(0x1B1F2A));
        b.setBorder(new RoundedBorder(STROKE, 18, 1));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        return b;
    }

    private UiTheme() {}
}
