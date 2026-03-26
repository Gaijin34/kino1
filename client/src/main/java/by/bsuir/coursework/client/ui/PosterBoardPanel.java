package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.MovieDto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class PosterBoardPanel extends JPanel {

    private static final int CARD_WIDTH = 308;
    private static final int CARD_GAP = 18;
    private static final int RAIL_SIDE_PAD = 22;

    private final ClientApi api;

    private final JPanel header = new JPanel(new BorderLayout());
    private final JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));

    private final JButton tabAll = tab("Все");
    private final JButton tabPrem = tab("Премьеры");
    private final JButton tabKids = tab("Детям");
    private final JButton tabExcl = tab("Эксклюзивно");

    private final JScrollPane scroller;
    private final JPanel rail = new JPanel();
    private final JPanel dots = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));

    private final JButton prev = circleArrow("‹");
    private final JButton next = circleArrow("›");

    private final Timer auto;
    private Timer smooth;

    private List<MovieDto> movies = new ArrayList<MovieDto>();
    private String filter = "ALL";

    public PosterBoardPanel(ClientApi api) {
        this.api = api;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));


        header.setOpaque(false);

        JLabel title = new JLabel("Афиша");
        title.setForeground(UiTheme.TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        JLabel right = new JLabel("Вся афиша  →");
        right.setForeground(UiTheme.TEXT);
        right.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        right.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { setFilter("ALL"); }
        });

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(title, BorderLayout.WEST);
        topRow.add(right, BorderLayout.EAST);

        tabs.setOpaque(false);
        tabs.add(tabAll);
        tabs.add(tabPrem);
        tabs.add(tabKids);
        tabs.add(tabExcl);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(topRow);
        top.add(Box.createVerticalStrut(12));
        top.add(tabs);
        top.add(Box.createVerticalStrut(14));

        add(top, BorderLayout.NORTH);


        rail.setOpaque(false);
        rail.setLayout(new FlowLayout(FlowLayout.LEFT, CARD_GAP, 0));
        rail.setBorder(new EmptyBorder(0, RAIL_SIDE_PAD, 0, RAIL_SIDE_PAD));

        scroller = new JScrollPane(rail,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.setViewportBorder(BorderFactory.createEmptyBorder());
        scroller.getViewport().setOpaque(false);
        scroller.getViewport().setBackground(UiTheme.BG);
        scroller.setOpaque(false);
        scroller.setBackground(UiTheme.BG);
        scroller.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        scroller.getHorizontalScrollBar().setOpaque(false);
        scroller.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scroller.getVerticalScrollBar().setOpaque(false);


        JLayeredPane layered = new JLayeredPane();
        layered.setLayout(null);
        layered.setOpaque(false);

        JPanel scWrap = new JPanel(new BorderLayout());
        scWrap.setOpaque(false);
        scWrap.add(scroller, BorderLayout.CENTER);

        layered.add(scWrap, Integer.valueOf(0));
        layered.add(prev, Integer.valueOf(1));
        layered.add(next, Integer.valueOf(1));


        dots.setOpaque(false);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(true);
        center.setBackground(UiTheme.BG);
        dots.setBackground(UiTheme.BG);
        center.add(layered, BorderLayout.CENTER);
        center.add(dots, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);


        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                Dimension d = center.getSize();
                layered.setPreferredSize(new Dimension(d.width, d.height-28));
                layered.setSize(d.width, d.height-28);
                scWrap.setBounds(0, 0, layered.getWidth(), layered.getHeight());
                int y = Math.max(0, layered.getHeight() - 108);
                prev.setBounds(24, y, 56, 56);
                next.setBounds(layered.getWidth()-80, y, 56, 56);
            }
        });


        prev.addActionListener(e -> page(-1));
        next.addActionListener(e -> page(+1));


        scroller.getViewport().addChangeListener(e -> updateDots());


        auto = new Timer(4500, e -> page(+1));
        auto.setRepeats(true);


        MouseAdapter pause = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { auto.stop(); }
            @Override public void mouseExited(MouseEvent e) { auto.restart(); }
        };
        rail.addMouseListener(pause);
        scroller.getViewport().addMouseListener(pause);

        setFilter("ALL");
        loadMovies();
        auto.start();
    }

    private static JButton tab(String text) {
        JButton b = new JButton(text);
        b.setFocusable(false);
        b.setForeground(UiTheme.MUTED);
        b.setBackground(new Color(0,0,0,0));
        b.setBorder(BorderFactory.createEmptyBorder(6, 2, 10, 2));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JButton circleArrow(String txt) {
        ArrowButton b = new ArrowButton(txt);
        b.setPreferredSize(new Dimension(56, 56));
        b.setMinimumSize(new Dimension(56, 56));
        b.setMaximumSize(new Dimension(56, 56));
        return b;
    }

    private void setActiveTab(JButton active) {
        JButton[] all = new JButton[]{tabAll, tabPrem, tabKids, tabExcl};
        for (JButton b : all) {
            if (b == active) {
                b.setForeground(UiTheme.TEXT);
                b.setBorder(BorderFactory.createMatteBorder(0,0,2,0, UiTheme.ACCENT));
            } else {
                b.setForeground(UiTheme.MUTED);
                b.setBorder(BorderFactory.createEmptyBorder(6,2,10,2));
            }
        }
    }

    private void setFilter(String f) {
        this.filter = f;
        if ("ALL".equals(f)) setActiveTab(tabAll);
        else if ("PREM".equals(f)) setActiveTab(tabPrem);
        else if ("KIDS".equals(f)) setActiveTab(tabKids);
        else setActiveTab(tabExcl);
        applyFilter();
    }

    private void hookTabs() {
        tabAll.addActionListener(e -> setFilter("ALL"));
        tabPrem.addActionListener(e -> setFilter("PREM"));
        tabKids.addActionListener(e -> setFilter("KIDS"));
        tabExcl.addActionListener(e -> setFilter("EXCL"));
    }

    private void loadMovies() {
        hookTabs();
        SwingWorker<List<MovieDto>, Void> w = new SwingWorker<List<MovieDto>, Void>() {
            @Override protected List<MovieDto> doInBackground() throws Exception { return api.listMovies(); }
            @Override protected void done() {
                try {
                    movies = get();
                    applyFilter();
                } catch (Exception ex) {
                    UiUtil.error(PosterBoardPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private boolean isPremiere(MovieDto m) {
        return PosterLibrary.metaFor(m.title).premiere;
    }

    private boolean isKids(MovieDto m) {
        String age = PosterLibrary.metaFor(m.title).age;
        return "0+".equals(age) || "6+".equals(age) || "12+".equals(age);
    }

    private boolean isExclusive(MovieDto m) {
        // simple demo: mark some by title hash
        return Math.abs(m.title.hashCode()) % 5 == 0;
    }

    private void applyFilter() {
        rail.removeAll();
        List<MovieDto> shown = new ArrayList<MovieDto>();
        for (MovieDto m : movies) {
            if ("PREM".equals(filter) && !isPremiere(m)) continue;
            if ("KIDS".equals(filter) && !isKids(m)) continue;
            if ("EXCL".equals(filter) && !isExclusive(m)) continue;
            shown.add(m);
        }
        for (MovieDto m : shown) rail.add(new PosterCard(m));

        rail.revalidate();
        rail.repaint();

        // reset scroll to start
        SwingUtilities.invokeLater(() -> {
            scroller.getHorizontalScrollBar().setValue(0);
            updateDots();
        });
    }

    private void page(int dir) {
        JViewport vp = scroller.getViewport();
        int viewW = vp.getWidth();
        int cur = vp.getViewPosition().x;
        int max = Math.max(0, rail.getPreferredSize().width - viewW);

        int step = pageStep();
        int currentPage = currentPageIndex(cur);
        int pages = totalPages();
        int targetPage = currentPage + dir;
        if (targetPage >= pages) targetPage = 0;
        if (targetPage < 0) targetPage = Math.max(0, pages - 1);

        int target = Math.min(max, targetScrollForPage(targetPage));
        smoothScrollTo(target);
    }

    private void smoothScrollTo(int targetX) {
        if (smooth != null && smooth.isRunning()) smooth.stop();
        final JScrollBar bar = scroller.getHorizontalScrollBar();
        final int start = bar.getValue();
        final int dist = targetX - start;
        final int steps = 18;
        smooth = new Timer(16, null);
        smooth.addActionListener(new ActionListener() {
            int i = 0;
            @Override public void actionPerformed(ActionEvent e) {
                i++;
                float t = Math.min(1f, i / (float) steps);
                // ease-out
                float tt = (float) (1 - Math.pow(1 - t, 3));
                bar.setValue(start + Math.round(dist * tt));
                if (t >= 1f) smooth.stop();
            }
        });
        smooth.start();
    }


    private int pageStep() {
        int itemStep = CARD_WIDTH + CARD_GAP;
        int viewW = Math.max(1, scroller.getViewport().getWidth() - RAIL_SIDE_PAD * 2);
        int visibleCards = Math.max(1, (viewW + CARD_GAP) / itemStep);
        return visibleCards * itemStep;
    }

    private int targetScrollForPage(int pageIdx) {
        if (pageIdx <= 0) return 0;
        return RAIL_SIDE_PAD + pageIdx * pageStep();
    }

    private int currentPageIndex(int scrollX) {
        int step = pageStep();
        if (step <= 0) return 0;
        int normalized = Math.max(0, scrollX - RAIL_SIDE_PAD);
        return Math.round(normalized / (float) step);
    }

    private int totalPages() {
        int count = rail.getComponentCount();
        if (count <= 0) return 1;
        int itemStep = CARD_WIDTH + CARD_GAP;
        int viewW = Math.max(1, scroller.getViewport().getWidth() - RAIL_SIDE_PAD * 2);
        int visibleCards = Math.max(1, (viewW + CARD_GAP) / itemStep);
        return Math.max(1, (int) Math.ceil(count / (double) visibleCards));
    }

    private void updateDots() {
        dots.removeAll();
        int viewW = scroller.getViewport().getWidth();
        if (viewW <= 0) { dots.revalidate(); dots.repaint(); return; }

        int pages = totalPages();
        int curX = scroller.getHorizontalScrollBar().getValue();
        int current = Math.min(Math.max(0, pages - 1), currentPageIndex(curX));

        for (int i = 0; i < pages; i++) {
            dots.add(dot(i == current, i));
        }
        dots.revalidate();
        dots.repaint();
    }

    private JComponent dot(boolean active, int pageIdx) {
        JPanel d = new JPanel();
        d.setOpaque(true);
        d.setBackground(active ? UiTheme.ACCENT : new Color(0x2A2F3C));
        d.setPreferredSize(new Dimension(active ? 16 : 8, 8));
        d.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        d.setBorder(new UiTheme.RoundedBorder(new Color(0,0,0,0), 999, 0));
        d.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                smoothScrollTo(targetScrollForPage(pageIdx));
            }
        });
        return d;
    }


    private static final class ArrowButton extends JButton {
        private final Color normal = new Color(0x1A1F2B);
        private final Color hover = new Color(0x2A3142);
        private final Color pressed = new Color(0x111622);

        ArrowButton(String text) {
            super(text);
            setFocusable(false);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setForeground(UiTheme.TEXT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(getFont().deriveFont(Font.BOLD, 26f));
            setMargin(new Insets(0, 0, 0, 0));
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = normal;
                if (getModel().isPressed()) bg = pressed;
                else if (getModel().isRollover()) bg = hover;

                g.setColor(bg);
                g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);

                g.setColor(new Color(255, 255, 255, 42));
                g.setStroke(new BasicStroke(1.2f));
                g.drawOval(0, 0, getWidth() - 1, getHeight() - 1);

                FontMetrics fm = g.getFontMetrics(getFont());
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 1;

                g.setFont(getFont());
                g.setColor(getForeground());
                g.drawString(getText(), tx, ty);
            } finally {
                g.dispose();
            }
        }
    }

    private final class PosterCard extends JPanel {
        private final MovieDto movie;

        PosterCard(MovieDto movie) {
            this.movie = movie;
            setOpaque(true);
            setBackground(UiTheme.CARD);
            setBorder(new UiTheme.RoundedBorder(UiTheme.STROKE, 24, 1));
            setPreferredSize(new Dimension(308, 560));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setLayout(new BorderLayout());

            PosterLibrary.Meta meta = PosterLibrary.metaFor(movie.title);

            java.awt.image.BufferedImage posterImage = PosterLibrary.loadPosterImage((movie.posterPath != null && !movie.posterPath.trim().isEmpty() ? movie.posterPath : meta.posterResource));
            PosterPreview img = new PosterPreview(posterImage);
            img.setPreferredSize(new Dimension(292, 392));
            img.setBorder(BorderFactory.createCompoundBorder(
                    new UiTheme.RoundedBorder(new Color(255,255,255,20), 20, 1),
                    new EmptyBorder(0, 0, 0, 0)
            ));

            JPanel bottom = new JPanel();
            bottom.setOpaque(true);
            bottom.setBackground(new Color(0x0C0D10, true));
            bottom.setBorder(new EmptyBorder(14, 16, 16, 16));
            bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
            bottom.setPreferredSize(new Dimension(308, 112));

            JLabel t = new JLabel("<html><div style='width:268px'>" + movie.title + "</div></html>");
            t.setForeground(UiTheme.TEXT);
            t.setFont(t.getFont().deriveFont(Font.BOLD, 15f));
            t.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel g = new JLabel(meta.genre);
            g.setForeground(new Color(0xB2B8C5));
            g.setFont(g.getFont().deriveFont(13f));
            JLabel d = new JLabel(meta.duration);
            d.setForeground(new Color(0xB2B8C5));
            d.setFont(d.getFont().deriveFont(Font.BOLD, 13f));

            bottom.add(t);
            bottom.add(Box.createVerticalStrut(6));
            bottom.add(g);
            bottom.add(Box.createVerticalStrut(4));
            bottom.add(d);


            JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            badges.setOpaque(false);
            badges.setBorder(new EmptyBorder(10, 10, 0, 0));
            badges.add(badge(meta.age));
            badges.add(badge(meta.lang));
            if (meta.premiere) badges.add(premBadge("Премьера"));

            JPanel posterWrap = new JPanel(new BorderLayout());
            posterWrap.setOpaque(false);
            posterWrap.setBorder(new EmptyBorder(10, 8, 0, 8));
            posterWrap.setPreferredSize(new Dimension(292, 424));
            posterWrap.add(badges, BorderLayout.NORTH);
            posterWrap.add(img, BorderLayout.CENTER);

            add(posterWrap, BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    Frame owner = (Frame) SwingUtilities.getWindowAncestor(PosterBoardPanel.this);
                    new MovieDetailsDialog(owner, api, movie.id).setVisible(true);
                }

                @Override public void mouseEntered(MouseEvent e) { setBackground(UiTheme.CARD2); repaint(); }
                @Override public void mouseExited(MouseEvent e) { setBackground(UiTheme.CARD); repaint(); }
            });
        }

        private final class PosterPreview extends JPanel {
            private final Image image;

            PosterPreview(Image img) {
                this.image = img;
                setOpaque(false);
            }

            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                try {
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g.setColor(new Color(0x0C1020));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    if (image != null) {
                        Shape old = g.getClip();
                        g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                        int iw = image.getWidth(null);
                        int ih = image.getHeight(null);
                        if (iw > 0 && ih > 0) {
                            double scale = Math.max(getWidth() / (double) iw, getHeight() / (double) ih);
                            int dw = Math.max(1, (int) Math.round(iw * scale));
                            int dh = Math.max(1, (int) Math.round(ih * scale));
                            int dx = (getWidth() - dw) / 2;
                            int dy = (getHeight() - dh) / 2;
                            g.drawImage(image, dx, dy, dw, dh, null);
                        }
                        GradientPaint gp = new GradientPaint(0, getHeight() * 0.55f, new Color(0,0,0,0), 0, getHeight(), new Color(0,0,0,120));
                        g.setPaint(gp);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setClip(old);
                    }
                } finally {
                    g.dispose();
                }
                super.paintComponent(g0);
            }
        }

        private JComponent badge(String text) {
            JLabel l = new JLabel(text);
            l.setOpaque(true);
            l.setBackground(new Color(0x0F1116));
            l.setForeground(UiTheme.TEXT);
            l.setBorder(new UiTheme.RoundedBorder(new Color(255,255,255,35), 16, 1));
            l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
            l.setBorder(BorderFactory.createCompoundBorder(
                    new UiTheme.RoundedBorder(new Color(255,255,255,35), 16, 1),
                    new EmptyBorder(4, 10, 4, 10)
            ));
            return l;
        }

        private JComponent premBadge(String text) {
            JLabel l = new JLabel(text);
            l.setOpaque(true);
            l.setBackground(new Color(0x7AF8D0));
            l.setForeground(new Color(0x0B1212));
            l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
            l.setBorder(BorderFactory.createCompoundBorder(
                    new UiTheme.RoundedBorder(new Color(255,255,255,30), 16, 1),
                    new EmptyBorder(4, 10, 4, 10)
            ));
            return l;
        }
    }
}
