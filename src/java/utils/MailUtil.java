package utils;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class MailUtil {

    private static final String EMAIL
            = "acc1phantrampin@gmail.com";

    private static final String APP_PASSWORD
            = "sbtfshgrycdgsnuy";

    public static void sendEmail(
            String to,
            String subject,
            String content
    ) {
        sendEmailWithResult(to, subject, content);
    }

    public static boolean sendEmailWithResult(
            String to,
            String subject,
            String content
    ) {
        try {
            send(to, subject, content);
            System.out.println("MAIL UTIL: gửi thành công tới " + to);
            return true;
        } catch (MessagingException e) {
            System.err.println("MAIL UTIL: gửi thất bại tới " + to);
            e.printStackTrace();
            return false;
        }
    }

    private static void send(String to, String subject, String content)
            throws MessagingException {
        Properties props = new Properties();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(
                props,
                new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                        EMAIL,
                        APP_PASSWORD
                );
            }
        });

        System.out.println("MAIL UTIL: đang gửi tới " + to);
        MimeMessage message = new MimeMessage(session);

        message.setFrom(
                new InternetAddress(EMAIL)
        );

        message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(to)
        );

        message.setSubject(
                subject,
                "UTF-8"
        );

        message.setContent(
                content,
                "text/html; charset=UTF-8"
        );

        Transport.send(message);
    }

    public static void main(String[] args) {

        sendEmail(
                "beocon1234567890@gmail.com",
                "Test Mail",
                "<h1>Hello</h1><p>Mail gửi từ Java thành công!</p>"
        );

        System.out.println("Done");
    }
}
