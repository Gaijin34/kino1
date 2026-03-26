package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.SalesRowDto;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final ClientApi api;
    private final ReportTableModel model = new ReportTableModel();
    private final JTable table = new JTable(model);
    private final UiKit.RoundedButton refresh = UiKit.ghost("Обновить (30 дней)");

    public ReportsPanel(ClientApi api) {
        this.api = api;
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        JPanel header = UiKit.page("Отчёты", "Сводка продаж по дням.");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(refresh);
        header.add(toolbar, BorderLayout.CENTER);

        UiKit.styleTable(table);

        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Продажи по дням"), BorderLayout.NORTH);
        card.add(UiKit.scroll(table), BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);
        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);

        refresh.addActionListener(e -> load());
        load();
    }

    private void load() {
        SwingWorker<List<SalesRowDto>, Void> w = new SwingWorker<List<SalesRowDto>, Void>() {
            @Override protected List<SalesRowDto> doInBackground() throws Exception {
                return api.reportSalesDaily();
            }
            @Override protected void done() {
                try {
                    model.setRows(get());
                } catch (Exception ex) {
                    UiUtil.error(ReportsPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private static class ReportTableModel extends AbstractTableModel {
        private final String[] cols = {"Дата", "Билетов", "Выручка"};
        private List<SalesRowDto> rows = new ArrayList<SalesRowDto>();

        void setRows(List<SalesRowDto> rows) {
            this.rows = rows != null ? rows : new ArrayList<SalesRowDto>();
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            SalesRowDto row = rows.get(rowIndex);
            switch (columnIndex) {
                case 0: return row.getDay();
                case 1: return row.getTickets();
                case 2: return row.getRevenueCents() / 100.0;
                default: return "";
            }
        }
    }
}
