package org.example.token;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailSender {
    public void sendEmail(String toAddress, String token) {
        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("GMAIL_USERNAME");
        String appPassword = dotenv.get("GMAIL_APP_PASSWORD");;

        // Development mode: If credentials are missing, print the email content to the console instead of sending an actual email
        if (username == null || username.isEmpty() || appPassword == null || appPassword.isEmpty()) {
            System.out.println("\n--- [DEV MODE: EMAIL SIMULATION] ---");
            System.out.println("To: " + toAddress);
            System.out.println("Subject: Your Password Reset Code");
            System.out.println("Body: Your one-time password reset code is: " + token);
            System.out.println("------------------------------------\n");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        try {
            // 1. Construct the message
            Message message = new MimeMessage(session);

            // Who is it from? (Must match the authenticated email)
            message.setFrom(new InternetAddress("your.email@gmail.com"));

            // Who is it going to?
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(toAddress) // toAddress is the user's email
            );

            // What is the subject?
            message.setSubject("Your Password Reset Code");

            // What is the text inside?
            message.setText("Hello,\n\nYour one-time password reset code is: " + token +
                    "\n\nThis code will expire in 10 minutes.");

            // 2. TRANSPORT THE MESSAGE (Sending it)
            System.out.println("Attempting to send email...");
            Transport.send(message);
            System.out.println("Email sent successfully!");

        } catch (MessagingException e) {
            System.out.println("Failed to send email.");
            e.printStackTrace();
            throw new RuntimeException("Failed to send the password reset email.", e);
        }
    }
}
