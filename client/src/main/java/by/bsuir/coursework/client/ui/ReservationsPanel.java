package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.dto.SeatDto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ReservationsPanel extends JPanel {

    private final ClientApi api;

    private final DefaultListModel<ReservationDto> model = new DefaultListModel<ReservationDto>();
    private final JList<ReservationDto> list = new JList<ReservationDto>(model);

    private final UiKit.RoundedButton refresh = UiKit.ghost("Обновить");
    private final UiKit.RoundedButton pay = UiKit.success("Оплатить");
    private final UiKit.RoundedButton cancel = UiKit.danger("Отменить");

    public ReservationsPanel(ClientApi api) {
        this.api = api;

        JPanel root = UiKit.page("Мои брони", "Ваши активные и завершённые бронирования.");
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(refresh);
        toolbar.add(pay);
        toolbar.add(cancel);
        root.add(toolbar, BorderLayout.CENTER);

        list.setBackground(UiKit.CARD);
        list.setForeground(UiKit.TEXT);
        list.setSelectionBackground(new Color(0x222B3C));
        list.setSelectionForeground(UiKit.TEXT);
        list.setCellRenderer(new ReservationCell());

        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Список броней"), BorderLayout.NORTH);
        card.add(UiKit.scroll(list), BorderLayout.CENTER);

        JPanel outer = new JPanel(new BorderLayout(0, 14));
        outer.setOpaque(false);
        outer.add(root, BorderLayout.NORTH);
        outer.add(card, BorderLayout.CENTER);

        add(outer, BorderLayout.CENTER);

        refresh.addActionListener(e -> load());
        pay.addActionListener(e -> doPay());
        cancel.addActionListener(e -> doCancel());

        load();
    }

    private void load() {
        model.clear();
        SwingWorker<List<ReservationDto>, Void> w = new SwingWorker<List<ReservationDto>, Void>() {
            @Override protected List<ReservationDto> doInBackground() throws Exception {
                return api.myReservations();
            }
            @Override protected void done() {
                try {
                    for (ReservationDto r : get()) model.addElement(r);
                } catch (Exception ex) {
                    UiUtil.error(ReservationsPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doPay() {
        final ReservationDto r = list.getSelectedValue();
        if (r == null) { UiUtil.error(this, "Выберите бронь"); return; }
        String method = (String) JOptionPane.showInputDialog(this, "Способ оплаты:", "Оплата",
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"CARD", "CASH"}, "CARD");
        if (method == null) return;

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.payReservation(r.id, method);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ReservationsPanel.this, "Оплачено");
                    load();
                } catch (Exception ex) {
                    UiUtil.error(ReservationsPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doCancel() {
        final ReservationDto r = list.getSelectedValue();
        if (r == null) { UiUtil.error(this, "Выберите бронь"); return; }
        if (JOptionPane.showConfirmDialog(this, "Отменить бронь #" + r.id + "?", "Подтверждение",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.cancelReservation(r.id);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ReservationsPanel.this, "Отменено");
                    load();
                } catch (Exception ex) {
                    UiUtil.error(ReservationsPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private static class ReservationCell extends JPanel implements ListCellRenderer<ReservationDto> {
        private final JLabel title = new JLabel();
        private final JLabel meta = new JLabel();
        private final JLabel status = new JLabel();
        private final JLabel price = new JLabel();

        ReservationCell() {
            setLayout(new BorderLayout(12, 8));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            setOpaque(true);

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

            title.setForeground(UiKit.TEXT);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
            meta.setForeground(UiKit.MUTED);
            meta.setFont(meta.getFont().deriveFont(12f));

            left.add(title);
            left.add(Box.createVerticalStrut(6));
            left.add(meta);

            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

            status.setFont(status.getFont().deriveFont(Font.BOLD, 12.5f));
            price.setForeground(UiKit.TEXT);
            price.setFont(price.getFont().deriveFont(Font.BOLD, 14f));
            status.setAlignmentX(Component.RIGHT_ALIGNMENT);
            price.setAlignmentX(Component.RIGHT_ALIGNMENT);

            right.add(status);
            right.add(Box.createVerticalStrut(10));
            right.add(price);

            add(left, BorderLayout.CENTER);
            add(right, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends ReservationDto> list, ReservationDto value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            title.setText("#" + value.id + " • " + value.movieTitle);
            meta.setText(value.sessionStartIso + " • " + seatsToText(value.seats));
            price.setText((value.totalPriceCents / 100.0) + " BYN");

            status.setText(value.status);
            if ("PAID".equals(value.status)) status.setForeground(UiKit.SUCCESS);
            else if ("CREATED".equals(value.status)) status.setForeground(UiKit.ACCENT);
            else if ("CANCELED".equals(value.status)) status.setForeground(UiKit.DANGER);
            else status.setForeground(UiKit.WARNING);

            setBackground(isSelected ? new Color(0x222B3C) : UiKit.CARD);
            return this;
        }

        private String seatsToText(List<SeatDto> seats) {
            if (seats == null || seats.isEmpty()) return "места не указаны";
            StringBuilder sb = new StringBuilder();
            for (SeatDto s : seats) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(s.row).append("-").append(s.col);
            }
            return sb.toString();
        }
    }
}
