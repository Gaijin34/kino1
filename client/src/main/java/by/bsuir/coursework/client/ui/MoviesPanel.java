package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.SessionDto;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MoviesPanel extends JPanel {

    private final ClientApi api;

    private final JTextField search = new JTextField();
    private final JButton searchBtn = new JButton("Поиск");

    private final DefaultListModel<MovieDto> moviesModel = new DefaultListModel<MovieDto>();
    private final JList<MovieDto> moviesList = new JList<MovieDto>(moviesModel);

    private final DefaultListModel<SessionDto> sessionsModel = new DefaultListModel<SessionDto>();
    private final JList<SessionDto> sessionsList = new JList<SessionDto>(sessionsModel);

    private final JButton bookBtn = new JButton("Выбрать места и забронировать");

    public MoviesPanel(ClientApi api) {
        this.api = api;
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel top = new JPanel(new BorderLayout(6,6));
        top.add(new JLabel("Поиск фильма:"), BorderLayout.WEST);
        top.add(search, BorderLayout.CENTER);
        top.add(searchBtn, BorderLayout.EAST);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.45);

        JPanel left = new JPanel(new BorderLayout(6,6));
        left.add(new JLabel("Фильмы"), BorderLayout.NORTH);
        left.add(new JScrollPane(moviesList), BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(6,6));
        right.add(new JLabel("Сеансы выбранного фильма"), BorderLayout.NORTH);
        right.add(new JScrollPane(sessionsList), BorderLayout.CENTER);
        right.add(bookBtn, BorderLayout.SOUTH);

        split.setLeftComponent(left);
        split.setRightComponent(right);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> loadMovies());
        moviesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSessions();
        });
        bookBtn.addActionListener(e -> book());

        loadMovies();
    }

    private void loadMovies() {
        searchBtn.setEnabled(false);
        moviesModel.clear();
        sessionsModel.clear();

        SwingWorker<List<MovieDto>, Void> w = new SwingWorker<List<MovieDto>, Void>() {
            @Override protected List<MovieDto> doInBackground() throws Exception {
                String q = search.getText().trim();
                if (q.isEmpty()) return api.listMovies();
                return api.searchMovies(q);
            }

            @Override protected void done() {
                searchBtn.setEnabled(true);
                try {
                    for (MovieDto m : get()) moviesModel.addElement(m);
                } catch (Exception ex) {
                    UiUtil.error(MoviesPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void loadSessions() {
        sessionsModel.clear();
        final MovieDto m = moviesList.getSelectedValue();
        if (m == null) return;

        SwingWorker<List<SessionDto>, Void> w = new SwingWorker<List<SessionDto>, Void>() {
            @Override protected List<SessionDto> doInBackground() throws Exception {
                return api.listSessions(m.id);
            }

            @Override protected void done() {
                try {
                    for (SessionDto s : get()) sessionsModel.addElement(s);
                } catch (Exception ex) {
                    UiUtil.error(MoviesPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void book() {
        final SessionDto s = sessionsList.getSelectedValue();
        if (s == null) { UiUtil.error(this, "Выберите сеанс"); return; }

        SeatMapDialog dlg = new SeatMapDialog((Frame) SwingUtilities.getWindowAncestor(this), api, s);
        dlg.setVisible(true);
    }
}
