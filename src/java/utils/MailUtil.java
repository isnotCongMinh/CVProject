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

        try {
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
             System.out.println("MAIL UTIL: gửi thành công tới " + to);
        } catch (MessagingException e) {
            System.out.println("MAIL UTIL: gửi thất bại tới " + to);
            e.printStackTrace();
        }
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
