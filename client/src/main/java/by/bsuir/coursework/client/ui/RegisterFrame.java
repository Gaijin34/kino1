package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class RegisterFrame extends JFrame {

    private final ClientApi api;

    private final JTextField lastNameField = new JTextField();
    private final JTextField firstNameField = new JTextField();
    private final JTextField middleNameField = new JTextField();
    private final JComboBox<String> birthDay = new JComboBox<String>(dayItems());
    private final JComboBox<String> birthMonth = new JComboBox<String>(monthItems());
    private final JComboBox<String> birthYear = new JComboBox<String>(yearItems());
    private final JComboBox<String> genderBox = new JComboBox<String>(new String[]{"Пол", "Мужской", "Женский"});
    private final JComboBox<String> cityBox = new JComboBox<String>(new String[]{"Минск", "Гомель", "Витебск", "Гродно", "Брест", "Могилёв"});
    private final ContactField contactField = new ContactField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();
    private final JCheckBox showPassword = new JCheckBox("Показать пароль");
    private final JCheckBox promoCheck = new JCheckBox("Получать акции и уведомления");
    private final JCheckBox consentCheck = new JCheckBox("Я принимаю правила сервиса и согласен(на) на обработку персональных данных");
    private final JLabel passwordStrength = new JLabel("Надежность пароля: —");
    private final JLabel avatarLabel = new JLabel("?");
    private final UiKit.RoundedButton registerButton = UiKit.primary("Создать аккаунт");
    private final UiKit.RoundedButton backButton = UiKit.ghost("Назад ко входу");

    public RegisterFrame(ClientApi api) {
        super("Cinema — Регистрация");
        this.api = api;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(980, 880);
        setMinimumSize(new Dimension(1100, 780));
        setLocationRelativeTo(null);

        buildUi();
        UiUtil.installTrueFullscreen(this);
        UiUtil.installExitFullscreenOnEsc(this);
        wire();
        refreshAvatar();
        updatePasswordStrength();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiKit.BG);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel shell = UiKit.card();
        shell.setLayout(new BorderLayout(0, 18));
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiKit.STROKE),
                new EmptyBorder(22, 22, 22, 22)
        ));

        shell.add(topBar(), BorderLayout.NORTH);
        shell.add(UiKit.scroll(content()), BorderLayout.CENTER);

        root.add(shell, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JComponent topBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("mooon");
        eyebrow.setForeground(new Color(0x7FA0FF));
        eyebrow.setFont(eyebrow.getFont().deriveFont(Font.BOLD, 16f));
        titleBox.add(eyebrow);
        titleBox.add(Box.createVerticalStrut(8));
        titleBox.add(UiKit.title("Создание аккаунта"));
        titleBox.add(Box.createVerticalStrut(6));
        titleBox.add(UiKit.subtitle("Заполните профиль, чтобы зарегистрироваться на отдельной странице без обрезанной формы."));

        top.add(titleBox, BorderLayout.WEST);

        JButton close = new JButton("✕");
        close.setFocusable(false);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setForeground(UiKit.TEXT);
        close.setFont(close.getFont().deriveFont(Font.BOLD, 18f));
        close.addActionListener(e -> dispose());
        top.add(close, BorderLayout.EAST);

        return top;
    }

    private JComponent content() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(profileCard());
        body.add(Box.createVerticalStrut(16));
        body.add(accountCard());
        body.add(Box.createVerticalStrut(16));
        body.add(securityCard());
        body.add(Box.createVerticalStrut(18));
        body.add(actionsRow());
        body.add(Box.createVerticalStrut(8));
        return body;
    }

    private JComponent profileCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BorderLayout(18, 0));

        avatarLabel.setOpaque(true);
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setVerticalAlignment(SwingConstants.CENTER);
        avatarLabel.setPreferredSize(new Dimension(88, 88));
        avatarLabel.setFont(avatarLabel.getFont().deriveFont(Font.BOLD, 28f));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setBackground(new Color(0x4F6BFF));
        avatarLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x7A8EFF)),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel avatarWrap = new JPanel(new BorderLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.setBorder(new EmptyBorder(4, 0, 0, 0));
        avatarWrap.add(avatarLabel, BorderLayout.NORTH);
        card.add(avatarWrap, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(UiKit.sectionTitle("Личные данные"));
        right.add(Box.createVerticalStrut(8));
        right.add(UiKit.subtitle("Имя, дата рождения и город помогут корректно заполнить профиль пользователя."));
        right.add(Box.createVerticalStrut(14));
        right.add(twoCol(
                labeledField("Фамилия", lastNameField, "Например: Зайко"),
                labeledField("Имя", firstNameField, "Например: Егор")
        ));
        right.add(Box.createVerticalStrut(12));
        right.add(labeledField("Отчество", middleNameField, "Необязательно"));
        right.add(Box.createVerticalStrut(12));
        right.add(twoCol(
                birthRow(),
                labeledCombo("Пол", genderBox)
        ));
        right.add(Box.createVerticalStrut(12));
        right.add(labeledCombo("Город", cityBox));

        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JComponent accountCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(UiKit.sectionTitle("Контакты и вход"));
        card.add(Box.createVerticalStrut(8));
        card.add(UiKit.subtitle("Используйте email или телефон. Телефон автоматически форматируется в белорусский формат."));
        card.add(Box.createVerticalStrut(14));
        card.add(labeledField("Email или номер телефона", contactField, "name@mail.com или +375 (29) 123-45-67"));
        card.add(Box.createVerticalStrut(8));

        JLabel info = new JLabel("Этот контакт будет использоваться как логин для входа в приложение.");
        info.setForeground(UiKit.MUTED);
        info.setFont(info.getFont().deriveFont(12f));
        card.add(info);
        return card;
    }

    private JComponent securityCard() {
        JPanel card = UiKit.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(UiKit.sectionTitle("Безопасность"));
        card.add(Box.createVerticalStrut(8));
        card.add(UiKit.subtitle("Придумайте надежный пароль и подтвердите его. Регистрация доступна только с 12 лет."));
        card.add(Box.createVerticalStrut(14));
        card.add(twoCol(
                labeledPassword("Пароль", passwordField, "Минимум 8 символов"),
                labeledPassword("Повтор пароля", confirmPasswordField, "Введите пароль еще раз")
        ));
        card.add(Box.createVerticalStrut(10));
        passwordStrength.setForeground(UiKit.MUTED);
        passwordStrength.setFont(passwordStrength.getFont().deriveFont(Font.PLAIN, 12.5f));
        card.add(passwordStrength);
        card.add(Box.createVerticalStrut(12));

        styleCheckbox(showPassword);
        styleCheckbox(promoCheck);
        styleCheckbox(consentCheck);
        card.add(showPassword);
        card.add(Box.createVerticalStrut(4));
        card.add(promoCheck);
        card.add(Box.createVerticalStrut(4));
        card.add(consentCheck);
        return card;
    }

    private JComponent actionsRow() {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(backButton, BorderLayout.WEST);
        row.add(registerButton, BorderLayout.EAST);
        return row;
    }

    private JComponent labeledField(String label, JTextComponent field, String placeholder) {
        styleTextField(field, placeholder);
        return labeledShell(label, field);
    }

    private JComponent labeledPassword(String label, JPasswordField field, String placeholder) {
        styleTextField(field, placeholder);
        return labeledShell(label, field);
    }

    private JComponent labeledCombo(String label, JComboBox<String> combo) {
        styleCombo(combo);
        return labeledShell(label, comboShell(combo));
    }

    private JComponent birthRow() {
        styleCombo(birthDay);
        styleCombo(birthMonth);
        styleCombo(birthYear);

        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.add(comboShell(birthDay));
        row.add(comboShell(birthMonth));
        row.add(comboShell(birthYear));
        return labeledShell("Дата рождения", row);
    }

    private JPanel comboShell(JComboBox<String> combo) {
        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        box.add(combo, BorderLayout.CENTER);
        return box;
    }

    private JComponent labeledShell(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setForeground(UiKit.MUTED);
        l.setFont(l.getFont().deriveFont(11.5f));
        p.add(l, BorderLayout.NORTH);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setOpaque(true);
        shell.setBackground(UiKit.FIELD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiKit.STROKE),
                new EmptyBorder(2, 12, 2, 12)
        ));
        shell.add(field, BorderLayout.CENTER);
        p.add(shell, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    private JComponent twoCol(JComponent left, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.add(left);
        row.add(right);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return row;
    }

    private void styleTextField(JTextComponent field, String tooltip) {
        field.setBackground(UiKit.FIELD);
        field.setForeground(UiKit.TEXT);
        field.setCaretColor(UiKit.TEXT);
        field.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        field.setFont(field.getFont().deriveFont(14f));
        field.setToolTipText(tooltip);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(UiKit.FIELD);
        combo.setForeground(UiKit.TEXT);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFont(combo.getFont().deriveFont(14f));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? new Color(0x2A3140) : UiKit.FIELD);
                label.setForeground(UiKit.TEXT);
                label.setBorder(new EmptyBorder(8, 8, 8, 8));
                return label;
            }
        });
    }

    private void styleCheckbox(JCheckBox box) {
        box.setOpaque(false);
        box.setForeground(UiKit.TEXT);
        box.setFocusPainted(false);
    }

    private void wire() {
        backButton.addActionListener(e -> {
            new LoginFrame(api).setVisible(true);
            dispose();
        });

        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '\u2022';
            passwordField.setEchoChar(echo);
            confirmPasswordField.setEchoChar(echo);
        });

        SimpleDocListener avatarListener = new SimpleDocListener() {
            @Override
            public void update(DocumentEvent e) {
                refreshAvatar();
            }
        };
        lastNameField.getDocument().addDocumentListener(avatarListener);
        firstNameField.getDocument().addDocumentListener(avatarListener);

        passwordField.getDocument().addDocumentListener(new SimpleDocListener() {
            @Override
            public void update(DocumentEvent e) {
                updatePasswordStrength();
            }
        });

        registerButton.addActionListener(e -> doRegister());
        confirmPasswordField.addActionListener(e -> doRegister());
    }

    private void refreshAvatar() {
        String last = lastNameField.getText().trim();
        String first = firstNameField.getText().trim();
        String text = "?";
        if (!last.isEmpty() || !first.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (!last.isEmpty()) sb.append(Character.toUpperCase(last.charAt(0)));
            if (!first.isEmpty()) sb.append(Character.toUpperCase(first.charAt(0)));
            text = sb.toString();
        }
        avatarLabel.setText(text);
    }

    private void updatePasswordStrength() {
        String password = new String(passwordField.getPassword());
        int score = passwordScore(password);
        if (password.isEmpty()) {
            passwordStrength.setText("Надежность пароля: —");
            passwordStrength.setForeground(UiKit.MUTED);
        } else if (score <= 1) {
            passwordStrength.setText("Надежность пароля: низкая");
            passwordStrength.setForeground(new Color(0xF87171));
        } else if (score == 2) {
            passwordStrength.setText("Надежность пароля: средняя");
            passwordStrength.setForeground(new Color(0xFBBF24));
        } else if (score == 3) {
            passwordStrength.setText("Надежность пароля: хорошая");
            passwordStrength.setForeground(new Color(0x60A5FA));
        } else {
            passwordStrength.setText("Надежность пароля: высокая");
            passwordStrength.setForeground(new Color(0x34D399));
        }
    }

    private int passwordScore(String password) {
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-ZА-Я].*") && password.matches(".*[a-zа-я].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[^A-Za-zА-Яа-я0-9].*")) score++;
        return score;
    }

    private void doRegister() {
        String lastName = lastNameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String middleName = middleNameField.getText().trim();
        String birth = selectedBirthDate();
        String gender = (String) genderBox.getSelectedItem();
        String city = (String) cityBox.getSelectedItem();
        String contact = contactField.getNormalizedValue();
        String p1 = new String(passwordField.getPassword());
        String p2 = new String(confirmPasswordField.getPassword());

        if (lastName.isEmpty()) { UiUtil.error(this, "Введите фамилию"); return; }
        if (firstName.isEmpty()) { UiUtil.error(this, "Введите имя"); return; }
        if (!isValidBirthDate(birth)) { UiUtil.error(this, "Выберите корректную дату рождения"); return; }
        if (gender == null || "Пол".equals(gender)) { UiUtil.error(this, "Выберите пол"); return; }
        if (city == null || city.trim().isEmpty()) { UiUtil.error(this, "Выберите город"); return; }
        if (contact.isEmpty()) { UiUtil.error(this, "Укажите email или номер телефона"); return; }
        if (!looksLikeEmailOrPhone(contact)) { UiUtil.error(this, "Введите корректный email или номер телефона"); return; }
        if (p1.length() < 8) { UiUtil.error(this, "Пароль должен быть не короче 8 символов"); return; }
        if (!p1.equals(p2)) { UiUtil.error(this, "Пароли не совпадают"); return; }
        if (!consentCheck.isSelected()) { UiUtil.error(this, "Подтвердите согласие с правилами сервиса и обработкой данных"); return; }

        registerButton.setEnabled(false);

        final String display = (lastName + " " + firstName + (middleName.isEmpty() ? "" : " " + middleName)).trim();

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                api.register(contact, p1);
                api.login(contact, p1);
                if (!display.isEmpty()) {
                    try {
                        api.profileUpdate(display);
                    } catch (Exception ignored) {
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                registerButton.setEnabled(true);
                try {
                    get();
                    UiUtil.info(RegisterFrame.this, "Аккаунт успешно создан. Добро пожаловать в mooon!");
                    new MainFrame(api).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    UiUtil.error(RegisterFrame.this, ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private String selectedBirthDate() {
        String day = (String) birthDay.getSelectedItem();
        String month = (String) birthMonth.getSelectedItem();
        String year = (String) birthYear.getSelectedItem();
        if (day == null || month == null || year == null) return "";
        if (!day.matches("\\d{2}") || !month.matches("\\d{2}") || !year.matches("\\d{4}")) return "";
        return day + "." + month + "." + year;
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

    private boolean looksLikeEmailOrPhone(String value) {
        String v = value.trim();
        boolean email = v.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        boolean phone = v.matches("^\\+?[0-9() -]{7,20}$") || v.matches("^\\+?[0-9]{11,15}$");
        return email || phone;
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

    private abstract static class SimpleDocListener implements DocumentListener {
        public abstract void update(DocumentEvent e);
        @Override public void insertUpdate(DocumentEvent e) { update(e); }
        @Override public void removeUpdate(DocumentEvent e) { update(e); }
        @Override public void changedUpdate(DocumentEvent e) { update(e); }
    }

    private static class ContactField extends JTextField {
        private boolean adjusting;
        private boolean phoneMode;

        ContactField() {
            getDocument().addDocumentListener(new SimpleDocListener() {
                @Override
                public void update(DocumentEvent e) {
                    reformatPhoneIfNeeded();
                }
            });
        }

        String getNormalizedValue() {
            String value = getText().trim();
            if (value.contains("@")) return value;
            String digits = digitsOnly(value);
            if (digits.startsWith("80")) digits = "375" + digits.substring(2);
            else if (digits.startsWith("0")) digits = "375" + digits.substring(1);
            else if (!digits.isEmpty() && !digits.startsWith("375")) digits = "375" + digits;
            return digits.isEmpty() ? "" : "+" + digits;
        }

        private void reformatPhoneIfNeeded() {
            if (adjusting) return;
            String value = getText();
            if (value == null || value.isEmpty()) {
                phoneMode = false;
                return;
            }
            if (value.contains("@") || containsLatin(value)) {
                phoneMode = false;
                return;
            }

            phoneMode = true;
            String digits = digitsOnly(value);
            if (digits.isEmpty()) return;
            if (digits.startsWith("80")) digits = "375" + digits.substring(2);
            else if (digits.startsWith("0")) digits = "375" + digits.substring(1);
            else if (!digits.startsWith("375")) digits = "375" + digits;
            if (digits.length() > 12) digits = digits.substring(0, 12);

            String formatted = formatBelarusPhone(digits);
            if (formatted.equals(value)) return;

            int oldCaret = getCaretPosition();
            int digitsBeforeCaret = countDigitsBeforeCaret(value, oldCaret);
            adjusting = true;
            setText(formatted);
            setCaretPosition(caretForDigitIndex(formatted, digitsBeforeCaret));
            adjusting = false;
        }

        @Override
        public void replaceSelection(String content) {
            if (phoneMode && content != null && !content.isEmpty() && !content.contains("@") && !containsLatin(content)) {
                content = keepAllowedPhoneChars(content);
            }
            super.replaceSelection(content);
        }

        private static String digitsOnly(String value) {
            StringBuilder sb = new StringBuilder(value.length());
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                if (Character.isDigit(ch)) sb.append(ch);
            }
            return sb.toString();
        }

        private static boolean containsLatin(String value) {
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) return true;
            }
            return false;
        }

        private static String keepAllowedPhoneChars(String value) {
            StringBuilder sb = new StringBuilder(value.length());
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                if (Character.isDigit(ch) || ch == '+' || ch == ' ' || ch == '(' || ch == ')' || ch == '-') {
                    sb.append(ch);
                }
            }
            return sb.toString();
        }

        private static int countDigitsBeforeCaret(String text, int caret) {
            int count = 0;
            for (int i = 0; i < Math.min(text.length(), Math.max(caret, 0)); i++) {
                if (Character.isDigit(text.charAt(i))) count++;
            }
            return count;
        }

        private static int caretForDigitIndex(String text, int digitIndex) {
            if (digitIndex <= 0) return 0;
            int count = 0;
            for (int i = 0; i < text.length(); i++) {
                if (Character.isDigit(text.charAt(i))) {
                    count++;
                    if (count >= digitIndex) return i + 1;
                }
            }
            return text.length();
        }

        private static String formatBelarusPhone(String digits) {
            String country = digits.substring(0, Math.min(3, digits.length()));
            String operator = digits.length() > 3 ? digits.substring(3, Math.min(5, digits.length())) : "";
            String first = digits.length() > 5 ? digits.substring(5, Math.min(8, digits.length())) : "";
            String second = digits.length() > 8 ? digits.substring(8, Math.min(10, digits.length())) : "";
            String third = digits.length() > 10 ? digits.substring(10, Math.min(12, digits.length())) : "";

            StringBuilder sb = new StringBuilder(18);
            sb.append('+').append(country);
            if (!operator.isEmpty()) {
                sb.append(" (").append(operator);
                if (operator.length() == 2) sb.append(')');
            }
            if (!first.isEmpty()) sb.append(' ').append(first);
            if (!second.isEmpty()) sb.append('-').append(second);
            if (!third.isEmpty()) sb.append('-').append(third);
            return sb.toString();
        }
    }

}