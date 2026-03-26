package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.UserRole;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final ClientApi api;

    private static final Color BG = new Color(0x0F1115);
    private static final Color HEADER = new Color(0x121722);
    private static final Color SIDEBAR = new Color(0x141A26);
    private static final Color SIDEBAR_ACTIVE = new Color(0x222B3C);
    private static final Color STROKE = new Color(0x2F3543);
    private static final Color TEXT = new Color(0xF3F4F6);
    private static final Color MUTED = new Color(0xA0A8B8);
    private static final Color ACCENT = new Color(0x4F6BFF);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardHost = new JPanel(cardLayout);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<String, NavButton>();

    public MainFrame(ClientApi api) {
        super("Кинотеатр — " + api.getUsername() + " (" + api.getRole() + ")");
        this.api = api;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(1340, 820);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);

        setContentPane(root);
        UiUtil.installTrueFullscreen(this);
        UiUtil.installExitFullscreenOnEsc(this);
        open("poster");
    }

    private JComponent buildHeader() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(HEADER);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, STROKE),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel brand = new JLabel("mooon");
        brand.setForeground(TEXT);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 30f));

        JLabel user = new JLabel("Пользователь " + api.getUsername() + "  |  Роль: " + api.getRole());
        user.setForeground(MUTED);
        user.setFont(user.getFont().deriveFont(14f));

        RoundedButton logout = new RoundedButton("Выйти", 14);
        logout.setBackground(new Color(0x20283A));
        logout.setForeground(TEXT);
        logout.setFont(logout.getFont().deriveFont(Font.BOLD, 13f));
        logout.setPreferredSize(new Dimension(92, 40));
        logout.setBorder(new EmptyBorder(9, 14, 9, 14));
        logout.addActionListener(e -> {
            try {
                api.logout();
            } catch (Exception ignored) {}
            dispose();
            new LoginFrame(new ClientApi("127.0.0.1", 5555)).setVisible(true);
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(user);
        right.add(logout);

        top.add(brand, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(SIDEBAR);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, STROKE));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(220, 100));

        side.add(Box.createVerticalStrut(18));

        addNavButton(side, "poster", "Афиша");
        addNavButton(side, "profile", "Профиль");

        if (api.getRole() == UserRole.STAFF || api.getRole() == UserRole.ADMIN) {
            addNavButton(side, "cashier", "Касса");
            addNavButton(side, "reports", "Отчёты");
        }
        if (api.getRole() == UserRole.ADMIN) {
            addNavButton(side, "admin", "Администрирование");
        }

        side.add(Box.createVerticalGlue());

        JLabel note = new JLabel("Cinema System");
        note.setForeground(new Color(0x667089));
        note.setBorder(new EmptyBorder(0, 18, 18, 18));
        side.add(note);

        return side;
    }

    private void addNavButton(JPanel parent, final String key, String text) {
        NavButton b = new NavButton(text);
        b.addActionListener(e -> open(key));
        navButtons.put(key, b);
        parent.add(b);
        parent.add(Box.createVerticalStrut(8));
    }

    private JComponent buildContent() {
        cardHost.setOpaque(true);
        cardHost.setBackground(BG);

        cardHost.add(wrapPanel(new PosterBoardPanel(api)), "poster");
        cardHost.add(wrapPanel(new ProfilePanel(api)), "profile");

        if (api.getRole() == UserRole.STAFF || api.getRole() == UserRole.ADMIN) {
            cardHost.add(wrapPanel(new CashierPanel(api)), "cashier");
            cardHost.add(wrapPanel(new ReportsPanel(api)), "reports");
        }
        if (api.getRole() == UserRole.ADMIN) {
            cardHost.add(wrapPanel(new AdminPanel(api)), "admin");
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(cardHost, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent wrapPanel(JComponent content) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(0, 0, 0, 0));
        outer.add(content, BorderLayout.CENTER);
        return outer;
    }

    private void open(String key) {
        cardLayout.show(cardHost, key);
        for (Map.Entry<String, NavButton> e : navButtons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
    }

    private class NavButton extends JButton {
        private boolean active;

        NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setForeground(MUTED);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(getFont().deriveFont(Font.BOLD, 15f));
            setBorder(new EmptyBorder(12, 18, 12, 18));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { repaint(); }
                @Override public void mouseExited(MouseEvent e) { repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? TEXT : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = null;
                if (active) fill = SIDEBAR_ACTIVE;
                else if (getModel().isRollover()) fill = new Color(0x1C2433);

                if (fill != null) {
                    g.setColor(fill);
                    g.fillRoundRect(10, 0, getWidth() - 20, getHeight(), 16, 16);
                }
                if (active) {
                    g.setColor(ACCENT);
                    g.fillRoundRect(10, 0, 4, getHeight(), 4, 4);
                }
            } finally {
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    private static class RoundedButton extends JButton {
        private final int radius;
        private Color normal;
        private Color hover;

        RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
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
                if (getModel().isPressed()) bg = new Color(Math.max(0, normal.getRed()-22), Math.max(0, normal.getGreen()-22), Math.max(0, normal.getBlue()-22));
                else if (getModel().isRollover()) bg = hover;

                g.setColor(bg);
                g.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
                g.setColor(new Color(255,255,255,22));
                g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);

                FontMetrics fm = g.getFontMetrics(getFont());
                int tx = (getWidth() - fm.stringWidth(getText()))/2;
                int ty = (getHeight() - fm.getHeight())/2 + fm.getAscent();
                g.setColor(getForeground());
                g.setFont(getFont());
                g.drawString(getText(), tx, ty);
            } finally { g.dispose(); }
        }
    }
}
