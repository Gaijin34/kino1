package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.common.dto.SessionDto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;


public class MovieDetailsDialog extends JDialog {

    private final ClientApi api;
    private final long movieId;

    private final JLabel title = new JLabel("Загрузка...");
    private final JLabel subtitle = new JLabel(" ");
    private final JLabel poster = new JLabel();
    private final JTextArea desc = new JTextArea();
    private final JPanel metaWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel sessionsWrap = new JPanel();

    public MovieDetailsDialog(Frame owner, ClientApi api, long movieId) {
        super(owner, "Фильм", true);
        this.api = api;
        this.movieId = movieId;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setSize(1040, 700);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UiTheme.BG);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);

        setContentPane(root);
        UiUtil.installCloseOnEsc(this);
        loadData();
    }

    private JComponent buildHeader() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        title.setForeground(UiTheme.TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        subtitle.setForeground(UiTheme.MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(15f));

        metaWrap.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(8));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(12));
        left.add(metaWrap);

        JButton close = new JButton("×");
        close.setFocusable(false);
        close.setForeground(UiTheme.TEXT);
        close.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.setOpaque(false);
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setFont(close.getFont().deriveFont(Font.BOLD, 22f));
        close.setMargin(new Insets(0, 0, 0, 0));
        close.setPreferredSize(new Dimension(28, 28));
        close.setToolTipText("Закрыть");
        close.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                close.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                close.setForeground(UiTheme.TEXT);
            }
        });
        close.addActionListener(e -> dispose());

        top.add(left, BorderLayout.CENTER);
        top.add(close, BorderLayout.EAST);
        return top;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);

        JPanel posterCard = new JPanel(new BorderLayout());
        posterCard.setOpaque(true);
        posterCard.setBackground(UiTheme.CARD);
        posterCard.setBorder(UiTheme.roundedStroke(24));
        posterCard.setPreferredSize(new Dimension(290, 0));

        poster.setHorizontalAlignment(SwingConstants.CENTER);
        poster.setVerticalAlignment(SwingConstants.CENTER);
        poster.setOpaque(false);
        poster.setBorder(new EmptyBorder(8, 8, 8, 8));
        posterCard.add(poster, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 16));
        right.setOpaque(false);

        right.add(buildDescriptionCard(), BorderLayout.NORTH);
        right.add(buildSessionsCard(), BorderLayout.CENTER);

        body.add(posterCard, BorderLayout.WEST);
        body.add(right, BorderLayout.CENTER);
        return body;
    }

    private JComponent buildDescriptionCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setOpaque(true);
        card.setBackground(UiTheme.CARD);
        card.setBorder(UiTheme.roundedStroke(24));
        card.setPreferredSize(new Dimension(0, 280));

        JLabel heading = new JLabel("Описание");
        heading.setForeground(UiTheme.TEXT);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 17f));

        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setOpaque(true);
        desc.setBackground(UiTheme.CARD);
        desc.setForeground(UiTheme.TEXT);
        desc.setCaretColor(UiTheme.TEXT);
        desc.setFont(desc.getFont().deriveFont(15f));
        desc.setMargin(new Insets(4, 0, 0, 0));

        JScrollPane descScroll = new JScrollPane(desc);
        descScroll.setBorder(BorderFactory.createEmptyBorder());
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(true);
        descScroll.getViewport().setBackground(UiTheme.CARD);
        descScroll.setBackground(UiTheme.CARD);
        descScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        descScroll.setPreferredSize(new Dimension(0, 250));

        card.add(heading, BorderLayout.NORTH);
        card.add(descScroll, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildSessionsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setOpaque(true);
        card.setBackground(UiTheme.CARD);
        card.setBorder(UiTheme.roundedStroke(24));
        card.setPreferredSize(new Dimension(0, 290));

        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setOpaque(false);

        JLabel heading = new JLabel("Сеансы");
        heading.setForeground(UiTheme.TEXT);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 17f));

        JLabel hint = new JLabel("Выберите удобное время и перейдите к местам");
        hint.setForeground(UiTheme.MUTED);

        headingRow.add(heading, BorderLayout.WEST);
        headingRow.add(hint, BorderLayout.EAST);

        sessionsWrap.setOpaque(false);
        sessionsWrap.setLayout(new BoxLayout(sessionsWrap, BoxLayout.Y_AXIS));

        JScrollPane sc = new JScrollPane(sessionsWrap);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.setOpaque(false);
        sc.getViewport().setOpaque(false);
        sc.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sc.getVerticalScrollBar().setUnitIncrement(18);
        sc.setPreferredSize(new Dimension(0, 220));

        card.add(headingRow, BorderLayout.NORTH);
        card.add(sc, BorderLayout.CENTER);
        return card;
    }

    private void loadData() {
        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            MovieDto movie;
            List<SessionDto> sessions;

            @Override
            protected Void doInBackground() throws Exception {
                movie = api.movieDetails(movieId);
                sessions = api.listSessions(movieId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    applyMovie(movie, sessions);
                } catch (Exception ex) {
                    UiUtil.error(MovieDetailsDialog.this, ex.getMessage());
                    dispose();
                }
            }
        };
        w.execute();
    }

    private void applyMovie(MovieDto movie, List<SessionDto> sessions) {
        title.setText(movie.title);

        PosterLibrary.Meta meta = PosterLibrary.metaFor(movie.title);
        String duration = movie.durationMin > 0 ? movie.durationMin + " мин" : safe(meta.duration);
        subtitle.setText(joinMeta(safe(meta.genre), duration));

        desc.setText(movie.description == null || movie.description.trim().isEmpty()
                ? "Описание пока отсутствует."
                : movie.description.trim());
        desc.setCaretPosition(0);

        refreshMetaChips(movie, meta);
        refreshPoster(movie, meta);
        refreshSessions(sessions);
    }

    private void refreshMetaChips(MovieDto movie, PosterLibrary.Meta meta) {
        metaWrap.removeAll();
        metaWrap.add(chip(safe(meta.age)));
        metaWrap.add(chip(safe(meta.lang)));
        if (!safe(meta.genre).isEmpty()) metaWrap.add(chip(safe(meta.genre)));
        if (movie.durationMin > 0) metaWrap.add(chip(movie.durationMin + " мин"));
        if (meta.premiere) metaWrap.add(accentChip("Премьера"));
        metaWrap.revalidate();
        metaWrap.repaint();
    }

    private void refreshPoster(MovieDto movie, PosterLibrary.Meta meta) {
        ImageIcon ico = PosterLibrary.loadPosterIconCover((movie.posterPath != null && !movie.posterPath.trim().isEmpty() ? movie.posterPath : meta.posterResource), 274, 406);
        if (ico != null) {
            poster.setIcon(ico);
            poster.setText("");
        } else {
            poster.setIcon(null);
            poster.setText("<html><div style='text-align:center;width:220px;'>" + movie.title + "</div></html>");
            poster.setForeground(UiTheme.TEXT);
            poster.setFont(poster.getFont().deriveFont(Font.BOLD, 24f));
        }
    }

    private void refreshSessions(List<SessionDto> sessions) {
        sessionsWrap.removeAll();
        if (sessions == null || sessions.isEmpty()) {
            JLabel none = new JLabel("Нет доступных сеансов");
            none.setForeground(UiTheme.MUTED);
            none.setBorder(new EmptyBorder(8, 6, 8, 6));
            sessionsWrap.add(none);
        } else {
            for (SessionDto s : sessions) {
                sessionsWrap.add(sessionRow(s));
                sessionsWrap.add(Box.createVerticalStrut(10));
            }
        }
        sessionsWrap.revalidate();
        sessionsWrap.repaint();
    }

    private JComponent sessionRow(SessionDto s) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(true);
        row.setBackground(new Color(0x1A1F2C));
        row.setBorder(BorderFactory.createCompoundBorder(
                new UiTheme.RoundedBorder(UiTheme.STROKE, 20, 1),
                new EmptyBorder(16, 16, 16, 16)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel date = new JLabel(formatDate(s.startTimeIso));
        date.setForeground(UiTheme.TEXT);
        date.setFont(date.getFont().deriveFont(Font.BOLD, 15f));

        JLabel time = new JLabel(formatClock(s.startTimeIso));
        time.setForeground(UiTheme.MUTED);
        time.setFont(time.getFont().deriveFont(14f));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.add(smallChip("Цена: " + formatPrice(s.basePriceCents)));
        chips.add(smallChip("Стандартный зал"));

        left.add(date);
        left.add(Box.createVerticalStrut(4));
        left.add(time);
        left.add(Box.createVerticalStrut(8));
        left.add(chips);

        JButton book = UiTheme.pillButton("Выбрать места");
        book.setPreferredSize(new Dimension(172, 44));
        book.addActionListener(e -> {
            SeatMapDialog dlg = new SeatMapDialog((Frame) getOwner(), api, s);
            dlg.setVisible(true);
        });

        row.add(left, BorderLayout.CENTER);
        row.add(book, BorderLayout.EAST);
        return row;
    }

    private static JComponent chip(String text) {
        JLabel c = new JLabel(text);
        c.setForeground(UiTheme.TEXT);
        c.setOpaque(true);
        c.setBackground(new Color(0x1B2030));
        c.setBorder(BorderFactory.createCompoundBorder(
                new UiTheme.RoundedBorder(UiTheme.STROKE, 16, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return c;
    }

    private static JComponent accentChip(String text) {
        JLabel c = new JLabel(text);
        c.setForeground(new Color(0x08131A));
        c.setOpaque(true);
        c.setBackground(new Color(0x7FE6C1));
        c.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        return c;
    }

    private static JComponent smallChip(String text) {
        JLabel c = new JLabel(text);
        c.setForeground(UiTheme.MUTED);
        c.setOpaque(true);
        c.setBackground(new Color(0x151A24));
        c.setBorder(BorderFactory.createCompoundBorder(
                new UiTheme.RoundedBorder(UiTheme.STROKE, 14, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return c;
    }

    private static String formatDate(String iso) {
        try {
            LocalDateTime dt = LocalDateTime.parse(iso);
            return dt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        } catch (Exception e) {
            return iso;
        }
    }

    private static String formatClock(String iso) {
        try {
            LocalDateTime dt = LocalDateTime.parse(iso);
            return "Начало в " + dt.format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return iso;
        }
    }

    private static String formatPrice(long cents) {
        return String.format(Locale.US, "%.2f BYN", cents / 100.0).replace('.', ',');
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static String joinMeta(String a, String b) {
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a + " • " + b;
    }
}
