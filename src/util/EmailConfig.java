package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class EmailConfig {
    private static final String CONFIG_FILE = "email_config.properties";
    private Properties properties;

    public EmailConfig() {
        properties = new Properties();
        // Load defaults
        properties.setProperty("mail.smtp.host", "smtp.gmail.com");
        properties.setProperty("mail.smtp.port", "587");
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.username", "sbc823@email.com");
        properties.setProperty("mail.password", "szzyjuqguaoufwjm");
        
        // Try to load from file if exists, otherwise defaults will be used
        // In a real app, you might want to force loading or UI configuration
        loadConfig();
    }

    private void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
        } catch (IOException e) {
            System.out.println("No external email config found, using defaults/placeholders.");
        }
    }

    public Properties getProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", properties.getProperty("mail.smtp.host"));
        props.put("mail.smtp.port", properties.getProperty("mail.smtp.port"));
        props.put("mail.smtp.auth", properties.getProperty("mail.smtp.auth"));
        props.put("mail.smtp.starttls.enable", properties.getProperty("mail.smtp.starttls.enable"));
        return props;
    }

    public String getUsername() {
        return properties.getProperty("mail.username");
    }

    public String getPassword() {
        return properties.getProperty("mail.password");
    }
}
