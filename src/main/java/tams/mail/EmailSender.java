package tams.mail;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import tams.Env;

// Sends emails through Gmail, with the account in the .env file.
public class EmailSender {

    private static final String USERNAME = Env.get("MAIL_USERNAME", null);
    private static final String PASSWORD = Env.get("MAIL_PASSWORD", null);

    // The sample accounts use example.com, which has no real inbox.
    public static boolean canSendTo(String address) {
        return USERNAME != null && PASSWORD != null && !address.endsWith("@example.com");
    }

    public static void send(Email email) throws MessagingException {
        Properties settings = new Properties();
        settings.put("mail.smtp.host", "smtp.gmail.com");
        settings.put("mail.smtp.port", "465");
        settings.put("mail.smtp.ssl.enable", "true");
        settings.put("mail.smtp.auth", "true");

        Session session = Session.getInstance(settings, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(USERNAME));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(email.to()));
        message.setSubject(email.subject());
        message.setText(email.text());

        Transport.send(message);
    }
}
