package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.SessionDto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;


public class SeatMapDialog extends JDialog {

    private final ClientApi api;
    private final SessionDto session;

    private final JLabel title = new JLabel();
    private final SeatGrid grid = new SeatGrid();

    private final JButton zoomIn = new JButton("+");
    private final JButton zoomOut = new JButton("–");

    private final JButton reserve = new JButton("Забронировать");
    private final JLabel summary = new JLabel("Места не выбраны");


    private enum SeatState { FREE, TAKEN, SELECTED }
    private enum Zone { VIP, STANDARD, ECONOMY }


    private int priceVipCents;
    private int priceStandardCents;
    private int priceEconomyCents;


    private int seatSize = 28;   // scalable
    private int seatGap = 10;


    private int aisleAfterCol = -1; // set to cols/2 after load
    private int aisleGap = 28;      // px


    private int rows;
    private int cols;
    private Set<String> takenKeys = Collections.emptySet();


    private final LinkedHashSet<String> selectedKeys = new LinkedHashSet<>();

    public SeatMapDialog(Frame owner, ClientApi api, SessionDto session) {
        super(owner, "Выбор мест", true);
        this.api = api;
        this.session = session;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(owner);

        title.setText(session.movieTitle + " • " + session.startTimeIso + " • " + session.hallName);
        title.setBorder(new EmptyBorder(10, 14, 10, 14));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(buildLegend(), BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new EmptyBorder(0, 14, 10, 14));
        center.setOpaque(false);

        JScrollPane scroller = new JScrollPane(grid);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.getViewport().setOpaque(false);
        scroller.setOpaque(false);
        center.add(scroller, BorderLayout.CENTER);

        JPanel rightControls = new JPanel();
        rightControls.setOpaque(false);
        rightControls.setLayout(new BoxLayout(rightControls, BoxLayout.Y_AXIS));
        rightControls.setBorder(new EmptyBorder(0, 10, 0, 0));

        zoomIn.setFocusable(false);
        zoomOut.setFocusable(false);
        Dimension z = new Dimension(44, 36);
        zoomIn.setMaximumSize(z);
        zoomOut.setMaximumSize(z);

        zoomIn.addActionListener(e -> setZoom(seatSize + 4));
        zoomOut.addActionListener(e -> setZoom(seatSize - 4));

        rightControls.add(Box.createVerticalStrut(6));
        rightControls.add(zoomIn);
        rightControls.add(Box.createVerticalStrut(8));
        rightControls.add(zoomOut);
        rightControls.add(Box.createVerticalGlue());

        center.add(rightControls, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(10, 14, 12, 14));
        bottom.setOpaque(false);

        reserve.setEnabled(false);
        reserve.setFocusable(false);

        JPanel bottomRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomRight.setOpaque(false);
        bottomRight.add(summary);
        bottomRight.add(reserve);

        bottom.add(bottomRight, BorderLayout.EAST);

        reserve.addActionListener(e -> doReserve());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(0xF6F7FB));
        root.add(top, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        loadSeatmap();
    }

    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        legend.setOpaque(false);

        legend.add(pill(colorFor(Zone.STANDARD, true), "Стандарт"));
        legend.add(pill(colorFor(Zone.VIP, true), "VIP"));
        legend.add(pill(colorFor(Zone.ECONOMY, true), "Эконом"));
        legend.add(pill(new Color(0xB8BDC6), "Занято"));
        legend.add(pill(new Color(0x111827), "Выбрано"));

        return legend;
    }

    private JComponent pill(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setOpaque(true);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE4E7EE)),
                new EmptyBorder(2, 8, 2, 8)
        ));
        JLabel dot = new JLabel(" ");
        dot.setOpaque(true);
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(12, 12));
        dot.setBorder(BorderFactory.createLineBorder(new Color(0x000000), 0));
        dot.setToolTipText(text);

        JLabel t = new JLabel(text);
        t.setForeground(new Color(0x333333));

        p.add(dot);
        p.add(t);
        return p;
    }

    private void setZoom(int newSize) {
        newSize = Math.max(18, Math.min(46, newSize));
        seatSize = newSize;
        grid.recomputePreferredSize();
        grid.repaint();
    }

    private void loadSeatmap() {
        reserve.setEnabled(false);
        summary.setText("Загрузка...");

        SwingWorker<ClientApi.Seatmap, Void> w = new SwingWorker<ClientApi.Seatmap, Void>() {
            @Override
            protected ClientApi.Seatmap doInBackground() throws Exception {
                return api.seatmap(session.id);
            }

            @Override
            protected void done() {
                try {
                    ClientApi.Seatmap sm = get();
                    rows = sm.rows;
                    cols = sm.cols;

                    // middle aisle after half of columns
                    aisleAfterCol = (cols > 0) ? (cols / 2) : -1;

                    takenKeys = (sm.taken != null) ? sm.taken : Collections.<String>emptySet();

                    // prices (standard = base)
                    priceStandardCents = session.basePriceCents;
                    priceVipCents = (int) Math.round(session.basePriceCents * 1.5);      // +50%
                    priceEconomyCents = (int) Math.round(session.basePriceCents * 0.85); // -15%

                    selectedKeys.clear();

                    grid.recomputePreferredSize();
                    grid.repaint();
                    updateSummary();
                } catch (Exception ex) {
                    UiUtil.error(SeatMapDialog.this, ex.getMessage());
                    dispose();
                }
            }
        };
        w.execute();
    }

    private void updateSummary() {
        int count = selectedKeys.size();
        if (count == 0) {
            summary.setText("Места не выбраны");
            reserve.setEnabled(false);
            return;
        }

        int totalCents = 0;
        int vip = 0, std = 0, eco = 0;

        for (String k : selectedKeys) {
            String[] parts = k.split(":");
            int r = Integer.parseInt(parts[0]);

            Zone z = zoneFor(r);
            if (z == Zone.VIP) { totalCents += priceVipCents; vip++; }
            else if (z == Zone.ECONOMY) { totalCents += priceEconomyCents; eco++; }
            else { totalCents += priceStandardCents; std++; }
        }

        StringBuilder breakdown = new StringBuilder();
        if (vip > 0) breakdown.append("VIP: ").append(vip).append("  ");
        if (std > 0) breakdown.append("Стд: ").append(std).append("  ");
        if (eco > 0) breakdown.append("Эко: ").append(eco);

        summary.setText("Выбрано: " + count + " • " + breakdown.toString().trim()
                + " • Сумма: " + (totalCents / 100.0) + " BYN");
        reserve.setEnabled(true);
    }

    private void doReserve() {
        if (selectedKeys.isEmpty()) return;
        reserve.setEnabled(false);

        final List<SeatDto> seats = new ArrayList<>();
        for (String k : selectedKeys) {
            String[] parts = k.split(":");
            seats.add(new SeatDto(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
        }

        SwingWorker<ClientApi.ReservationResult, Void> w = new SwingWorker<ClientApi.ReservationResult, Void>() {
            @Override
            protected ClientApi.ReservationResult doInBackground() throws Exception {
                return api.createReservation(session.id, seats);
            }

            @Override
            protected void done() {
                try {
                    ClientApi.ReservationResult r = get();
                    UiUtil.info(SeatMapDialog.this,
                            "Бронь создана: #" + r.reservationId + "\n" +
                                    "Сумма (по серверу): " + (r.totalCents / 100.0) + " BYN\n" +
                                    "Откройте вкладку «Мои брони» для оплаты/отмены.");
                    dispose();
                } catch (Exception ex) {
                    UiUtil.error(SeatMapDialog.this, ex.getMessage());
                    loadSeatmap();
                }
            }
        };
        w.execute();
    }

    private Zone zoneFor(int row) {
        if (row == 1) return Zone.VIP;
        if (row == rows) return Zone.ECONOMY;
        return Zone.STANDARD;
    }

    private Color colorFor(Zone zone, boolean free) {
        if (!free) return new Color(0xB8BDC6); // taken
        switch (zone) {
            case VIP: return new Color(0x2F6BFF);
            case ECONOMY: return new Color(0xFF4D4D);
            default: return new Color(0x22A35A);
        }
    }

    private SeatState stateFor(int r, int c) {
        String key = r + ":" + c;
        if (takenKeys.contains(key)) return SeatState.TAKEN;
        if (selectedKeys.contains(key)) return SeatState.SELECTED;
        return SeatState.FREE;
    }

    private class SeatGrid extends JPanel {

        SeatGrid() {
            setOpaque(false);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    Point p = e.getPoint();
                    SeatHit hit = hitTest(p.x, p.y);
                    if (hit == null) return;

                    String key = hit.r + ":" + hit.c;
                    if (takenKeys.contains(key)) return;

                    if (selectedKeys.contains(key)) selectedKeys.remove(key);
                    else selectedKeys.add(key);

                    updateSummary();
                    repaint();
                }
            });
        }

        void recomputePreferredSize() {
            int gridW = cols * (seatSize + seatGap);
            if (aisleAfterCol > 0) gridW += aisleGap;

            int w = 40 + gridW + 40;
            int h = 110 + rows * (seatSize + seatGap) + 30;

            setPreferredSize(new Dimension(Math.max(800, w), Math.max(450, h)));
            revalidate();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int W = getWidth();


                int screenY = 30;
                int arcW = Math.min(760, W - 120);
                int arcX = (W - arcW) / 2;
                g.setColor(new Color(0xE6E8EF));
                g.fillRoundRect(arcX, screenY, arcW, 34, 24, 24);
                g.setColor(new Color(0xB9BECA));
                g.drawRoundRect(arcX, screenY, arcW, 34, 24, 24);

                g.setColor(new Color(0x9AA1AE));
                g.setFont(getFont().deriveFont(Font.BOLD, 12f));
                String label = "ЭКРАН";
                int lw = g.getFontMetrics().stringWidth(label);
                g.drawString(label, (W - lw) / 2, screenY + 22);


                int startY = 90;

                int gridW = cols * (seatSize + seatGap);
                if (aisleAfterCol > 0) gridW += aisleGap;

                int startX = Math.max(30, (W - gridW) / 2);


                g.setFont(getFont().deriveFont(12f));
                g.setColor(new Color(0x7B8290));
                for (int r = 1; r <= rows; r++) {
                    int y = startY + (r - 1) * (seatSize + seatGap) + seatSize - 8;
                    g.drawString(String.valueOf(r), startX - 30, y);
                    g.drawString(String.valueOf(r), startX + gridW + 10, y);
                }


                if (aisleAfterCol > 0) {
                    int aisleX = startX + aisleAfterCol * (seatSize + seatGap) + (aisleGap / 2);
                    g.setColor(new Color(0, 0, 0, 18));
                    g.drawLine(aisleX, startY - 10, aisleX, startY + rows * (seatSize + seatGap));
                }


                for (int r = 1; r <= rows; r++) {
                    Zone z = zoneFor(r);
                    for (int c = 1; c <= cols; c++) {
                        int x = startX + (c - 1) * (seatSize + seatGap);
                        if (aisleAfterCol > 0 && c > aisleAfterCol) x += aisleGap;

                        int y = startY + (r - 1) * (seatSize + seatGap);

                        SeatState st = stateFor(r, c);

                        Color fill;
                        if (st == SeatState.TAKEN) fill = new Color(0xC6CBD6);
                        else if (st == SeatState.SELECTED) fill = new Color(0x111827);
                        else fill = colorFor(z, true);

                        int rr = Math.max(8, seatSize / 3);


                        g.setColor(new Color(0, 0, 0, 18));
                        g.fillRoundRect(x + 1, y + 2, seatSize, seatSize, rr, rr);


                        g.setColor(fill);
                        g.fillRoundRect(x, y, seatSize, seatSize, rr, rr);


                        g.setColor(new Color(255, 255, 255, 80));
                        g.drawRoundRect(x, y, seatSize, seatSize, rr, rr);
                    }
                }

            } finally {
                g.dispose();
            }
        }

        private SeatHit hitTest(int mx, int my) {
            int W = getWidth();
            int startY = 90;

            int gridW = cols * (seatSize + seatGap);
            if (aisleAfterCol > 0) gridW += aisleGap;

            int startX = Math.max(30, (W - gridW) / 2);

            for (int r = 1; r <= rows; r++) {
                for (int c = 1; c <= cols; c++) {
                    int x = startX + (c - 1) * (seatSize + seatGap);
                    if (aisleAfterCol > 0 && c > aisleAfterCol) x += aisleGap;

                    int y = startY + (r - 1) * (seatSize + seatGap);

                    Rectangle rect = new Rectangle(x, y, seatSize, seatSize);
                    if (rect.contains(mx, my)) return new SeatHit(r, c);
                }
            }
            return null;
        }

        private class SeatHit {
            final int r, c;
            SeatHit(int r, int c) { this.r = r; this.c = c; }
        }
    }
}
