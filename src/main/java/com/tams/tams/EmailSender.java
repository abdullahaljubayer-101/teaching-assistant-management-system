package com.tams.tams;

import java.io.File;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class EmailSender {
//    public static void main(String[] args) {
//
//        String message = "Hello World";
//        String path="/Users/abdullahaljubayer/Programming/Java/Project/TAMS/src/main/resources/Images/me.jpg";
//        String subject = "CodersArea : Confirmation";
//        String to = "imjubayer69@gmail.com";
//        String from = "atams1230@gmail.com";
//
//		sendEmail(message, subject, to, from);
//      sendAttach(message, path, subject, to, from);
//    }

    public static void sendAttach(String message, String path, String subject, String to, String from) {

        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port","465");
        properties.put("mail.smtp.ssl.enable","true");
        properties.put("mail.smtp.auth","true");

        Session session=Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(Env.get("MAIL_USERNAME"), Env.get("MAIL_PASSWORD"));
            }
        });

//        session.setDebug(true);

        MimeMessage m = new MimeMessage(session);
        try {
            m.setFrom(from);
            m.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            m.setSubject(subject);

            MimeMultipart mimeMultipart = new MimeMultipart();
            MimeBodyPart textMime = new MimeBodyPart();
            MimeBodyPart fileMime = new MimeBodyPart();

            try {
                textMime.setText(message);
                File file=new File(path);
                fileMime.attachFile(file);
                mimeMultipart.addBodyPart(textMime);
                mimeMultipart.addBodyPart(fileMime);
            } catch (Exception e) {
                e.printStackTrace();
            }
            m.setContent(mimeMultipart);

            Transport.send(m);
        }catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Sent Successfully!");
    }


    public static void sendEmail(String message, String subject, String to, String from) {
        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port","465");
        properties.put("mail.smtp.ssl.enable","true");
        properties.put("mail.smtp.auth","true");

        Session session=Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(Env.get("MAIL_USERNAME"), Env.get("MAIL_PASSWORD"));
            }
        });

//        session.setDebug(true);

        MimeMessage m = new MimeMessage(session);
        try {
            m.setFrom(from);
            m.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            m.setSubject(subject);
            m.setText(message);

            Transport.send(m);

            System.out.println("Sent Successfully!");
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}