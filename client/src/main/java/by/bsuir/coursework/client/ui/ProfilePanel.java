package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.UserProfileDto;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;


public class ProfilePanel extends JPanel {

    private final ClientApi api;

    private static final Color BG = new Color(0x0F1115);
    private static final Color PANEL = new Color(0x141820);
    private static final Color CARD = new Color(0x171A20);
    private static final Color FIELD = new Color(0x242833);
    private static final Color STROKE = new Color(0x2F3543);
    private static final Color TEXT = new Color(0xF3F4F6);
    private static final Color MUTED = new Color(0x9AA1AE);
    private static final Color ACCENT = new Color(0x4F6BFF);
    private static final Color SUCCESS = new Color(0x27C07D);
    private static final Color DANGER = new Color(0xE85D75);
    private static final Color WARNING = new Color(0xF4B740);

    private final JLabel nameBig = new JLabel("—");
    private final AvatarWidget avatarWidget = new AvatarWidget();
    private final RoundedButton changeAvatar = ghost("Сменить аватар");
    private final RoundedButton removeAvatar = ghost("Удалить");

    private enum Tab { HOME, MY_TICKETS, CERTS, HISTORY, PROFILE }
    private final TabButton tabHome = new TabButton("🏠  Главная", Tab.HOME);
    private final TabButton tabTickets = new TabButton("Мои билеты", Tab.MY_TICKETS);
    private final TabButton tabCerts = new TabButton("Сертификаты", Tab.CERTS);
    private final TabButton tabHistory = new TabButton("История", Tab.HISTORY);
    private final TabButton tabProfile = new TabButton("Профиль", Tab.PROFILE);
    private final JPanel tabContent = new JPanel(new CardLayout());


    private final JTextField username = roField();
    private final JTextField role = roField();
    private final HintTextField displayName = new HintTextField("Например: Иван Иванов");
    private final RoundedButton saveProfile = primary("Сохранить");

    private final HintPasswordField oldPass = new HintPasswordField("Старый пароль");
    private final HintPasswordField newPass = new HintPasswordField("Новый пароль");
    private final HintPasswordField newPass2 = new HintPasswordField("Повтор нового");
    private final RoundedButton changePassBtn = primary("Сменить пароль");


    private final DefaultListModel<ReservationDto> ticketsModel = new DefaultListModel<ReservationDto>();
    private final JList<ReservationDto> ticketsList = new JList<ReservationDto>(ticketsModel);
    private final RoundedButton ticketsRefresh = ghost("Обновить");
    private final RoundedButton ticketsPay = success("Оплатить");
    private final RoundedButton ticketsCancel = danger("Отменить");

    private final DefaultListModel<ReservationDto> historyModel = new DefaultListModel<ReservationDto>();
    private final JList<ReservationDto> historyList = new JList<ReservationDto>(historyModel);
    private final RoundedButton historyRefresh = ghost("Обновить");


    private final HintTextField certCode = new HintTextField("Например: GIFT-2026-100");
    private final RoundedButton certActivate = primary("Активировать");
    private final DefaultListModel<String> certModel = new DefaultListModel<String>();
    private final JList<String> certList = new JList<String>(certModel);

    private UserProfileDto lastProfile;

    public ProfilePanel(ClientApi api) {
        this.api = api;

        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildMain(), BorderLayout.CENTER);


        changeAvatar.addActionListener(e -> doPickAvatar());
        removeAvatar.addActionListener(e -> doRemoveAvatar());
        saveProfile.addActionListener(e -> doSaveProfile());
        changePassBtn.addActionListener(e -> doChangePassword());

        ticketsRefresh.addActionListener(e -> loadReservationsInto(ticketsModel, false));
        historyRefresh.addActionListener(e -> loadReservationsInto(historyModel, true));
        ticketsPay.addActionListener(e -> doPaySelectedTicket());
        ticketsCancel.addActionListener(e -> doCancelSelectedTicket());

        certActivate.addActionListener(e -> activateCertificate());

        ticketsList.setCellRenderer(new ReservationRenderer());
        historyList.setCellRenderer(new ReservationRenderer());
        styleList(ticketsList);
        styleList(historyList);
        styleStringList(certList);

        certModel.addElement("GIFT-2026-050 • 50 BYN • не использован");
        certModel.addElement("WELCOME-10 • скидка 10% • активен");

        reload();
        loadReservationsInto(ticketsModel, false);
        loadReservationsInto(historyModel, true);
        setTab(Tab.PROFILE);
    }

    private JComponent buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel crumbs = new JLabel("главная  →  профиль");
        crumbs.setForeground(MUTED);
        crumbs.setFont(crumbs.getFont().deriveFont(12f));

        top.add(crumbs, BorderLayout.WEST);
        top.add(Box.createVerticalStrut(10), BorderLayout.SOUTH);
        return top;
    }

    private JComponent buildMain() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;

        gc.gridx = 0;
        gc.weightx = 0;
        gc.insets = new Insets(0, 0, 0, 18);
        main.add(buildLeftProfileWidget(), gc);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        main.add(buildRightArea(), gc);

        return main;
    }

    private JComponent buildLeftProfileWidget() {
        RoundedPanel wrap = new RoundedPanel(24);
        wrap.setBackground(PANEL);
        wrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STROKE),
                new EmptyBorder(18, 18, 18, 18)
        ));
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        avatarWidget.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel avatarBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        avatarBtns.setOpaque(false);
        avatarBtns.add(changeAvatar);
        avatarBtns.add(removeAvatar);

        wrap.add(Box.createVerticalGlue());
        wrap.add(avatarWidget);
        wrap.add(Box.createVerticalStrut(14));
        wrap.add(avatarBtns);
        wrap.add(Box.createVerticalGlue());

        wrap.setPreferredSize(new Dimension(420, 480));
        return wrap;
    }

    private JComponent buildRightArea() {
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        right.add(buildHeaderRow());
        right.add(Box.createVerticalStrut(14));
        right.add(buildTabs());
        right.add(Box.createVerticalStrut(12));

        tabContent.setOpaque(false);
        tabContent.add(buildHomeTab(), Tab.HOME.name());
        tabContent.add(buildTicketsTab(), Tab.MY_TICKETS.name());
        tabContent.add(buildCertsTab(), Tab.CERTS.name());
        tabContent.add(buildHistoryTab(), Tab.HISTORY.name());
        tabContent.add(buildProfileTab(), Tab.PROFILE.name());

        right.add(tabContent);
        right.add(Box.createVerticalGlue());
        return right;
    }

    private JComponent buildHeaderRow() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        nameBig.setForeground(TEXT);
        nameBig.setFont(nameBig.getFont().deriveFont(Font.BOLD, 30f));
        header.add(nameBig, BorderLayout.WEST);

        return header;
    }

    private JComponent buildTabs() {
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        tabs.setOpaque(false);
        tabs.add(tabHome);
        tabs.add(tabTickets);
        tabs.add(tabCerts);
        tabs.add(tabHistory);
        tabs.add(tabProfile);
        return tabs;
    }

    private JComponent buildHomeTab() {
        JPanel area = new JPanel(new BorderLayout());
        area.setOpaque(false);

        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(2, 0, 0, 0));

        RoundedButton goTickets = compactHomeButton("Активные брони", ACCENT);
        RoundedButton goHistory = compactHomeButton("История", new Color(0x2A3040));
        RoundedButton goProfile = compactHomeButton("Настройки профиля", new Color(0x2A3040));

        goTickets.addActionListener(e -> setTab(Tab.MY_TICKETS));
        goHistory.addActionListener(e -> setTab(Tab.HISTORY));
        goProfile.addActionListener(e -> setTab(Tab.PROFILE));

        actions.add(goTickets);
        actions.add(goHistory);
        actions.add(goProfile);

        JPanel compact = new JPanel(new BorderLayout());
        compact.setOpaque(false);
        compact.add(card("Быстрые действия", actions), BorderLayout.NORTH);

        area.add(compact, BorderLayout.NORTH);
        return area;
    }

    private JComponent buildTicketsTab() {
        JPanel area = new JPanel(new BorderLayout(0, 12));
        area.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(ticketsRefresh);
        actions.add(ticketsPay);
        actions.add(ticketsCancel);

        area.add(card("Мои билеты", buildListPanel(ticketsList, actions,
                "Здесь показаны ваши брони. Можно оплатить или отменить выбранную.")), BorderLayout.CENTER);
        return area;
    }

    private JComponent buildCertsTab() {
        JPanel form = new JPanel(new BorderLayout(12, 0));
        form.setOpaque(false);
        form.add(field("Код сертификата", certCode), BorderLayout.CENTER);
        form.add(certActivate, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(form, BorderLayout.NORTH);
        body.add(scroll(certList), BorderLayout.CENTER);

        return card("Сертификаты", body);
    }

    private JComponent buildHistoryTab() {
        JPanel area = new JPanel(new BorderLayout(0, 12));
        area.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(historyRefresh);

        area.add(card("История", buildListPanel(historyList, actions,
                "История ваших бронирований и операций.")), BorderLayout.CENTER);
        return area;
    }

    private JComponent buildProfileTab() {
        JPanel area = new JPanel();
        area.setOpaque(false);
        area.setLayout(new BoxLayout(area, BoxLayout.Y_AXIS));

        area.add(card("Данные профиля", buildProfileCard()));
        area.add(Box.createVerticalStrut(12));
        area.add(card("Безопасность", buildSecurityCard()));
        return area;
    }

    private JComponent buildProfileCard() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(twoCol(field("Логин", username), field("Роль", role)));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Имя (отображается в приложении)", displayName));
        form.add(Box.createVerticalStrut(6));
        form.add(note("Можно оставить пустым — тогда будет показываться логин."));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(saveProfile);

        form.add(Box.createVerticalStrut(10));
        form.add(actions);
        return form;
    }

    private JComponent buildSecurityCard() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(passwordField("Старый пароль", oldPass));
        form.add(Box.createVerticalStrut(10));
        form.add(passwordField("Новый пароль", newPass));
        form.add(Box.createVerticalStrut(10));
        form.add(passwordField("Повтор нового", newPass2));
        form.add(Box.createVerticalStrut(10));
        form.add(note("Минимум 4 символа."));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(changePassBtn);

        form.add(Box.createVerticalStrut(10));
        form.add(actions);
        return form;
    }

    private JComponent buildListPanel(JList<?> list, JComponent actions, String note) {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(actions, BorderLayout.NORTH);
        body.add(scroll(list), BorderLayout.CENTER);

        if (note != null && !note.trim().isEmpty()) {
            JLabel n = new JLabel(note);
            n.setForeground(MUTED);
            n.setFont(n.getFont().deriveFont(12f));
            body.add(n, BorderLayout.SOUTH);
        }
        return body;
    }

    private void styleList(JList<?> list) {
        list.setBackground(CARD);
        list.setForeground(TEXT);
        list.setSelectionBackground(new Color(0x222B3C));
        list.setSelectionForeground(TEXT);
        list.setFixedCellHeight(-1);
    }

    private void styleStringList(JList<String> list) {
        list.setBackground(CARD);
        list.setForeground(TEXT);
        list.setSelectionBackground(new Color(0x222B3C));
        list.setSelectionForeground(TEXT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(10, 12, 10, 12));
                l.setBackground(isSelected ? new Color(0x222B3C) : CARD);
                l.setForeground(TEXT);
                return l;
            }
        });
    }

    private JScrollPane scroll(JComponent c) {
        JScrollPane sc = new JScrollPane(c);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setOpaque(false);
        sc.getViewport().setBackground(CARD);
        sc.setOpaque(false);
        return sc;
    }

    private void reload() {
        SwingWorker<UserProfileDto, Void> w = new SwingWorker<UserProfileDto, Void>() {
            @Override protected UserProfileDto doInBackground() throws Exception {
                return api.profileGet();
            }
            @Override protected void done() {
                try {
                    lastProfile = get();
                    applyProfileToUI(lastProfile);
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void applyProfileToUI(UserProfileDto u) {
        username.setText(u.username);
        role.setText(String.valueOf(u.role));
        displayName.setText(u.displayName != null ? u.displayName : "");

        String shownName = (u.displayName != null && !u.displayName.trim().isEmpty())
                ? u.displayName.trim()
                : u.username;

        nameBig.setText(shownName);
        avatarWidget.setAvatarBase64(u.avatarBase64);
        avatarWidget.setToolTipText("@" + u.username + " • роль: " + u.role);
    }

    private void loadReservationsInto(final DefaultListModel<ReservationDto> model, final boolean historyMode) {
        SwingWorker<List<ReservationDto>, Void> w = new SwingWorker<List<ReservationDto>, Void>() {
            @Override protected List<ReservationDto> doInBackground() throws Exception {
                return api.myReservations();
            }
            @Override protected void done() {
                try {
                    model.clear();
                    List<ReservationDto> rows = get();
                    for (ReservationDto r : rows) {
                        if (!historyMode) {
                            if (!"CANCELED".equals(r.status) && !"REFUNDED".equals(r.status)) model.addElement(r);
                        } else {
                            model.addElement(r);
                        }
                    }
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doPaySelectedTicket() {
        final ReservationDto r = ticketsList.getSelectedValue();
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
                    UiUtil.info(ProfilePanel.this, "Оплачено");
                    loadReservationsInto(ticketsModel, false);
                    loadReservationsInto(historyModel, true);
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doCancelSelectedTicket() {
        final ReservationDto r = ticketsList.getSelectedValue();
        if (r == null) { UiUtil.error(this, "Выберите бронь"); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Отменить бронь #" + r.id + "?",
                "Подтверждение",
                JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.cancelReservation(r.id);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ProfilePanel.this, "Бронь отменена");
                    loadReservationsInto(ticketsModel, false);
                    loadReservationsInto(historyModel, true);
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void activateCertificate() {
        String code = certCode.getText().trim();
        if (code.isEmpty()) {
            UiUtil.error(this, "Введите код сертификата");
            return;
        }
        certModel.add(0, code + " • активирован " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        certCode.setText("");
        UiUtil.info(this, "Сертификат добавлен");
    }

    private void doSaveProfile() {
        String dn = displayName.getText().trim();
        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.profileUpdate(dn);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ProfilePanel.this, "Профиль обновлён");
                    reload();
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doPickAvatar() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Выберите аватар (PNG/JPG)");
        int r = fc.showOpenDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        try {
            byte[] bytes = Files.readAllBytes(f.toPath());
            String b64 = Base64.getEncoder().encodeToString(bytes);

            avatarWidget.setAvatarBase64(b64);

            SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.profileUpdateAvatar(b64);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        UiUtil.info(ProfilePanel.this, "Аватар обновлён");
                        reload();
                    } catch (Exception ex) {
                        UiUtil.error(ProfilePanel.this, ex.getMessage());
                        reload();
                    }
                }
            };
            w.execute();
        } catch (Exception ex) {
            UiUtil.error(this, "Не удалось прочитать файл: " + ex.getMessage());
        }
    }

    private void doRemoveAvatar() {
        int ok = JOptionPane.showConfirmDialog(this, "Удалить аватар?", "Подтверждение",
                JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.profileUpdateAvatar("");
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ProfilePanel.this, "Аватар удалён");
                    reload();
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doChangePassword() {
        String oldP = new String(oldPass.getPassword());
        String n1 = new String(newPass.getPassword());
        String n2 = new String(newPass2.getPassword());

        if (n1.isEmpty() || n2.isEmpty()) { UiUtil.error(this, "Введите новый пароль"); return; }
        if (!n1.equals(n2)) { UiUtil.error(this, "Новые пароли не совпадают"); return; }

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.profileChangePassword(oldP, n1);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    UiUtil.info(ProfilePanel.this, "Пароль изменён");
                    oldPass.setText("");
                    newPass.setText("");
                    newPass2.setText("");
                } catch (Exception ex) {
                    UiUtil.error(ProfilePanel.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void setTab(Tab t) {
        tabHome.setActive(t == Tab.HOME);
        tabTickets.setActive(t == Tab.MY_TICKETS);
        tabCerts.setActive(t == Tab.CERTS);
        tabHistory.setActive(t == Tab.HISTORY);
        tabProfile.setActive(t == Tab.PROFILE);

        CardLayout cl = (CardLayout) tabContent.getLayout();
        cl.show(tabContent, t.name());
        tabContent.revalidate();
        tabContent.repaint();
    }

    private JComponent card(String title, JComponent body) {
        RoundedPanel card = new RoundedPanel(22);
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STROKE),
                new EmptyBorder(14, 14, 14, 14)
        ));
        card.setLayout(new BorderLayout(10, 10));

        JLabel t = new JLabel(title);
        t.setForeground(TEXT);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));

        card.add(t, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private static JComponent placeholderBlock(String... lines) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (String s : lines) {
            JLabel l = new JLabel(s);
            l.setForeground(MUTED);
            l.setFont(l.getFont().deriveFont(12f));
            p.add(l);
            p.add(Box.createVerticalStrut(6));
        }
        return p;
    }

    private static JLabel note(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(12f));
        return l;
    }

    private JComponent twoCol(JComponent left, JComponent right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(left);
        p.add(right);
        return p;
    }

    private JComponent field(String label, JTextComponent field) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(11f));

        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STROKE),
                new EmptyBorder(6, 12, 6, 12)
        ));
        box.setLayout(new BorderLayout());

        field.setOpaque(true);
        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setFont(field.getFont().deriveFont(14f));
        box.add(field, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(box, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent passwordField(String label, HintPasswordField pf) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(11f));

        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STROKE),
                new EmptyBorder(6, 12, 6, 8)
        ));
        box.setLayout(new BorderLayout());

        pf.setOpaque(true);
        pf.setBackground(FIELD);
        pf.setForeground(TEXT);
        pf.setCaretColor(TEXT);
        pf.setBorder(BorderFactory.createEmptyBorder());
        pf.setFont(pf.getFont().deriveFont(14f));

        JButton eye = new JButton();
        eye.setFocusable(false);
        eye.setBorderPainted(false);
        eye.setContentAreaFilled(false);
        eye.setIcon(new EyeIcon(new Color(0x8B93A7), 16, 16, true));

        final char defaultEcho = pf.getEchoChar();
        eye.addActionListener(e -> {
            boolean hidden = pf.getEchoChar() != (char) 0;
            if (hidden) pf.setEchoChar((char) 0);
            else pf.setEchoChar(defaultEcho);
            eye.setIcon(new EyeIcon(new Color(0x8B93A7), 16, 16, !hidden));
            pf.repaint();
        });

        box.add(pf, BorderLayout.CENTER);
        box.add(eye, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(box, BorderLayout.CENTER);
        return wrap;
    }

    private static JTextField roField() {
        JTextField f = new JTextField();
        f.setEditable(false);
        f.setBackground(FIELD);
        f.setForeground(new Color(0xC9D1E3));
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createEmptyBorder());
        f.setFont(f.getFont().deriveFont(14f));
        return f;
    }

    private static RoundedButton primary(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13.5f));
        b.setPreferredSize(new Dimension(180, 44));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        return b;
    }

    private static RoundedButton ghost(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(new Color(0x2A3040));
        b.setForeground(new Color(0xD6DCF0));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setPreferredSize(new Dimension(160, 40));
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        return b;
    }

    private static RoundedButton success(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(new Color(0x173B32));
        b.setForeground(new Color(0xE8FFF6));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setPreferredSize(new Dimension(140, 40));
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        return b;
    }

    private static RoundedButton danger(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(new Color(0x582535));
        b.setForeground(new Color(0xFFEAF0));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setPreferredSize(new Dimension(140, 40));
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        return b;
    }


    private static RoundedButton compactHomeButton(String text, Color bg) {
        RoundedButton b = new RoundedButton(text, 18);
        b.setFocusable(false);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setPreferredSize(new Dimension(220, 56));
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
        return b;
    }

    private class TabButton extends JButton {
        private final Tab tab;
        private boolean active;

        TabButton(String text, Tab tab) {
            super(text);
            this.tab = tab;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusable(false);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setForeground(MUTED);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> setTab(tab));
        }

        void setActive(boolean v) {
            active = v;
            setForeground(active ? TEXT : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 42));
                    g.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 14, 14);
                    g.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 95));
                    g.drawRoundRect(0, 2, getWidth() - 1, getHeight() - 5, 14, 14);
                }
            } finally {
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;

        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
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

        @Override
        public void setBackground(Color bg) {
            super.setBackground(bg);
            this.normal = bg;
            this.hover = new Color(Math.min(255, bg.getRed() + 18), Math.min(255, bg.getGreen() + 18), Math.min(255, bg.getBlue() + 18));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = normal;
                if (!isEnabled()) bg = new Color(0x3B445C);
                else if (getModel().isPressed()) bg = new Color(Math.max(0, normal.getRed() - 24), Math.max(0, normal.getGreen() - 24), Math.max(0, normal.getBlue() - 24));
                else if (getModel().isRollover()) bg = hover;

                g.setColor(bg);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

                g.setColor(new Color(255, 255, 255, 22));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

                FontMetrics fm = g.getFontMetrics(getFont());
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g.setFont(getFont());
                g.setColor(isEnabled() ? getForeground() : new Color(0xD1D5DB));
                g.drawString(getText(), tx, ty);
            } finally {
                g.dispose();
            }
        }
    }

    private static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) { this.hint = hint; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hint == null) return;
            if (getText() != null && !getText().isEmpty()) return;
            if (isFocusOwner()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B7280));
                Insets in = getInsets();
                g2.drawString(hint, in.left + 2, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
            } finally {
                g2.dispose();
            }
        }
    }

    private static class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) { this.hint = hint; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hint == null) return;
            if (getPassword() != null && getPassword().length > 0) return;
            if (isFocusOwner()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B7280));
                Insets in = getInsets();
                g2.drawString(hint, in.left + 2, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
            } finally {
                g2.dispose();
            }
        }
    }

    private static class EyeIcon implements Icon {
        private final Color color;
        private final int w, h;
        private final boolean open;

        EyeIcon(Color color, int w, int h, boolean open) {
            this.color = color;
            this.w = w;
            this.h = h;
            this.open = open;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(color);
                int cx = x + w / 2;
                int cy = y + h / 2;
                int ew = w - 2;
                int eh = h - 6;
                g.setStroke(new BasicStroke(1.6f));
                g.drawOval(cx - ew / 2, cy - eh / 2, ew, eh);
                if (open) g.fillOval(cx - 2, cy - 2, 4, 4);
                else g.drawLine(x + 2, y + h - 3, x + w - 3, y + 2);
            } finally {
                g.dispose();
            }
        }
    }

    private class AvatarWidget extends JComponent {
        private String avatarBase64;
        private BufferedImage avatar;
        private final int size = 270;

        AvatarWidget() {
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        void setAvatarBase64(String b64) {
            avatarBase64 = b64;
            avatar = decodeAvatar(b64);
            repaint();
        }

        private BufferedImage decodeAvatar(String b64) {
            if (b64 == null || b64.trim().isEmpty()) return null;
            try {
                byte[] bytes = Base64.getDecoder().decode(b64);
                return ImageIO.read(new ByteArrayInputStream(bytes));
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int s = Math.min(w, h);
                int cx = w / 2;
                int cy = h / 2;

                int ringOuter = s - 12;
                int ringInner = s - 54;

                g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255, 255, 255, 18));
                g.drawOval(cx - ringOuter / 2, cy - ringOuter / 2, ringOuter, ringOuter);

                g.setStroke(new BasicStroke(2f));
                g.setColor(new Color(255, 255, 255, 10));
                g.drawOval(cx - ringInner / 2, cy - ringInner / 2, ringInner, ringInner);

                int av = ringInner - 28;
                Shape clip = new Ellipse2D.Float(cx - av / 2f, cy - av / 2f, av, av);
                g.setClip(clip);

                if (avatar != null) {
                    Image scaled = avatar.getScaledInstance(av, av, Image.SCALE_SMOOTH);
                    g.drawImage(scaled, cx - av / 2, cy - av / 2, null);
                } else {
                    g.setColor(new Color(0x2A2F3A));
                    g.fillRect(cx - av / 2, cy - av / 2, av, av);
                }

                g.setClip(null);

                if (avatar == null) {
                    g.setColor(new Color(0x7B8290));
                    g.setStroke(new BasicStroke(4f));
                    g.drawOval(cx - 22, cy - 26, 44, 44);
                    g.drawRoundRect(cx - 42, cy + 18, 84, 50, 28, 28);
                }

                g.setColor(ACCENT);
                g.fillOval(cx - ringOuter / 2 + 12, cy + ringOuter / 2 - 30, 8, 8);
                g.setColor(new Color(255, 255, 255, 200));
                g.fillOval(cx + ringOuter / 2 - 18, cy + ringOuter / 2 - 30, 6, 6);

            } finally {
                g.dispose();
            }
        }
    }

    private static class ReservationRenderer extends JPanel implements ListCellRenderer<ReservationDto> {
        private final JLabel title = new JLabel();
        private final JLabel meta = new JLabel();
        private final JLabel price = new JLabel();
        private final JLabel status = new JLabel();

        ReservationRenderer() {
            setLayout(new BorderLayout(12, 6));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            setOpaque(true);

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

            title.setForeground(TEXT);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
            meta.setForeground(MUTED);
            meta.setFont(meta.getFont().deriveFont(12f));

            left.add(title);
            left.add(Box.createVerticalStrut(6));
            left.add(meta);

            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

            status.setFont(status.getFont().deriveFont(Font.BOLD, 12.5f));
            price.setForeground(TEXT);
            price.setFont(price.getFont().deriveFont(Font.BOLD, 14f));
            status.setAlignmentX(Component.RIGHT_ALIGNMENT);
            price.setAlignmentX(Component.RIGHT_ALIGNMENT);

            right.add(status);
            right.add(Box.createVerticalStrut(8));
            right.add(price);

            add(left, BorderLayout.CENTER);
            add(right, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends ReservationDto> list, ReservationDto value, int index, boolean isSelected, boolean cellHasFocus) {
            title.setText("#" + value.id + " • " + value.movieTitle);
            meta.setText(value.sessionStartIso + " • " + seatsToString(value.seats));
            price.setText((value.totalPriceCents / 100.0) + " BYN");

            status.setText(value.status);
            if ("PAID".equals(value.status)) status.setForeground(SUCCESS);
            else if ("CREATED".equals(value.status)) status.setForeground(ACCENT);
            else if ("CANCELED".equals(value.status)) status.setForeground(DANGER);
            else status.setForeground(WARNING);

            setBackground(isSelected ? new Color(0x222B3C) : CARD);
            return this;
        }

        private String seatsToString(List<SeatDto> seats) {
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
