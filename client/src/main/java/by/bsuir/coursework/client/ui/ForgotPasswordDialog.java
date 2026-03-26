package by.bsuir.coursework.client.ui;

import javax.swing.*;
import java.awt.*;

public class ForgotPasswordDialog extends JDialog {

    private final JTextField emailField = new JTextField();
    private final JPasswordField newPassword = new JPasswordField();
    private final JButton changeButton = new JButton("Сменить пароль");

    public ForgotPasswordDialog() {
        setTitle("Восстановление пароля");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        add(label("Email или телефон"));
        add(emailField);
        add(label("Новый пароль"));
        add(newPassword);
        add(changeButton);

        changeButton.addActionListener(e -> changePassword());
        setVisible(true);
    }

    private JLabel label(String text) {
        return new JLabel(text);
    }

    private void changePassword() {
        String email = emailField.getText().trim();
        String pass = new String(newPassword.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все поля");
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Функция восстановления пароля через окно входа пока не реализована.\n" +
                "В этой версии пароль можно изменить после входа: Профиль -> Безопасность.",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
