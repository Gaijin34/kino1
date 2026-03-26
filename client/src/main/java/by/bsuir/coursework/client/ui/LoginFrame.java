package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Properties;


public class LoginFrame extends JFrame {

    private final ClientApi api;

    private final CardLayout cards = new CardLayout();
    private final JPanel pageHost = new JPanel(cards);


    private final HintTextField loginUser = new HintTextField("Введите email или телефон");
    private final HintPasswordField loginPass = new HintPasswordField("Введите пароль");
    private final JCheckBox rememberMe = new JCheckBox("Запомнить меня");
    private final JLabel forgot = link("Забыли пароль?");
    private final RoundedButton loginBtn = primary("Войти");
    private final RoundedButton openRegisterBtn = secondary("Создать аккаунт");


    private final HintTextField regLastName = new HintTextField("Фамилия");
    private final HintTextField regFirstName = new HintTextField("Имя");
    private final HintTextField regMiddleName = new HintTextField("Отчество (необязательно)");
    private final JComboBox<String> regBirthDay = new JComboBox<>(dayItems());
    private final JComboBox<String> regBirthMonth = new JComboBox<>(monthItems());
    private final JComboBox<String> regBirthYear = new JComboBox<>(yearItems());
    private final JComboBox<String> regGender = new JComboBox<>(new String[]{"Пол", "Мужской", "Женский"});
    private final JComboBox<String> regCity = new JComboBox<>(new String[]{"Минск", "Гомель", "Витебск", "Гродно", "Брест", "Могилёв"});
    private final ContactField regEmailOrPhone = new ContactField("Email или номер телефона");
    private final HintPasswordField regPass1 = new HintPasswordField("Придумайте пароль");
    private final HintPasswordField regPass2 = new HintPasswordField("Повторите пароль");
    private final JCheckBox regShowPasswords = new JCheckBox("Показать пароль");
    private final JCheckBox regConsent = new JCheckBox("<html>Я согласен(на) с обработкой персональных данных и правилами сервиса</html>");
    private final JLabel regPasswordStrength = new JLabel("Надежность пароля: —");
    private final AvatarBadge regAvatar = new AvatarBadge();
    private final RoundedButton regBtn = primary("Создать аккаунт");
    private final RoundedButton backToLoginBtn = secondary("Назад ко входу");

    private final File rememberFile = new File(System.getProperty("user.home"), ".cinema-client-remember.properties");

    private static final Color BG = new Color(0x0B1020);
    private static final Color PANEL = new Color(0x151A24);
    private static final Color PANEL_2 = new Color(0x1A2030);
    private static final Color FIELD = new Color(0x242833);
    private static final Color FIELD_STROKE = new Color(0x30374A);
    private static final Color TEXT = new Color(0xF3F4F6);
    private static final Color MUTED = new Color(0xA2AABA);
    private static final Color MUTED2 = new Color(0x8B93A7);
    private static final Color ACCENT = new Color(0x4F6BFF);

    public LoginFrame(ClientApi api) {
        super("Cinema — Авторизация");
        this.api = api;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1120, 860);
        setMinimumSize(new Dimension(980, 760));
        setLocationRelativeTo(null);
        setUndecorated(true);

        setContentPane(buildRoot());
        UiUtil.installTrueFullscreen(this);
        UiUtil.installExitFullscreenOnEsc(this);
        installDragMove();

        loadRemembered();
        wire();
        refreshAvatar();
        updatePasswordStrength();
        showLogin();
    }

    private void wire() {
        openRegisterBtn.addActionListener(e -> {
            RegisterFrame frame = new RegisterFrame(api);
            frame.setVisible(true);
            dispose();
        });
        backToLoginBtn.addActionListener(e -> showLogin());

        forgot.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                new ForgotPasswordDialog();
            }
        });

        regShowPasswords.setOpaque(false);
        regShowPasswords.setForeground(TEXT);
        regConsent.setOpaque(false);
        regConsent.setForeground(TEXT);
        rememberMe.setOpaque(false);
        rememberMe.setForeground(TEXT);

        regShowPasswords.addActionListener(e -> {
            char echo = regShowPasswords.isSelected() ? (char) 0 : '•';
            regPass1.setEchoChar(echo);
            regPass2.setEchoChar(echo);
        });

        DocumentListener avatarListener = new SimpleDocumentListener() {
            @Override public void update(DocumentEvent e) { refreshAvatar(); }
        };
        regFirstName.getDocument().addDocumentListener(avatarListener);
        regLastName.getDocument().addDocumentListener(avatarListener);

        regPass1.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override public void update(DocumentEvent e) { updatePasswordStrength(); }
        });

        loginBtn.addActionListener(e -> doLogin());
        regBtn.addActionListener(e -> doRegister());
        loginPass.addActionListener(e -> doLogin());
        regPass2.addActionListener(e -> doRegister());
    }

    private JComponent buildRoot() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(18, 24, 8, 18));

        JLabel brand = new JLabel("mooon");
        brand.setForeground(TEXT);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 28f));
        topBar.add(brand, BorderLayout.WEST);

        JButton close = new JButton("✕");
        close.setFocusable(false);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setForeground(new Color(0xD1D5DB));
        close.setFont(close.getFont().deriveFont(Font.BOLD, 18f));
        close.addActionListener(e -> dispose());
        topBar.add(close, BorderLayout.EAST);

        pageHost.setOpaque(false);
        pageHost.add(buildLoginPage(), "login");
        pageHost.add(buildRegisterPage(), "register");

        root.add(topBar, BorderLayout.NORTH);
        root.add(pageHost, BorderLayout.CENTER);
        return root;
    }

    private JComponent buildLoginPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(10, 24, 24, 24));

        JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
        split.setOpaque(false);
        split.add(buildHeroPanel());
        split.add(buildLoginPanel());
        split.setPreferredSize(new Dimension(1040, 720));

        page.add(split);
        return page;
    }

    private JComponent buildHeroPanel() {
        RoundedPanel hero = new RoundedPanel(28);
        hero.setBackground(PANEL_2);
        hero.setLayout(new BorderLayout());
        hero.setBorder(new EmptyBorder(36, 36, 36, 36));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel badge = new JLabel("Кинотеатр и билеты онлайн");
        badge.setOpaque(true);
        badge.setBackground(new Color(79, 107, 255, 40));
        badge.setForeground(new Color(0xDCE4FF));
        badge.setBorder(new EmptyBorder(8, 12, 8, 12));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = h1("Добро пожаловать в mooon");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 38f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel text = hint("<html><div style='width:340px'>Быстрый вход в личный кабинет, покупка билетов, история заказов, сертификаты и управление профилем — всё в одном приложении.</div></html>");
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setFont(text.getFont().deriveFont(14f));

        content.add(badge);
        content.add(Box.createVerticalStrut(24));
        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(text);
        content.add(Box.createVerticalStrut(28));
        content.add(feature("• Быстрая регистрация нового пользователя"));
        content.add(Box.createVerticalStrut(10));
        content.add(feature("• Вход по email или номеру телефона"));
        content.add(Box.createVerticalStrut(10));
        content.add(feature("• История билетов, бонусы и сертификаты"));
        content.add(Box.createVerticalGlue());

        hero.add(content, BorderLayout.CENTER);
        return hero;
    }

    private JLabel feature(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(0xD1D5DB));
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 15f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JComponent buildLoginPanel() {
        RoundedPanel panel = new RoundedPanel(28);
        panel.setBackground(PANEL);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(38, 34, 34, 34));

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = h1("Вход");
        JLabel sub = hint("Для входа используйте email/телефон и пароль.");

        p.add(title);
        p.add(Box.createVerticalStrut(8));
        p.add(sub);
        p.add(Box.createVerticalStrut(24));
        p.add(field("Email или номер телефона", loginUser));
        p.add(Box.createVerticalStrut(14));
        p.add(passwordField("Пароль", loginPass));
        p.add(Box.createVerticalStrut(12));

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(rememberMe, BorderLayout.WEST);
        row.add(forgot, BorderLayout.EAST);
        p.add(row);
        p.add(Box.createVerticalStrut(18));
        p.add(fullWidth(loginBtn, 46));
        p.add(Box.createVerticalStrut(14));

        JLabel divider = hint("Нет аккаунта? Перейдите на отдельную страницу регистрации.");
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(divider);
        p.add(Box.createVerticalStrut(10));
        p.add(fullWidth(openRegisterBtn, 44));
        p.add(Box.createVerticalGlue());

        panel.add(p, BorderLayout.CENTER);
        return panel;
    }

    private JComponent buildRegisterPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(6, 24, 24, 24));

        JPanel shell = new JPanel(new BorderLayout(20, 0));
        shell.setOpaque(false);
        shell.setPreferredSize(new Dimension(1100, 740));
        shell.add(buildRegisterAside(), BorderLayout.WEST);
        shell.add(buildRegisterPanel(), BorderLayout.CENTER);

        page.add(shell);
        return page;
    }

    private JComponent buildRegisterAside() {
        RoundedPanel aside = new RoundedPanel(28);
        aside.setBackground(PANEL_2);
        aside.setBorder(new EmptyBorder(28, 24, 28, 24));
        aside.setLayout(new BoxLayout(aside, BoxLayout.Y_AXIS));
        aside.setPreferredSize(new Dimension(280, 720));

        JLabel title = new JLabel("Регистрация");
        title.setForeground(TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel text = hint("<html><div style='width:210px'>Создайте аккаунт на отдельной странице: заполните личные данные, контакты и настройки безопасности.</div></html>");
        text.setAlignmentX(Component.LEFT_ALIGNMENT);

        aside.add(title);
        aside.add(Box.createVerticalStrut(12));
        aside.add(text);
        aside.add(Box.createVerticalStrut(24));
        aside.add(regAvatar);
        regAvatar.setAlignmentX(Component.LEFT_ALIGNMENT);
        aside.add(Box.createVerticalStrut(14));
        aside.add(feature("• Отдельная страница без тесного модального окна"));
        aside.add(Box.createVerticalStrut(10));
        aside.add(feature("• Проверка возраста и даты рождения"));
        aside.add(Box.createVerticalStrut(10));
        aside.add(feature("• Маска телефона и контроль пароля"));
        aside.add(Box.createVerticalGlue());
        aside.add(fullWidth(backToLoginBtn, 42));
        return aside;
    }

    private JComponent buildRegisterPanel() {
        RoundedPanel panel = new RoundedPanel(28);
        panel.setBackground(PANEL);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(28, 30, 18, 30));

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = h1("Создание аккаунта");
        JLabel sub = hint("Заполните форму полностью. После регистрации вы сразу войдете в приложение.");

        p.add(title);
        p.add(Box.createVerticalStrut(8));
        p.add(sub);
        p.add(Box.createVerticalStrut(22));

        p.add(sectionTitle("Основные данные"));
        p.add(Box.createVerticalStrut(10));
        p.add(twoColumnRow(field("Фамилия", regLastName), field("Имя", regFirstName)));
        p.add(Box.createVerticalStrut(12));
        p.add(field("Отчество", regMiddleName));
        p.add(Box.createVerticalStrut(12));
        p.add(twoColumnRow(birthDateField("Дата рождения"), comboField("Пол", regGender)));

        p.add(Box.createVerticalStrut(18));
        p.add(sectionTitle("Контакты"));
        p.add(Box.createVerticalStrut(10));
        p.add(twoColumnRow(comboField("Город", regCity), field("Email или номер телефона", regEmailOrPhone)));

        p.add(Box.createVerticalStrut(18));
        p.add(sectionTitle("Безопасность"));
        p.add(Box.createVerticalStrut(10));
        p.add(passwordField("Придумайте пароль", regPass1));
        p.add(Box.createVerticalStrut(8));
        p.add(passwordStrengthRow());
        p.add(Box.createVerticalStrut(12));
        p.add(passwordField("Повторите пароль", regPass2));
        p.add(Box.createVerticalStrut(10));
        p.add(checkRow(regShowPasswords, 28));
        p.add(Box.createVerticalStrut(12));
        p.add(hint("<html><span style='color:#8B93A7'>Дата рождения выбирается из списков. Регистрация доступна пользователям от 12 лет.</span></html>"));
        p.add(Box.createVerticalStrut(12));
        p.add(checkRow(regConsent, 42));
        p.add(Box.createVerticalStrut(18));
        p.add(fullWidth(regBtn, 48));
        p.add(Box.createVerticalStrut(8));

        JScrollPane sp = new JScrollPane(p);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAvatar() {
        String first = regFirstName.getText().trim();
        String last = regLastName.getText().trim();
        String initials = "?";
        if (!last.isEmpty() || !first.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (!last.isEmpty()) sb.append(Character.toUpperCase(last.charAt(0)));
            if (!first.isEmpty()) sb.append(Character.toUpperCase(first.charAt(0)));
            initials = sb.toString();
        }
        regAvatar.setText(initials);
    }

    private void updatePasswordStrength() {
        String password = new String(regPass1.getPassword());
        String label;
        Color color;
        int score = passwordScore(password);
        if (password.isEmpty()) {
            label = "Надежность пароля: —";
            color = MUTED2;
        } else if (score <= 1) {
            label = "Надежность пароля: низкая";
            color = new Color(0xF87171);
        } else if (score == 2) {
            label = "Надежность пароля: средняя";
            color = new Color(0xFBBF24);
        } else if (score == 3) {
            label = "Надежность пароля: хорошая";
            color = new Color(0x60A5FA);
        } else {
            label = "Надежность пароля: высокая";
            color = new Color(0x34D399);
        }
        regPasswordStrength.setText(label);
        regPasswordStrength.setForeground(color);
    }

    private int passwordScore(String password) {
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-ZА-Я].*") && password.matches(".*[a-zа-я].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[^A-Za-zА-Яа-я0-9].*")) score++;
        return score;
    }

    private void showLogin() {
        cards.show(pageHost, "login");
    }

    private void showRegister() {
        cards.show(pageHost, "register");
    }

    private void doLogin() {
        String u = loginUser.getText().trim();
        String pw = new String(loginPass.getPassword());

        if (u.isEmpty() || pw.isEmpty()) {
            UiUtil.error(this, "Введите логин и пароль");
            return;
        }

        loginBtn.setEnabled(false);

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.login(u, pw);
                return null;
            }
            @Override protected void done() {
                loginBtn.setEnabled(true);
                try {
                    get();
                    if (rememberMe.isSelected()) saveRemembered(u);
                    else clearRemembered();

                    new MainFrame(api).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    UiUtil.error(LoginFrame.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void doRegister() {
        String lastName = regLastName.getText().trim();
        String firstName = regFirstName.getText().trim();
        String middleName = regMiddleName.getText().trim();
        String gender = (String) regGender.getSelectedItem();
        String birth = selectedBirthDate();
        String city = (String) regCity.getSelectedItem();
        String emailOrPhone = regEmailOrPhone.getNormalizedValue();
        String p1 = new String(regPass1.getPassword());
        String p2 = new String(regPass2.getPassword());

        if (lastName.isEmpty()) { UiUtil.error(this, "Введите фамилию"); return; }
        if (firstName.isEmpty()) { UiUtil.error(this, "Введите имя"); return; }
        if (!isValidBirthDate(birth)) { UiUtil.error(this, "Выберите корректную дату рождения"); return; }
        if (gender == null || gender.equals("Пол")) { UiUtil.error(this, "Выберите пол"); return; }
        if (city == null || city.trim().isEmpty()) { UiUtil.error(this, "Выберите город"); return; }
        if (emailOrPhone.isEmpty()) { UiUtil.error(this, "Укажите email или номер телефона"); return; }
        if (!looksLikeEmailOrPhone(emailOrPhone)) { UiUtil.error(this, "Введите корректный email или номер телефона в формате name@mail.com или +375 (29) 123-45-67"); return; }
        if (p1.isEmpty()) { UiUtil.error(this, "Введите пароль"); return; }
        if (p1.length() < 8) { UiUtil.error(this, "Пароль должен быть не короче 8 символов"); return; }
        if (!p1.equals(p2)) { UiUtil.error(this, "Пароли не совпадают"); return; }
        if (!regConsent.isSelected()) { UiUtil.error(this, "Подтвердите согласие с правилами и обработкой данных"); return; }

        regBtn.setEnabled(false);

        String display = (lastName + " " + firstName + (middleName.isEmpty() ? "" : " " + middleName)).trim();

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.register(emailOrPhone, p1);
                api.login(emailOrPhone, p1);
                if (!display.isEmpty()) {
                    try { api.profileUpdate(display); } catch (Exception ignored) {}
                }
                return null;
            }
            @Override protected void done() {
                regBtn.setEnabled(true);
                try {
                    get();
                    UiUtil.info(LoginFrame.this, "Аккаунт успешно создан. Добро пожаловать в mooon!");
                    new MainFrame(api).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    UiUtil.error(LoginFrame.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private JLabel h1(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 24f));
        return l;
    }

    private JLabel hint(String html) {
        JLabel l = new JLabel(html);
        l.setForeground(MUTED);
        l.setFont(l.getFont().deriveFont(12f));
        return l;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        return l;
    }

    private JComponent twoColumnRow(JComponent left, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.add(left);
        row.add(right);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return row;
    }

    private JComponent checkRow(JCheckBox checkBox, int maxHeight) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(checkBox, BorderLayout.WEST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, maxHeight));
        return row;
    }

    private JComponent field(String label, JTextComponent field) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED2);
        l.setFont(l.getFont().deriveFont(11f));

        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_STROKE),
                new EmptyBorder(1, 12, 1, 12)
        ));
        box.setLayout(new BorderLayout());

        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(true);
        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(field.getFont().deriveFont(14f));

        box.add(field, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(4, 4));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(box, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(10, 52));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return wrap;
    }

    private JComponent birthDateField(String label) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED2);
        l.setFont(l.getFont().deriveFont(11f));

        configureCombo(regBirthDay);
        configureCombo(regBirthMonth);
        configureCombo(regBirthYear);

        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.add(comboBox(regBirthDay));
        row.add(comboBox(regBirthMonth));
        row.add(comboBox(regBirthYear));

        JPanel wrap = new JPanel(new BorderLayout(4, 4));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(row, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(10, 52));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return wrap;
    }

    private RoundedPanel comboBox(JComboBox<String> combo) {
        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_STROKE),
                new EmptyBorder(0, 10, 0, 10)
        ));
        box.setLayout(new BorderLayout());
        box.add(combo, BorderLayout.CENTER);
        return box;
    }

    private void configureCombo(JComboBox<String> combo) {
        combo.setOpaque(true);
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setBorder(BorderFactory.createEmptyBorder());
    }

    private String selectedBirthDate() {
        String day = (String) regBirthDay.getSelectedItem();
        String month = (String) regBirthMonth.getSelectedItem();
        String year = (String) regBirthYear.getSelectedItem();
        if (day == null || month == null || year == null) return "";
        if (!day.matches("\\d{2}") || !month.matches("\\d{2}") || !year.matches("\\d{4}")) return "";
        return day + "." + month + "." + year;
    }

    private JComponent comboField(String label, JComboBox<String> combo) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED2);
        l.setFont(l.getFont().deriveFont(11f));

        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_STROKE),
                new EmptyBorder(0, 10, 0, 10)
        ));
        box.setLayout(new BorderLayout());
        configureCombo(combo);
        box.add(combo, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(4, 4));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(box, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(10, 52));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return wrap;
    }

    private JComponent passwordField(String label, HintPasswordField pf) {
        JLabel l = new JLabel(label);
        l.setForeground(MUTED2);
        l.setFont(l.getFont().deriveFont(11f));

        RoundedPanel box = new RoundedPanel(14);
        box.setBackground(FIELD);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_STROKE),
                new EmptyBorder(1, 12, 1, 8)
        ));
        box.setLayout(new BorderLayout());

        pf.setBorder(BorderFactory.createEmptyBorder());
        pf.setOpaque(true);
        pf.setBackground(FIELD);
        pf.setForeground(TEXT);
        pf.setCaretColor(TEXT);
        pf.setFont(pf.getFont().deriveFont(14f));

        JButton eye = new JButton();
        eye.setFocusable(false);
        eye.setBorderPainted(false);
        eye.setContentAreaFilled(false);
        eye.setForeground(MUTED2);
        eye.setIcon(new EyeIcon(MUTED2, 16, 16));

        final char defaultEcho = pf.getEchoChar();
        eye.addActionListener(e -> {
            boolean shown = pf.getEchoChar() == (char) 0;
            if (shown) pf.setEchoChar(defaultEcho);
            else pf.setEchoChar((char) 0);
            eye.setIcon(new EyeIcon(MUTED2, 16, 16, !shown));
            pf.repaint();
        });

        box.add(pf, BorderLayout.CENTER);
        box.add(eye, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout(4, 4));
        wrap.setOpaque(false);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(box, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(10, 52));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return wrap;
    }

    private JComponent passwordStrengthRow() {
        regPasswordStrength.setForeground(MUTED2);
        regPasswordStrength.setFont(regPasswordStrength.getFont().deriveFont(Font.PLAIN, 12f));
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(regPasswordStrength, BorderLayout.WEST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return row;
    }

    private boolean looksLikeEmailOrPhone(String value) {
        String v = value.trim();
        boolean email = v.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        boolean phone = v.matches("^\\+?[0-9() -]{7,20}$");
        return email || phone;
    }

    private boolean isValidBirthDate(String value) {
        if (value == null || !value.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) return false;
        try {
            LocalDate date = LocalDate.parse(value, DateTimeFormatter.ofPattern("dd.MM.uuuu"));
            LocalDate now = LocalDate.now();
            if (date.isAfter(now)) return false;
            if (date.isBefore(LocalDate.of(1900, 1, 1))) return false;
            return Period.between(date, now).getYears() >= 12;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private static String[] dayItems() {
        String[] items = new String[32];
        items[0] = "День";
        for (int i = 1; i <= 31; i++) items[i] = String.format("%02d", i);
        return items;
    }

    private static String[] monthItems() {
        String[] items = new String[13];
        items[0] = "Месяц";
        for (int i = 1; i <= 12; i++) items[i] = String.format("%02d", i);
        return items;
    }

    private static String[] yearItems() {
        int current = LocalDate.now().getYear();
        String[] items = new String[current - 1900 + 2];
        items[0] = "Год";
        int idx = 1;
        for (int y = current; y >= 1900; y--) items[idx++] = String.valueOf(y);
        return items;
    }

    private static JComponent fullWidth(JButton b, int height) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(b, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(10, height));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return p;
    }

    private static JLabel link(String text) {
        JLabel l = new JLabel("<html><span style='color:#7FA0FF; text-decoration: underline;'>" + text + "</span></html>");
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }

    private static RoundedButton primary(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setBorder(new EmptyBorder(5, 14, 5, 14));
        return b;
    }

    private static RoundedButton secondary(String text) {
        RoundedButton b = new RoundedButton(text, 16);
        b.setFocusable(false);
        b.setBackground(new Color(0x26314A));
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setBorder(new EmptyBorder(5, 14, 5, 14));
        return b;
    }

    private void loadRemembered() {
        if (!rememberFile.exists()) return;
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(rememberFile)) {
            p.load(in);
            String u = p.getProperty("username", "");
            if (!u.trim().isEmpty()) {
                loginUser.setText(u.trim());
                rememberMe.setSelected(true);
                loginPass.requestFocusInWindow();
            }
        } catch (Exception ignored) {}
    }

    private void saveRemembered(String username) {
        try {
            Properties p = new Properties();
            p.setProperty("username", username);
            try (FileOutputStream out = new FileOutputStream(rememberFile)) {
                p.store(out, "cinema client remember");
            }
        } catch (Exception ignored) {}
    }

    private void clearRemembered() {
        try { if (rememberFile.exists()) rememberFile.delete(); } catch (Exception ignored) {}
    }

    private void installDragMove() {
        final Point[] start = new Point[1];
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { start[0] = e.getPoint(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (start[0] == null) return;
                Point p = e.getLocationOnScreen();
                setLocation(p.x - start[0].x, p.y - start[0].y);
            }
        });
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        RoundedPanel(int radius) { this.radius = radius; setOpaque(false); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            } finally { g.dispose(); }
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
            int r = Math.min(255, bg.getRed() + 18);
            int g = Math.min(255, bg.getGreen() + 18);
            int b = Math.min(255, bg.getBlue() + 18);
            this.hover = new Color(r, g, b);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isHover = getModel().isRollover();
                boolean isPressed = getModel().isArmed() && getModel().isPressed();

                Color bg = normal;
                if (!isEnabled()) bg = new Color(0x3B445C);
                else if (isPressed) bg = new Color(Math.max(0, normal.getRed() - 22), Math.max(0, normal.getGreen() - 22), Math.max(0, normal.getBlue() - 22));
                else if (isHover) bg = hover;

                g.setColor(bg);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g.setColor(new Color(255, 255, 255, isEnabled() ? 30 : 10));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

                FontMetrics fm = g.getFontMetrics(getFont());
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g.setFont(getFont());
                g.setColor(isEnabled() ? getForeground() : new Color(0xD1D5DB));
                g.drawString(getText(), tx, ty);
            } finally { g.dispose(); }
        }
    }

    private static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hint == null) return;
            if (getText() != null && !getText().isEmpty()) return;
            if (isFocusOwner()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B7280));
                g2.setFont(getFont().deriveFont(Font.PLAIN));
                Insets in = getInsets();
                g2.drawString(hint, in.left + 2, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
            } finally { g2.dispose(); }
        }
    }

    private static class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hint == null) return;
            if (getPassword() != null && getPassword().length > 0) return;
            if (isFocusOwner()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6B7280));
                g2.setFont(getFont().deriveFont(Font.PLAIN));
                Insets in = getInsets();
                g2.drawString(hint, in.left + 2, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
            } finally { g2.dispose(); }
        }
    }

    private static abstract class SimpleDocumentListener implements DocumentListener {
        public abstract void update(DocumentEvent e);
        @Override public void insertUpdate(DocumentEvent e) { update(e); }
        @Override public void removeUpdate(DocumentEvent e) { update(e); }
        @Override public void changedUpdate(DocumentEvent e) { update(e); }
    }

    private static class ContactField extends HintTextField {
        private boolean adjusting;
        ContactField(String hint) {
            super(hint);
            getDocument().addDocumentListener(new SimpleDocumentListener() {
                @Override public void update(DocumentEvent e) {
                    SwingUtilities.invokeLater(() -> reformatPhoneIfNeeded());
                }
            });
        }

        String getNormalizedValue() {
            String value = getText().trim();
            if (value.contains("@")) return value;
            String digits = value.replaceAll("\\D", "");
            if (digits.startsWith("80")) digits = "375" + digits.substring(2);
            else if (digits.startsWith("0")) digits = "375" + digits.substring(1);
            else if (!digits.isEmpty() && !digits.startsWith("375")) digits = "375" + digits;
            return digits.isEmpty() ? "" : "+" + digits;
        }

        private void reformatPhoneIfNeeded() {
            if (adjusting) return;
            String value = getText();
            if (value == null || value.isEmpty() || value.contains("@") || value.matches(".*[A-Za-z].*")) return;
            String digits = value.replaceAll("\\D", "");
            if (digits.isEmpty()) return;
            if (digits.startsWith("80")) digits = "375" + digits.substring(2);
            else if (digits.startsWith("0")) digits = "375" + digits.substring(1);
            else if (!digits.startsWith("375")) digits = "375" + digits;
            if (digits.length() > 12) digits = digits.substring(0, 12);
            String formatted = formatBelarusPhone(digits);
            adjusting = true;
            int caret = formatted.length();
            setText(formatted);
            setCaretPosition(Math.min(caret, formatted.length()));
            adjusting = false;
        }

        private static String formatBelarusPhone(String digits) {
            String country = digits.substring(0, Math.min(3, digits.length()));
            String operator = digits.length() > 3 ? digits.substring(3, Math.min(5, digits.length())) : "";
            String first = digits.length() > 5 ? digits.substring(5, Math.min(8, digits.length())) : "";
            String second = digits.length() > 8 ? digits.substring(8, Math.min(10, digits.length())) : "";
            String third = digits.length() > 10 ? digits.substring(10, Math.min(12, digits.length())) : "";

            StringBuilder sb = new StringBuilder("+").append(country);
            if (!operator.isEmpty()) sb.append(" (").append(operator);
            if (operator.length() == 2) sb.append(")");
            if (!first.isEmpty()) sb.append(" ").append(first);
            if (!second.isEmpty()) sb.append("-").append(second);
            if (!third.isEmpty()) sb.append("-").append(third);
            return sb.toString();
        }
    }

    private static class AvatarBadge extends JComponent {
        private String text = "?";
        AvatarBadge() { setPreferredSize(new Dimension(54, 54)); }
        void setText(String text) { this.text = text; repaint(); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x4F6BFF), getWidth(), getHeight(), new Color(0x7C3AED));
                g.setPaint(gp);
                g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g.setColor(new Color(255, 255, 255, 60));
                g.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g.setColor(Color.WHITE);
                Font f = getFont().deriveFont(Font.BOLD, 18f);
                g.setFont(f);
                FontMetrics fm = g.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(text)) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g.drawString(text, tx, ty);
            } finally { g.dispose(); }
        }
    }

    private static class EyeIcon implements Icon {
        private final Color color;
        private final int w, h;
        private final boolean open;
        EyeIcon(Color color, int w, int h) { this(color, w, h, true); }
        EyeIcon(Color color, int w, int h, boolean open) {
            this.color = color; this.w = w; this.h = h; this.open = open;
        }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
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
            } finally { g.dispose(); }
        }
    }
}
