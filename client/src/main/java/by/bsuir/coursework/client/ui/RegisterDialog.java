package by.bsuir.coursework.client.ui;

import by.bsuir.coursework.client.net.ClientApi;

import javax.swing.*;
import java.awt.*;


public class RegisterDialog extends JDialog {

    private final ClientApi api;

    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField password2 = new JPasswordField();
    private final JButton registerBtn = new JButton("Зарегистрироваться");
    private boolean success;

    public RegisterDialog(Frame owner, ClientApi api) {
        super(owner, "Регистрация", true);
        this.api = api;

        setSize(420, 240);
        setLocationRelativeTo(owner);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Логин:"));
        form.add(username);
        form.add(new JLabel("Пароль:"));
        form.add(password);
        form.add(new JLabel("Повтор пароля:"));
        form.add(password2);
        form.add(new JLabel());
        form.add(registerBtn);

        setContentPane(form);

        registerBtn.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(registerBtn);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getRegisteredUsername() {
        return username.getText().trim();
    }

    private void doRegister() {
        final String u = username.getText().trim();
        final String p1 = new String(password.getPassword());
        final String p2 = new String(password2.getPassword());

        if (u.isEmpty()) {
            UiUtil.error(this, "Введите логин");
            return;
        }
        if (!p1.equals(p2)) {
            UiUtil.error(this, "Пароли не совпадают");
            return;
        }
        if (p1.length() < 4) {
            UiUtil.error(this, "Пароль минимум 4 символа");
            return;
        }

        registerBtn.setEnabled(false);

        SwingWorker<Void, Void> w = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                api.register(u, p1);
                return null;
            }

            @Override
            protected void done() {
                registerBtn.setEnabled(true);
                try {
                    get();
                    success = true;
                    UiUtil.info(RegisterDialog.this, "Аккаунт создан. Теперь можно войти.");
                    dispose();
                } catch (Exception ex) {
                    UiUtil.error(RegisterDialog.this, ex.getMessage());
                }
            }
        };
        w.execute();
    }
}
