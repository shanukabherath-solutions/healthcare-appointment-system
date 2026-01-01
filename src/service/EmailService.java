package service;

import util.EmailConfig;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

public class EmailService {
    private EmailConfig config;

    public EmailService() {
        this.config = new EmailConfig();
    }

    public void sendEmail(String to, String subject, String body) {
        if (to == null || to.isEmpty() || to.equals("N/A")) {
            System.out.println("Skipping email: No recipient address.");
            return;
        }

        // Run async to not block the UI
        CompletableFuture.runAsync(() -> {
            try {
                Properties props = config.getProperties();
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(config.getUsername(), config.getPassword());
                    }
                });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(config.getUsername()));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
                message.setSubject(subject);
                message.setText(body);

                Transport.send(message);

                System.out.println("Email sent successfully to: " + to);

            } catch (MessagingException e) {
                System.err.println("Failed to send email to " + to + ": " + e.getMessage());
                // For development without real credentials, this is expected
                if (e.getMessage().contains("Username and Password not accepted")) {
                   System.err.println("NOTE: SMTP Authentication failed. Please configure src/util/EmailConfig.java or email_config.properties with valid credentials (e.g. App Password for Gmail).");
                }
            }
        });
    }
}
