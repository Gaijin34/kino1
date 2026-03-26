package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.UserDto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CashierPanel extends JPanel {

    private final ClientApi api;

    private final JTextField reservationId = UiKit.textField();
    private final UiKit.RoundedButton refund = UiKit.danger("Сделать возврат");
    private final JLabel statusTitle = UiKit.sectionTitle("Подсказка");
    private final JTextArea statusText = UiKit.textArea();
    private final UiKit.RoundedButton refreshRecent = UiKit.ghost("Обновить список");
    private final UiKit.RoundedButton useSelected = UiKit.primary("Подставить ID");
    private final RecentReservationsModel recentModel = new RecentReservationsModel();
    private final JTable recentTable = new JTable(recentModel);

    public CashierPanel(ClientApi api) {
        this.api = api;
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        JPanel header = UiKit.page("Касса", "Возврат оплаченной брони по ID.");
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(14, 0));
        content.setOpaque(false);
        content.add(buildRefundCard(), BorderLayout.WEST);
        content.add(buildRecentCard(), BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));
        root.add(content, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);

        refund.addActionListener(e -> doRefund());
        refreshRecent.addActionListener(e -> loadRecentReservations());
        useSelected.addActionListener(e -> applySelectedReservationId());
        recentTable.getSelectionModel().addListSelectionListener(e -> updateSelectionState());

        statusText.setText(
                "Введите номер оплаченной брони и нажмите «Сделать возврат».\n\n" +
                "После возврата статус брони изменится на «Возврат», а места снова станут доступными для продажи."
        );
        updateSelectionState();
        loadRecentReservations();
    }

    private JComponent buildRefundCard() {
        JPanel card = UiKit.card();
        card.setPreferredSize(new Dimension(340, 0));
        card.setLayout(new BorderLayout(0, 16));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = UiKit.sectionTitle("Оформление возврата");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(10));

        reservationId.setColumns(14);
        reservationId.setPreferredSize(new Dimension(220, 42));
        reservationId.setMaximumSize(new Dimension(220, 42));

        JPanel idField = UiKit.labeled("ID брони", reservationId);
        idField.setOpaque(false);
        idField.setAlignmentX(Component.LEFT_ALIGNMENT);
        idField.setMaximumSize(new Dimension(260, 72));
        idField.setPreferredSize(new Dimension(260, 72));
        top.add(idField);
        top.add(Box.createVerticalStrut(10));

        JLabel helper = UiKit.subtitle("Можно выбрать бронь справа и автоматически подставить её ID.");
        helper.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(helper);
        top.add(Box.createVerticalStrut(12));

        refund.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(refund);
        top.add(Box.createVerticalStrut(18));

        JPanel tip = UiKit.card();
        tip.setLayout(new BorderLayout(0, 10));
        tip.setBackground(new Color(0x121722));
        tip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiKit.STROKE),
                new EmptyBorder(12, 12, 12, 12)
        ));
        tip.add(statusTitle, BorderLayout.NORTH);
        statusText.setEditable(false);
        statusText.setOpaque(false);
        statusText.setFocusable(false);
        statusText.setForeground(UiKit.MUTED);
        statusText.setBorder(new EmptyBorder(0, 0, 0, 0));
        tip.add(statusText, BorderLayout.CENTER);
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(tip);
        top.add(Box.createVerticalGlue());

        card.add(top, BorderLayout.NORTH);
        return card;
    }

    private JComponent buildRecentCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(UiKit.sectionTitle("Последние брони"));
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(UiKit.subtitle("Выберите нужную строку, чтобы быстро подставить ID для возврата."));
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        useSelected.setPreferredSize(new Dimension(140, 40));
        refreshRecent.setPreferredSize(new Dimension(150, 40));
        actions.add(useSelected);
        actions.add(refreshRecent);
        header.add(actions, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        UiKit.styleTable(recentTable);
        recentTable.setRowHeight(38);
        recentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recentTable.setAutoCreateRowSorter(true);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(155);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        center.setForeground(UiKit.TEXT);
        center.setBackground(UiKit.CARD);
        recentTable.getColumnModel().getColumn(0).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(4).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(5).setCellRenderer(center);
        recentTable.getColumnModel().getColumn(6).setCellRenderer(center);

        JScrollPane sc = UiKit.scroll(recentTable);
        sc.getViewport().setBackground(UiKit.CARD);
        card.add(sc, BorderLayout.CENTER);

        JLabel footer = UiKit.subtitle("Показываются последние 15 броней по всем пользователям.");
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void updateSelectionState() {
        useSelected.setEnabled(recentTable.getSelectedRow() >= 0);
    }

    private void applySelectedReservationId() {
        int viewRow = recentTable.getSelectedRow();
        if (viewRow < 0) return;
        int row = recentTable.convertRowIndexToModel(viewRow);
        RecentReservation rr = recentModel.getAt(row);
        reservationId.setText(String.valueOf(rr.id));
        statusTitle.setText("Выбрана бронь");
        statusText.setText("Подставлена бронь #" + rr.id + " пользователя «" + rr.username + "».\n\n" +
                rr.movieTitle + "\n" + rr.sessionText + "\n" + rr.seatsText + "\nСтатус: " + rr.statusText);
    }

    private void loadRecentReservations() {
        refreshRecent.setEnabled(false);
        useSelected.setEnabled(false);
        statusTitle.setText("Подсказка");
        statusText.setText("Загружаем последние брони…");

        SwingWorker<List<RecentReservation>, Void> w = new SwingWorker<List<RecentReservation>, Void>() {
            @Override protected List<RecentReservation> doInBackground() throws Exception {
                List<UserDto> users = api.adminListUsers();
                List<RecentReservation> items = new ArrayList<RecentReservation>();
                for (UserDto user : users) {
                    List<ReservationDto> reservations = api.adminUserReservations(user.id);
                    for (ReservationDto reservation : reservations) {
                        items.add(RecentReservation.of(user.username, reservation));
                    }
                }
                Collections.sort(items, new Comparator<RecentReservation>() {
                    @Override public int compare(RecentReservation a, RecentReservation b) {
                        int byTime = b.sortKey.compareTo(a.sortKey);
                        if (byTime != 0) return byTime;
                        return Long.compare(b.id, a.id);
                    }
                });
                if (items.size() > 15) {
                    return new ArrayList<RecentReservation>(items.subList(0, 15));
                }
                return items;
            }

            @Override protected void done() {
                refreshRecent.setEnabled(true);
                try {
                    List<RecentReservation> rows = get();
                    recentModel.setRows(rows);
                    if (rows.isEmpty()) {
                        statusTitle.setText("Подсказка");
                        statusText.setText("Пока нет броней для отображения. Когда появятся оплаты, они будут показаны здесь.");
                    } else {
                        statusTitle.setText("Подсказка");
                        statusText.setText("Выберите бронь из таблицы справа, чтобы не вводить ID вручную.");
                    }
                } catch (Exception ex) {
                    recentModel.setRows(new ArrayList<RecentReservation>());
                    statusTitle.setText("Ошибка загрузки");
                    statusText.setText(ex.getMessage());
                }
                updateSelectionState();
            }
        };
        w.execute();
    }

    private void doRefund() {
        try {
            final long id = Long.parseLong(reservationId.getText().trim());
            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.refundReservation(id);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        statusTitle.setText("Последняя операция");
                        statusText.setText("Возврат по брони #" + id + " выполнен успешно.\n\n" +
                                "Статус брони обновлен, места снова доступны для выбора.");
                        UiUtil.info(CashierPanel.this, "Возврат выполнен");
                        reservationId.setText("");
                        loadRecentReservations();
                    } catch (Exception ex) {
                        statusTitle.setText("Ошибка операции");
                        statusText.setText(ex.getMessage());
                        UiUtil.error(CashierPanel.this, ex.getMessage());
                    }
                }
            };
            w.execute();
        } catch (Exception ex) {
            statusTitle.setText("Ошибка ввода");
            statusText.setText("Введите корректный числовой ID брони, например: 15 или 108.");
            UiUtil.error(this, "Некорректный ID");
        }
    }

    private static final class RecentReservation {
        final long id;
        final String username;
        final String movieTitle;
        final String sessionText;
        final String seatsText;
        final String statusText;
        final String amountText;
        final String sortKey;

        private RecentReservation(long id, String username, String movieTitle, String sessionText,
                                  String seatsText, String statusText, String amountText, String sortKey) {
            this.id = id;
            this.username = username;
            this.movieTitle = movieTitle;
            this.sessionText = sessionText;
            this.seatsText = seatsText;
            this.statusText = statusText;
            this.amountText = amountText;
            this.sortKey = sortKey;
        }

        static RecentReservation of(String username, ReservationDto reservation) {
            String sessionText = formatSession(reservation.sessionStartIso);
            String seatsText = formatSeats(reservation.seats);
            String statusText = translateStatus(reservation.status);
            String amountText = String.format(java.util.Locale.US, "%.2f BYN", reservation.totalPriceCents / 100.0);
            String sortKey = reservation.sessionStartIso == null ? "" : reservation.sessionStartIso;
            return new RecentReservation(reservation.id, username, reservation.movieTitle, sessionText, seatsText, statusText, amountText, sortKey);
        }

        private static String formatSession(String iso) {
            if (iso == null || iso.trim().isEmpty()) return "—";
            try {
                LocalDateTime dt = LocalDateTime.parse(iso);
                return dt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            } catch (Exception ignored) {
                return iso.replace('T', ' ');
            }
        }

        private static String formatSeats(List<SeatDto> seats) {
            if (seats == null || seats.isEmpty()) return "—";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < seats.size(); i++) {
                SeatDto seat = seats.get(i);
                if (i > 0) sb.append(", ");
                sb.append((char)('A' + Math.max(0, seat.row - 1))).append(seat.col);
            }
            return sb.toString();
        }

        private static String translateStatus(String status) {
            if (status == null) return "—";
            if ("CREATED".equalsIgnoreCase(status)) return "Создана";
            if ("PAID".equalsIgnoreCase(status)) return "Оплачена";
            if ("CANCELED".equalsIgnoreCase(status)) return "Отменена";
            if ("REFUNDED".equalsIgnoreCase(status)) return "Возврат";
            return status;
        }
    }

    private static final class RecentReservationsModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Логин", "Фильм", "Сеанс", "Места", "Статус", "Сумма"};
        private List<RecentReservation> rows = new ArrayList<RecentReservation>();

        public void setRows(List<RecentReservation> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        public RecentReservation getAt(int row) {
            return rows.get(row);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }

        @Override public Object getValueAt(int rowIndex, int columnIndex) {
            RecentReservation r = rows.get(rowIndex);
            switch (columnIndex) {
                case 0: return r.id;
                case 1: return r.username;
                case 2: return r.movieTitle;
                case 3: return r.sessionText;
                case 4: return r.seatsText;
                case 5: return r.statusText;
                case 6: return r.amountText;
                default: return "";
            }
        }
    }
}
