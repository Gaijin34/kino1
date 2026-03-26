package by.bsuir.coursework.client.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiKit {
    private UiKit() {}

    public static final Color BG = new Color(0x0F1115);
    public static final Color PANEL = new Color(0x141820);
    public static final Color CARD = new Color(0x171A20);
    public static final Color FIELD = new Color(0x242833);
    public static final Color STROKE = new Color(0x2F3543);
    public static final Color TEXT = new Color(0xF3F4F6);
    public static final Color MUTED = new Color(0x9AA1AE);
    public static final Color ACCENT = new Color(0x4F6BFF);
    public static final Color SUCCESS = new Color(0x27C07D);
    public static final Color WARNING = new Color(0xF4B740);
    public static final Color DANGER = new Color(0xE85D75);

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 28f));
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(12.5f));
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        return l;
    }

    public static JPanel page(String title, String subtitle) {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title(title));
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            top.add(Box.createVerticalStrut(6));
            top.add(subtitle(subtitle));
        }
        root.add(top, BorderLayout.NORTH);
        return root;
    }

    public static RoundedPanel card() {
        RoundedPanel p = new RoundedPanel(20);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STROKE),
                new EmptyBorder(14, 14, 14, 14)
        ));
        return p;
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    public static JTextArea textArea() {
        JTextArea a = new JTextArea();
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBackground(FIELD);
        a.setForeground(TEXT);
        a.setCaretColor(TEXT);
        a.setBorder(new EmptyBorder(10, 12, 10, 12));
        a.setFont(a.getFont().deriveFont(14f));
        return a;
    }

    public static <T> JComboBox<T> comboBox(T[] values) {
        JComboBox<T> c = new JComboBox<T>(values);
        c.setBackground(FIELD);
        c.setForeground(TEXT);
        c.setBorder(BorderFactory.createEmptyBorder());
        c.setFocusable(false);
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? new Color(0x2A3140) : FIELD);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                return label;
            }
        });
        return c;
    }

    private static void styleField(JTextField f) {
        f.setBackground(FIELD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(new EmptyBorder(10, 12, 10, 12));
        f.setFont(f.getFont().deriveFont(14f));
    }

    public static JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(11.5f));
        p.add(l, BorderLayout.NORTH);

        RoundedPanel shell = new RoundedPanel(14);
        shell.setBackground(FIELD);
        shell.setBorder(BorderFactory.createLineBorder(STROKE));
        shell.setLayout(new BorderLayout());
        shell.add(field, BorderLayout.CENTER);

        p.add(shell, BorderLayout.CENTER);
        return p;
    }

    public static RoundedButton primary(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13.5f));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setPreferredSize(new Dimension(150, 42));
        return b;
    }

    public static RoundedButton ghost(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setBackground(new Color(0x20283A));
        b.setForeground(TEXT);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setPreferredSize(new Dimension(150, 42));
        return b;
    }

    public static RoundedButton danger(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setBackground(new Color(0x5A2030));
        b.setForeground(new Color(0xFFE8EE));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setPreferredSize(new Dimension(150, 42));
        return b;
    }

    public static RoundedButton success(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setBackground(new Color(0x163A31));
        b.setForeground(new Color(0xDDFBED));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setPreferredSize(new Dimension(150, 42));
        return b;
    }


    public static void styleCheckbox(JCheckBox box) {
        box.setOpaque(false);
        box.setForeground(TEXT);
        box.setFocusPainted(false);
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane sc = new JScrollPane(c);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setOpaque(false);
        sc.setOpaque(false);
        return sc;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(0x222B3C));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());
        table.setOpaque(true);

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(0x1B2130));
        header.setForeground(TEXT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 12.5f));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, STROKE));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(new Color(0x1B2130));
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        public RoundedPanel(int radius) { this.radius = radius; setOpaque(false); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            } finally {
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    public static class RoundedButton extends JButton {
        private final int radius;
        private Color normal;
        private Color hover;

        public RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { repaint(); }
                @Override public void mouseExited(MouseEvent e) { repaint(); }
                @Override public void mousePressed(MouseEvent e) { repaint(); }
                @Override public void mouseReleased(MouseEvent e) { repaint(); }
            });
        }

        @Override public void setBackground(Color bg) {
            super.setBackground(bg);
            this.normal = bg;
            this.hover = new Color(Math.min(255, bg.getRed()+14), Math.min(255, bg.getGreen()+14), Math.min(255, bg.getBlue()+14));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = normal;
                if (!isEnabled()) bg = new Color(0x33405B);
                else if (getModel().isPressed()) bg = new Color(Math.max(0, normal.getRed()-20), Math.max(0, normal.getGreen()-20), Math.max(0, normal.getBlue()-20));
                else if (getModel().isRollover()) bg = hover;
                g.setColor(bg);
                g.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
                g.setColor(new Color(255,255,255,20));
                g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);

                FontMetrics fm = g.getFontMetrics(getFont());
                int textWidth = fm.stringWidth(getText());
                int tx = Math.max(12, (getWidth() - textWidth)/2);
                int ty = (getHeight() - fm.getHeight())/2 + fm.getAscent();
                g.setColor(getForeground());
                g.setFont(getFont());
                g.drawString(getText(), tx, ty);
            } finally {
                g.dispose();
            }
        }
    }
}
