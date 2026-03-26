package by.bsuir.coursework.client;

import by.bsuir.coursework.client.net.ClientApi;
import by.bsuir.coursework.client.ui.LoginFrame;
import java.awt.Color;

import javax.swing.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;


public class CinemaClientApp {

    private static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            UIManager.put("control", new Color(0xF6F7FB));
            UIManager.put("info", new Color(0xF6F7FB));
            UIManager.put("nimbusLightBackground", Color.WHITE);
        } catch (Exception ignored) {}
    }


    public static void main(String[] args) {
        applyLookAndFeel();
        String configPath = (args.length > 0 && args[0] != null && !args[0].trim().isEmpty())
                ? args[0].trim()
                : "client.properties";

        Properties p = new Properties();

        boolean loaded = loadFromFileSystem(p, configPath);
        if (!loaded) {
            loaded = loadFromResources(p, "client.properties");
        }

        if (!loaded) {
            System.err.println("FATAL: cannot load client configuration.");
            System.err.println("Tried filesystem path: " + new File(configPath).getAbsolutePath());
            System.err.println("Tried classpath resource: client.properties");
            System.err.println("Fix options:");
            System.err.println(" 1) Pass full path as argument: <abs_path_to_client.properties>");
            System.err.println(" 2) Put client.properties into Working directory");
            System.err.println(" 3) Ensure client/src/main/resources/client.properties exists and is on classpath");
            return;
        }

        final String host = p.getProperty("host", "127.0.0.1");
        final int port = Integer.parseInt(p.getProperty("port", "5555"));

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                                ClientApi api = new ClientApi(host, port);
                new LoginFrame(api).setVisible(true);
            }
        });
    }

    private static boolean loadFromFileSystem(Properties p, String configPath) {
        File f = new File(configPath);
        System.out.println("Config (fs) try: " + f.getAbsolutePath());
        if (!f.exists() || !f.isFile()) return false;

        try (FileInputStream in = new FileInputStream(f)) {
            p.load(in);
            System.out.println("Loaded config from filesystem: " + f.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("Failed to read config from filesystem: " + f.getAbsolutePath());
            System.err.println("Reason: " + e.getMessage());
            return false;
        }
    }

    private static boolean loadFromResources(Properties p, String resourceName) {
        System.out.println("Config (classpath) try: " + resourceName);
        try (InputStream in = CinemaClientApp.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) return false;
            p.load(in);
            System.out.println("Loaded config from classpath resource: " + resourceName);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to read config from classpath resource: " + resourceName);
            System.err.println("Reason: " + e.getMessage());
            return false;
        }
    }
}