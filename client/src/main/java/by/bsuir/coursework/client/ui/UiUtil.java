package by.bsuir.coursework.client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public final class UiUtil {
    private UiUtil() {}

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void installExitFullscreenOnEsc(final JFrame frame) {
        if (frame == null) return;
        JRootPane root = frame.getRootPane();
        if (root == null) return;
        KeyStroke esc = KeyStroke.getKeyStroke("ESCAPE");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(esc, "exitFullscreen");
        root.getActionMap().put("exitFullscreen", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                if (gd.getFullScreenWindow() == frame) {
                    gd.setFullScreenWindow(null);
                }
                if (frame.isUndecorated()) {
                    Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                    frame.dispose();
                    frame.setUndecorated(false);
                    frame.setExtendedState(JFrame.NORMAL);
                    int w = Math.max(1180, (int) (bounds.width * 0.88));
                    int h = Math.max(760, (int) (bounds.height * 0.88));
                    int x = bounds.x + Math.max(0, (bounds.width - w) / 2);
                    int y = bounds.y + Math.max(0, (bounds.height - h) / 2);
                    frame.setBounds(x, y, Math.min(w, bounds.width), Math.min(h, bounds.height));
                    frame.setVisible(true);
                } else {
                    frame.setExtendedState(JFrame.NORMAL);
                }
            }
        });
    }



    public static void installTrueFullscreen(final JFrame frame) {
        if (frame == null) return;
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                Rectangle bounds = gd.getDefaultConfiguration().getBounds();
                try {
                    if (!frame.isDisplayable()) {
                        frame.setUndecorated(true);
                    }
                    frame.setResizable(false);
                    frame.setBounds(bounds);
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    if (gd.isFullScreenSupported()) {
                        gd.setFullScreenWindow(frame);
                    } else {
                        frame.setVisible(true);
                        frame.toFront();
                    }
                } catch (Exception ignored) {
                    frame.setVisible(true);
                    frame.setBounds(bounds);
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    frame.toFront();
                }
            }
        });
    }

    public static void installCloseOnEsc(final JDialog dialog) {
        if (dialog == null) return;
        JRootPane root = dialog.getRootPane();
        if (root == null) return;
        KeyStroke esc = KeyStroke.getKeyStroke("ESCAPE");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(esc, "closeDialog");
        root.getActionMap().put("closeDialog", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
    }
}
