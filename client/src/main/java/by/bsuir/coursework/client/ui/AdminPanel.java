package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.SessionDto;
import by.bsuir.coursework.common.dto.UserDto;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel {

    private final ClientApi api;

    private final JTextField newMovieTitle = UiKit.textField();
    private final JTextField newMovieDuration = UiKit.textField();
    private final JTextField newMovieRating = UiKit.textField();
    private final JTextArea newMovieDesc = UiKit.textArea();
    private final JTextField newMoviePoster = UiKit.textField();
    private final UiKit.RoundedButton browsePoster = UiKit.ghost("Выбрать постер");
    private final UiKit.RoundedButton createMovie = UiKit.primary("Добавить фильм");
    private final UiKit.RoundedButton saveMovie = UiKit.ghost("Сохранить фильм");
    private final UiKit.RoundedButton deleteMovie = UiKit.danger("Удалить фильм");
    private final JComboBox<MovieDto> movieEditorSelect = UiKit.comboBox(new MovieDto[0]);
    private Long editingMovieId = null;

    private final JComboBox<MovieDto> sessionMovie = UiKit.comboBox(new MovieDto[0]);
    private final JComboBox<HallOption> sessionHall = UiKit.comboBox(new HallOption[]{
            new HallOption(1, "Hall A · 9x16"),
            new HallOption(2, "Hall B · 8x14")
    });
    private final JTextField sessionDate = UiKit.textField();
    private final JTextField sessionTime = UiKit.textField();
    private final JTextField sessionPrice = UiKit.textField();
    private final UiKit.RoundedButton createSession = UiKit.success("Создать сеанс");
    private final UiKit.RoundedButton saveSession = UiKit.primary("Сохранить изменения");
    private final UiKit.RoundedButton deleteSession = UiKit.danger("Удалить сеанс");
    private final UiKit.RoundedButton clearSession = UiKit.ghost("Очистить форму");
    private final UiKit.RoundedButton refreshSessions = UiKit.ghost("Обновить сеансы");
    private final JComboBox<MovieFilterItem> sessionFilterMovie = UiKit.comboBox(new MovieFilterItem[]{new MovieFilterItem(null, "Все фильмы")});
    private final JTextField sessionFilterDate = UiKit.textField();
    private final JComboBox<String> sessionSort = UiKit.comboBox(new String[]{"Дата ↑", "Дата ↓", "Фильм А-Я", "Фильм Я-А", "Цена ↑", "Цена ↓"});
    private final SessionsTableModel sessionsModel = new SessionsTableModel();
    private final JTable sessionsTable = new JTable(sessionsModel);
    private Long editingSessionId = null;

    private final JTextField newUserName = UiKit.textField();
    private final JTextField newUserContact = UiKit.textField();
    private final JTextField newUserLastName = UiKit.textField();
    private final JTextField newUserFirstName = UiKit.textField();
    private final JTextField newUserCity = UiKit.textField();
    private final JPasswordField newUserPass = new JPasswordField();
    private final JPasswordField newUserPass2 = new JPasswordField();
    private final JComboBox<UserRole> newUserRole = UiKit.comboBox(UserRole.values());
    private final JCheckBox createAsActive = new JCheckBox("Активный пользователь");
    private final UiKit.RoundedButton createUser = UiKit.primary("Создать пользователя");

    private final UsersTableModel usersModel = new UsersTableModel();
    private final JTable usersTable = new JTable(usersModel);
    private final UiKit.RoundedButton refreshUsers = UiKit.ghost("Обновить список");
    private final UiKit.RoundedButton banToggle = UiKit.danger("Бан / разбан");
    private final UiKit.RoundedButton loadReservations = UiKit.ghost("Показать брони");

    private final ReservationsTableModel resModel = new ReservationsTableModel();
    private final JTable resTable = new JTable(resModel);
    private final UiKit.RoundedButton resCancel = UiKit.danger("Отменена");
    private final UiKit.RoundedButton resMarkPaid = UiKit.success("Оплачена");
    private final UiKit.RoundedButton resRefund = UiKit.ghost("Возврат");

    public AdminPanel(ClientApi api) {
        this.api = api;
        setLayout(new BorderLayout());
        setBackground(UiKit.BG);

        JPanel page = UiKit.page("Администрирование", "Фильмы, пользователи, управление бронями и расписанием.");
        add(page, BorderLayout.NORTH);

        JPanel top = new JPanel(new GridLayout(1, 2, 14, 0));
        top.setOpaque(false);
        JComponent movieCard = buildMovieCard();
        movieCard.setPreferredSize(new Dimension(0, 640));
        JComponent userCard = buildCreateUserCard();
        userCard.setPreferredSize(new Dimension(0, 640));
        top.add(movieCard);
        top.add(userCard);

        UiKit.styleTable(usersTable);
        UiKit.styleTable(resTable);
        UiKit.styleTable(sessionsTable);
        styleAdminControls();

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        usersTable.getColumnModel().getColumn(3).setCellRenderer(center);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildUsersCard(), buildReservationsCard());
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setDividerLocation(560);
        split.setResizeWeight(0.55);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));
        centerPanel.add(top, BorderLayout.NORTH);
        centerPanel.add(split, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        newMovieDuration.setText("120");
        newMovieRating.setText("PG-13");
        sessionDate.setText(LocalDate.now().plusDays(1).toString());
        sessionTime.setText("19:00");
        sessionPrice.setText("16.50");

        browsePoster.addActionListener(e -> choosePosterFile());
        createMovie.addActionListener(e -> doCreateMovie());
        saveMovie.addActionListener(e -> doSaveMovie());
        deleteMovie.addActionListener(e -> doDeleteMovie());
        movieEditorSelect.addActionListener(e -> loadSelectedMovieToForm());
        createSession.addActionListener(e -> doCreateSession());
        saveSession.addActionListener(e -> doUpdateSession());
        deleteSession.addActionListener(e -> doDeleteSession());
        refreshSessions.addActionListener(e -> refreshSessionsList());
        sessionFilterMovie.addActionListener(e -> refreshSessionsList());
        sessionFilterDate.addActionListener(e -> refreshSessionsList());
        sessionSort.addActionListener(e -> refreshSessionsList());
        clearSession.addActionListener(e -> clearSessionForm());
        sessionsTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillFormFromSelectedSession(); });

        createUser.addActionListener(e -> doCreateUser());
        refreshUsers.addActionListener(e -> doRefreshUsers());
        banToggle.addActionListener(e -> doToggleBan());
        loadReservations.addActionListener(e -> doLoadReservations());
        resCancel.addActionListener(e -> doSetReservationStatus("CANCELED"));
        resMarkPaid.addActionListener(e -> doSetReservationStatus("PAID"));
        resRefund.addActionListener(e -> doSetReservationStatus("REFUNDED"));

        refreshMoviesForSessions();
        doRefreshUsers();
        refreshSessionsList();
    }

    private void styleAdminControls() {
        createUser.setPreferredSize(new Dimension(210, 42));
        createUser.setMinimumSize(new Dimension(210, 42));
        createUser.setMaximumSize(new Dimension(260, 42));
        createSession.setPreferredSize(new Dimension(190, 42));
        saveSession.setPreferredSize(new Dimension(190, 42));
        deleteSession.setPreferredSize(new Dimension(160, 42));
        clearSession.setPreferredSize(new Dimension(150, 42));
        saveMovie.setPreferredSize(new Dimension(170, 42));
        deleteMovie.setPreferredSize(new Dimension(160, 42));
        browsePoster.setPreferredSize(new Dimension(170, 42));
        UiKit.styleCheckbox(createAsActive);
        createAsActive.setSelected(true);

        resCancel.setPreferredSize(new Dimension(150, 42));
        resMarkPaid.setPreferredSize(new Dimension(150, 42));
        resRefund.setPreferredSize(new Dimension(150, 42));

        newUserRole.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setText(roleLabel(value));
                return label;
            }
        });
    }

    private static String roleLabel(Object value) {
        if (value == null) return "";
        if (!(value instanceof UserRole)) return String.valueOf(value);
        UserRole role = (UserRole) value;
        switch (role) {
            case ADMIN: return "Администратор";
            case STAFF: return "Сотрудник";
            case GUEST: return "Гость";
            default: return role.name();
        }
    }

    private static String reservationStatusLabel(String status) {
        if (status == null) return "";
        if ("CANCELED".equalsIgnoreCase(status)) return "Отменена";
        if ("PAID".equalsIgnoreCase(status)) return "Оплачена";
        if ("REFUNDED".equalsIgnoreCase(status)) return "Возврат";
        if ("NEW".equalsIgnoreCase(status)) return "Новая";
        return status;
    }

    private JComponent buildPosterPicker() {
        newMoviePoster.setEditable(false);
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.add(newMoviePoster, BorderLayout.CENTER);
        row.add(browsePoster, BorderLayout.EAST);
        return UiKit.labeled("Постер", row);
    }

    private void choosePosterFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите постер фильма");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Изображения", "jpg", "jpeg", "png", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            newMoviePoster.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private JComponent buildMovieCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Фильмы и расписание"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(UiKit.subtitle("Сначала добавьте фильм, затем создайте, отредактируйте или удалите нужные сеансы."));
        body.add(Box.createVerticalStrut(8));

        body.add(UiKit.sectionTitle("Добавить / редактировать фильм"));
        body.add(Box.createVerticalStrut(10));
        body.add(UiKit.labeled("Выберите фильм для редактирования", movieEditorSelect));
        body.add(Box.createVerticalStrut(10));
        body.add(UiKit.labeled("Название", newMovieTitle));
        body.add(Box.createVerticalStrut(10));
        body.add(UiKit.labeled("Длительность (мин)", newMovieDuration));
        body.add(Box.createVerticalStrut(10));
        body.add(UiKit.labeled("Рейтинг", newMovieRating));
        body.add(Box.createVerticalStrut(10));
        body.add(buildPosterPicker());
        body.add(Box.createVerticalStrut(10));
        JScrollPane descScroll = new JScrollPane(newMovieDesc);
        descScroll.setBorder(BorderFactory.createEmptyBorder());
        descScroll.getViewport().setOpaque(false);
        descScroll.setOpaque(false);
        descScroll.setPreferredSize(new Dimension(100, 56));
        body.add(UiKit.labeled("Описание", descScroll));

        JPanel movieActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        movieActions.setOpaque(false);
        movieActions.add(deleteMovie);
        movieActions.add(saveMovie);
        movieActions.add(createMovie);
        body.add(Box.createVerticalStrut(10));
        body.add(movieActions);

        body.add(Box.createVerticalStrut(18));
        JSeparator sep = new JSeparator();
        sep.setForeground(UiKit.STROKE);
        sep.setBackground(UiKit.STROKE);
        body.add(sep);
        body.add(Box.createVerticalStrut(16));

        body.add(UiKit.sectionTitle("Управление сеансами"));
        body.add(Box.createVerticalStrut(8));
        body.add(UiKit.subtitle("Выберите фильм, зал, дату, время и цену. Можно создать новый сеанс или изменить существующий."));
        body.add(Box.createVerticalStrut(8));
        body.add(UiKit.labeled("Фильм", sessionMovie));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Зал", sessionHall), UiKit.labeled("Цена (BYN)", sessionPrice)));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Дата (YYYY-MM-DD)", sessionDate), UiKit.labeled("Время (HH:MM)", sessionTime)));
        body.add(Box.createVerticalStrut(10));

        JPanel sessionActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sessionActions.setOpaque(false);
        sessionActions.add(createSession);
        sessionActions.add(saveSession);
        sessionActions.add(deleteSession);
        sessionActions.add(clearSession);
        body.add(sessionActions);

        body.add(Box.createVerticalStrut(18));
        body.add(UiKit.sectionTitle("Все сеансы"));
        body.add(Box.createVerticalStrut(8));
        body.add(twoCol(UiKit.labeled("Фильтр по фильму", sessionFilterMovie), UiKit.labeled("Фильтр по дате (YYYY-MM-DD)", sessionFilterDate)));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Сортировка", sessionSort), buttonWrap(refreshSessions)));
        body.add(Box.createVerticalStrut(10));
        JScrollPane sessScroll = UiKit.scroll(sessionsTable);
        sessScroll.setPreferredSize(new Dimension(100, 230));
        body.add(sessScroll);
        body.add(Box.createVerticalStrut(8));
        body.add(UiKit.subtitle("Выберите строку в таблице, чтобы загрузить сеанс в форму выше для редактирования."));

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JComponent buttonWrap(JButton b) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        p.setOpaque(false);
        p.add(b);
        return p;
    }

    private JComponent buildCreateUserCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Создать пользователя"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel hint = UiKit.subtitle("Быстрое создание сотрудника или гостя: логин, контакт, имя и права доступа.");
        body.add(hint);
        body.add(Box.createVerticalStrut(8));

        body.add(twoCol(UiKit.labeled("Логин", newUserName), UiKit.labeled("Контакт", newUserContact)));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Фамилия", newUserLastName), UiKit.labeled("Имя", newUserFirstName)));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Пароль", newUserPass), UiKit.labeled("Повтор пароля", newUserPass2)));
        body.add(Box.createVerticalStrut(10));
        body.add(twoCol(UiKit.labeled("Город", newUserCity), UiKit.labeled("Роль", newUserRole)));
        body.add(Box.createVerticalStrut(8));
        body.add(createAsActive);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(createUser);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        card.add(scroll, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildUsersCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Пользователи"), BorderLayout.NORTH);
        card.add(UiKit.scroll(usersTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(refreshUsers);
        actions.add(banToggle);
        actions.add(loadReservations);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildReservationsCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiKit.sectionTitle("Брони выбранного пользователя"), BorderLayout.NORTH);
        card.add(UiKit.scroll(resTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(resCancel);
        actions.add(resMarkPaid);
        actions.add(resRefund);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JComponent twoCol(JComponent left, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.add(left);
        row.add(right);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        row.setPreferredSize(new Dimension(10, 76));
        return row;
    }

    private void refreshMoviesForSessions() {
        SwingWorker<List<MovieDto>, Void> w = new SwingWorker<List<MovieDto>, Void>() {
            @Override protected List<MovieDto> doInBackground() throws Exception { return api.listMovies(); }
            @Override protected void done() {
                try {
                    List<MovieDto> movies = get();
                    DefaultComboBoxModel<MovieDto> model = new DefaultComboBoxModel<MovieDto>();
                    DefaultComboBoxModel<MovieFilterItem> filterModel = new DefaultComboBoxModel<MovieFilterItem>();
                    filterModel.addElement(new MovieFilterItem(null, "Все фильмы"));
                    for (MovieDto movie : movies) {
                        model.addElement(movie);
                        filterModel.addElement(new MovieFilterItem(movie, movie.title));
                    }
                    sessionMovie.setModel(model);
                    movieEditorSelect.setModel(modelFromMovies(movies));
                    sessionFilterMovie.setModel(filterModel);
                    if (model.getSize() > 0) sessionMovie.setSelectedIndex(0);
                    if (movieEditorSelect.getItemCount() > 0 && editingMovieId == null) movieEditorSelect.setSelectedIndex(0);
                    loadSelectedMovieToForm();
                } catch (Exception ex) {
                    UiUtil.error(AdminPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void refreshSessionsList() {
        MovieFilterItem selected = (MovieFilterItem) sessionFilterMovie.getSelectedItem();
        final Long movieId = selected == null || selected.movie == null ? null : selected.movie.id;
        SwingWorker<List<SessionDto>, Void> w = new SwingWorker<List<SessionDto>, Void>() {
            @Override protected List<SessionDto> doInBackground() throws Exception { return api.adminListSessions(movieId); }
            @Override protected void done() {
                try {
                    java.util.List<SessionDto> list = get();
                    String dateFilter = sessionFilterDate.getText() == null ? "" : sessionFilterDate.getText().trim();
                    if (!dateFilter.isEmpty()) {
                        java.util.List<SessionDto> filtered = new java.util.ArrayList<SessionDto>();
                        for (SessionDto s : list) {
                            if (s.startTimeIso != null && s.startTimeIso.startsWith(dateFilter)) filtered.add(s);
                        }
                        list = filtered;
                    }
                    sortSessions(list);
                    sessionsModel.setSessions(list);
                } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
            }
        };
        w.execute();
    }

    private void fillFormFromSelectedSession() {
        SessionDto s = selectedSession();
        if (s == null) return;
        editingSessionId = s.id;
        for (int i = 0; i < sessionMovie.getItemCount(); i++) {
            MovieDto m = sessionMovie.getItemAt(i);
            if (m != null && m.id == s.movieId) { sessionMovie.setSelectedIndex(i); break; }
        }
        for (int i = 0; i < movieEditorSelect.getItemCount(); i++) {
            MovieDto m = movieEditorSelect.getItemAt(i);
            if (m != null && m.id == s.movieId) { movieEditorSelect.setSelectedIndex(i); break; }
        }
        for (int i = 0; i < sessionHall.getItemCount(); i++) {
            HallOption h = sessionHall.getItemAt(i);
            if (h != null && h.label.startsWith(s.hallName)) { sessionHall.setSelectedIndex(i); break; }
        }
        String iso = s.startTimeIso == null ? "" : s.startTimeIso;
        if (iso.contains("T")) {
            String[] parts = iso.split("T");
            sessionDate.setText(parts[0]);
            sessionTime.setText(parts.length > 1 && parts[1].length() >= 5 ? parts[1].substring(0,5) : "19:00");
        }
        sessionPrice.setText(String.format(java.util.Locale.US, "%.2f", s.basePriceCents / 100.0));
    }

    private void doCreateMovie() {
        try {
            final String title = newMovieTitle.getText().trim();
            final int dur = Integer.parseInt(newMovieDuration.getText().trim());
            final String rating = newMovieRating.getText().trim();
            final String desc = newMovieDesc.getText();
            if (title.isEmpty()) { UiUtil.error(this, "Введите название фильма"); return; }
            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception { api.adminCreateMovie(title, dur, rating, desc, newMoviePoster.getText().trim()); return null; }
                @Override protected void done() {
                    try {
                        get();
                        clearMovieForm();
                        refreshMoviesForSessions();
                        refreshSessionsList();
                        UiUtil.info(AdminPanel.this, "Фильм добавлен. Теперь можно создать для него один или несколько сеансов.");
                    } catch (Exception ex) {
                        UiUtil.error(AdminPanel.this, ex.getMessage());
                    }
                }
            };
            w.execute();
        } catch (Exception ex) {
            UiUtil.error(this, "Проверьте поля фильма");
        }
    }

    private SessionFormData readSessionForm() {
        MovieDto movie = (MovieDto) sessionMovie.getSelectedItem();
        HallOption hall = (HallOption) sessionHall.getSelectedItem();
        if (movie == null) throw new RuntimeException("Сначала добавьте или выберите фильм");
        if (hall == null) throw new RuntimeException("Выберите зал");
        LocalDate date = LocalDate.parse(sessionDate.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        LocalTime time = LocalTime.parse(sessionTime.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
        LocalDateTime dt = LocalDateTime.of(date, time);
        String priceText = sessionPrice.getText().trim().replace(',', '.');
        double priceByn = Double.parseDouble(priceText);
        int priceCents = (int) Math.round(priceByn * 100.0);
        return new SessionFormData(movie, hall, dt.toString(), priceCents);
    }

    private void doCreateSession() {
        try {
            final SessionFormData data = readSessionForm();
            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.adminCreateSession(data.movie.id, data.hall.id, data.startTimeIso, data.priceCents); return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        refreshSessionsList();
                        UiUtil.info(AdminPanel.this, "Сеанс создан");
                    } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
                }
            };
            w.execute();
        } catch (Exception ex) {
            UiUtil.error(this, "Проверьте дату, время и цену сеанса. Формат даты: 2026-03-21, время: 19:00");
        }
    }

    private void doUpdateSession() {
        final SessionDto selected = selectedSession();
        if (selected == null && editingSessionId == null) { UiUtil.error(this, "Выберите сеанс в таблице"); return; }
        final long sessionId = selected != null ? selected.id : editingSessionId;
        try {
            final SessionFormData data = readSessionForm();
            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.adminUpdateSession(sessionId, data.movie.id, data.hall.id, data.startTimeIso, data.priceCents); return null;
                }
                @Override protected void done() {
                    try { get(); refreshSessionsList(); UiUtil.info(AdminPanel.this, "Сеанс обновлен"); }
                    catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
                }
            }; w.execute();
        } catch (Exception ex) {
            UiUtil.error(this, "Проверьте дату, время и цену сеанса. Формат даты: 2026-03-21, время: 19:00");
        }
    }

    private void doDeleteSession() {
        final SessionDto s = selectedSession();
        if (s == null) { UiUtil.error(this, "Выберите сеанс в таблице"); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Удалить сеанс #" + s.id + "\n" + s.movieTitle + "\n" + s.startTimeIso + "?",
                "Подтверждение", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { api.adminDeleteSession(s.id); return null; }
            @Override protected void done() {
                try { get(); refreshSessionsList(); UiUtil.info(AdminPanel.this, "Сеанс удален"); }
                catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
            }
        }; w.execute();
    }

    private void clearMovieForm() {
        editingMovieId = null;
        newMovieTitle.setText("");
        newMovieDuration.setText("120");
        newMovieRating.setText("PG-13");
        newMovieDesc.setText("");
        newMoviePoster.setText("");
    }

    private void loadSelectedMovieToForm() {
        MovieDto m = (MovieDto) movieEditorSelect.getSelectedItem();
        if (m == null) return;
        editingMovieId = m.id;
        newMovieTitle.setText(m.title == null ? "" : m.title);
        newMovieDuration.setText(String.valueOf(m.durationMin));
        newMovieRating.setText(m.rating == null ? "PG-13" : m.rating);
        newMovieDesc.setText(m.description == null ? "" : m.description);
        newMoviePoster.setText(m.posterPath == null ? "" : m.posterPath);
    }

    private void doSaveMovie() {
        final MovieDto selected = (MovieDto) movieEditorSelect.getSelectedItem();
        final long movieId = selected != null ? selected.id : (editingMovieId == null ? -1L : editingMovieId);
        if (movieId <= 0) { UiUtil.error(this, "Выберите фильм для редактирования"); return; }
        try {
            final String title = newMovieTitle.getText().trim();
            final int dur = Integer.parseInt(newMovieDuration.getText().trim());
            final String rating = newMovieRating.getText().trim();
            final String desc = newMovieDesc.getText();
            final String poster = newMoviePoster.getText().trim();
            if (title.isEmpty()) { UiUtil.error(this, "Введите название фильма"); return; }
            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception { api.adminUpdateMovie(movieId, title, dur, rating, desc, poster); return null; }
                @Override protected void done() {
                    try { get(); refreshMoviesForSessions(); refreshSessionsList(); UiUtil.info(AdminPanel.this, "Фильм обновлен"); }
                    catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
                }
            };
            w.execute();
        } catch (Exception ex) {
            UiUtil.error(this, "Проверьте поля фильма");
        }
    }

    private void doDeleteMovie() {
        final MovieDto selected = (MovieDto) movieEditorSelect.getSelectedItem();
        final long movieId = selected != null ? selected.id : (editingMovieId == null ? -1L : editingMovieId);
        if (movieId <= 0) { UiUtil.error(this, "Выберите фильм для удаления"); return; }
        final String title = selected != null && selected.title != null ? selected.title : newMovieTitle.getText().trim();
        int ok = JOptionPane.showConfirmDialog(this,
                "Удалить фильм '" + title + "'?\nФильм удалится только если у него нет сеансов и броней.",
                "Подтверждение", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { api.adminDeleteMovie(movieId); return null; }
            @Override protected void done() {
                try {
                    get();
                    clearMovieForm();
                    clearSessionForm();
                    refreshMoviesForSessions();
                    refreshSessionsList();
                    UiUtil.info(AdminPanel.this, "Фильм удален");
                } catch (Exception ex) {
                    UiUtil.error(AdminPanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void clearSessionForm() {
        editingSessionId = null;
        sessionsTable.clearSelection();
        if (sessionMovie.getItemCount() > 0) sessionMovie.setSelectedIndex(0);
        if (sessionHall.getItemCount() > 0) sessionHall.setSelectedIndex(0);
        sessionDate.setText(java.time.LocalDate.now().plusDays(1).toString());
        sessionTime.setText("19:00");
        sessionPrice.setText("16.50");
    }

    private DefaultComboBoxModel<MovieDto> modelFromMovies(java.util.List<MovieDto> movies) {
        DefaultComboBoxModel<MovieDto> model = new DefaultComboBoxModel<MovieDto>();
        for (MovieDto movie : movies) model.addElement(movie);
        return model;
    }

    private void sortSessions(java.util.List<SessionDto> list) {
        String mode = (String) sessionSort.getSelectedItem();
        if (mode == null) return;
        java.util.Comparator<SessionDto> cmp;
        if ("Дата ↓".equals(mode)) {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return safe(b.startTimeIso).compareTo(safe(a.startTimeIso)); } };
        } else if ("Фильм А-Я".equals(mode)) {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return safe(a.movieTitle).compareToIgnoreCase(safe(b.movieTitle)); } };
        } else if ("Фильм Я-А".equals(mode)) {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return safe(b.movieTitle).compareToIgnoreCase(safe(a.movieTitle)); } };
        } else if ("Цена ↑".equals(mode)) {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return Integer.compare(a.basePriceCents, b.basePriceCents); } };
        } else if ("Цена ↓".equals(mode)) {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return Integer.compare(b.basePriceCents, a.basePriceCents); } };
        } else {
            cmp = new java.util.Comparator<SessionDto>() { public int compare(SessionDto a, SessionDto b) { return safe(a.startTimeIso).compareTo(safe(b.startTimeIso)); } };
        }
        java.util.Collections.sort(list, cmp);
    }

    private String safe(String s) { return s == null ? "" : s; }

    private void doCreateUser() {
        final String u = newUserName.getText().trim();
        final String contact = newUserContact.getText().trim();
        final String lastName = newUserLastName.getText().trim();
        final String firstName = newUserFirstName.getText().trim();
        final String city = newUserCity.getText().trim();
        final String p = new String(newUserPass.getPassword());
        final String p2 = new String(newUserPass2.getPassword());
        final UserRole r = (UserRole) newUserRole.getSelectedItem();
        final boolean active = createAsActive.isSelected();

        if (u.isEmpty()) { UiUtil.error(this, "Введите логин"); return; }
        if (contact.isEmpty()) { UiUtil.error(this, "Введите контакт"); return; }
        if (lastName.isEmpty()) { UiUtil.error(this, "Введите фамилию"); return; }
        if (firstName.isEmpty()) { UiUtil.error(this, "Введите имя"); return; }
        if (city.isEmpty()) { UiUtil.error(this, "Введите город"); return; }
        if (p.length() < 4) { UiUtil.error(this, "Пароль должен быть не короче 4 символов"); return; }
        if (!p.equals(p2)) { UiUtil.error(this, "Пароли не совпадают"); return; }

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { api.adminCreateUser(u, p, r, contact, lastName, firstName, city, active); return null; }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(AdminPanel.this, "Пользователь создан: " + u);
                    newUserName.setText(""); newUserContact.setText(""); newUserLastName.setText(""); newUserFirstName.setText(""); newUserCity.setText("");
                    newUserPass.setText(""); newUserPass2.setText(""); newUserRole.setSelectedIndex(0); createAsActive.setSelected(true); doRefreshUsers();
                } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
            }
        };
        w.execute();
    }

    private UserDto selectedUser() { int row = usersTable.getSelectedRow(); return row < 0 ? null : usersModel.getAt(row); }
    private ReservationDto selectedReservation() { int row = resTable.getSelectedRow(); return row < 0 ? null : resModel.getAt(row); }
    private SessionDto selectedSession() { int row = sessionsTable.getSelectedRow(); return row < 0 ? null : sessionsModel.getAt(row); }

    private void doRefreshUsers() {
        SwingWorker<List<UserDto>, Void> w = new SwingWorker<List<UserDto>, Void>() {
            @Override protected List<UserDto> doInBackground() throws Exception { return api.adminListUsers(); }
            @Override protected void done() {
                try { usersModel.setUsers(get()); resModel.setReservations(new ArrayList<ReservationDto>()); }
                catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); }
            }
        }; w.execute();
    }

    private void doToggleBan() {
        final UserDto u = selectedUser();
        if (u == null) { UiUtil.error(this, "Выберите пользователя"); return; }
        final boolean newBan = !u.banned;
        int ok = JOptionPane.showConfirmDialog(this, (newBan ? "Забанить" : "Разбанить") + " пользователя '" + u.username + "'?", "Подтверждение", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { api.adminSetUserBanned(u.id, newBan); return null; }
            @Override protected void done() { try { get(); doRefreshUsers(); } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); } }
        }; w.execute();
    }

    private void doLoadReservations() {
        final UserDto u = selectedUser();
        if (u == null) { UiUtil.error(this, "Выберите пользователя"); return; }
        SwingWorker<List<ReservationDto>, Void> w = new SwingWorker<List<ReservationDto>, Void>() {
            @Override protected List<ReservationDto> doInBackground() throws Exception { return api.adminUserReservations(u.id); }
            @Override protected void done() { try { resModel.setReservations(get()); } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); } }
        }; w.execute();
    }

    private void doSetReservationStatus(final String status) {
        final ReservationDto r = selectedReservation();
        if (r == null) { UiUtil.error(this, "Выберите бронь"); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Изменить статус брони #" + r.id + " на '" + reservationStatusLabel(status) + "'?",
                "Подтверждение", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { api.adminSetReservationStatus(r.id, status); return null; }
            @Override protected void done() { try { get(); doLoadReservations(); } catch (Exception ex) { UiUtil.error(AdminPanel.this, ex.getMessage()); } }
        }; w.execute();
    }

    private static class UsersTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Логин", "Роль", "Бан"};
        private List<UserDto> users = new ArrayList<UserDto>();
        public void setUsers(List<UserDto> users) { this.users = users != null ? users : new ArrayList<UserDto>(); fireTableDataChanged(); }
        public UserDto getAt(int row) { return users.get(row); }
        @Override public int getRowCount() { return users.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }
        @Override public Object getValueAt(int rowIndex, int columnIndex) {
            UserDto u = users.get(rowIndex);
            switch (columnIndex) { case 0: return u.id; case 1: return u.username; case 2: return roleLabel(u.role); case 3: return u.banned ? "Да" : "Нет"; default: return ""; }
        }
    }

    private static class ReservationsTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Фильм", "Время", "Места", "Статус", "Сумма"};
        private List<ReservationDto> res = new ArrayList<ReservationDto>();
        public void setReservations(List<ReservationDto> reservations) { this.res = reservations != null ? reservations : new ArrayList<ReservationDto>(); fireTableDataChanged(); }
        public ReservationDto getAt(int row) { return res.get(row); }
        @Override public int getRowCount() { return res.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }
        private String seatsToString(List<SeatDto> seats) { if (seats == null || seats.isEmpty()) return ""; StringBuilder sb=new StringBuilder(); for (SeatDto s:seats){ if(sb.length()>0) sb.append(", "); sb.append(s.row).append("-").append(s.col);} return sb.toString(); }
        @Override public Object getValueAt(int rowIndex, int columnIndex) {
            ReservationDto r = res.get(rowIndex);
            switch (columnIndex) { case 0: return r.id; case 1: return r.movieTitle; case 2: return r.sessionStartIso; case 3: return seatsToString(r.seats); case 4: return reservationStatusLabel(r.status); case 5: return String.format("%.2f BYN", r.totalPriceCents / 100.0); default: return ""; }
        }
    }

    private static class SessionsTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Фильм", "Зал", "Начало", "Цена"};
        private List<SessionDto> sessions = new ArrayList<SessionDto>();
        public void setSessions(List<SessionDto> sessions) { this.sessions = sessions != null ? sessions : new ArrayList<SessionDto>(); fireTableDataChanged(); }
        public SessionDto getAt(int row) { return sessions.get(row); }
        @Override public int getRowCount() { return sessions.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }
        @Override public Object getValueAt(int rowIndex, int columnIndex) {
            SessionDto s = sessions.get(rowIndex);
            switch (columnIndex) {
                case 0: return s.id;
                case 1: return s.movieTitle;
                case 2: return s.hallName;
                case 3: return s.startTimeIso;
                case 4: return String.format("%.2f BYN", s.basePriceCents / 100.0);
                default: return "";
            }
        }
    }

    private static class HallOption {
        final long id; final String label;
        HallOption(long id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    private static class MovieFilterItem {
        final MovieDto movie; final String label;
        MovieFilterItem(MovieDto movie, String label) { this.movie = movie; this.label = label; }
        @Override public String toString() { return label; }
    }

    private static class SessionFormData {
        final MovieDto movie; final HallOption hall; final String startTimeIso; final int priceCents;
        SessionFormData(MovieDto movie, HallOption hall, String startTimeIso, int priceCents) { this.movie = movie; this.hall = hall; this.startTimeIso = startTimeIso; this.priceCents = priceCents; }
    }
}
