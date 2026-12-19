package com.example.mobileappdevelopment;

import android.os.AsyncTask;
import android.util.Log;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender {

    private static final String TAG = "EmailSender";

    // ⚠️ IMPORTANT: Replace these with your email and app password
    private static final String EMAIL = "your-email@gmail.com";        // Your Gmail
    private static final String PASSWORD = "your-app-password";        // App Password (NOT your regular password)

    // SMTP server configuration (Gmail)
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    public interface EmailCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public static void sendEmail(final String toEmail, final String subject, final String body,
                                 final EmailCallback callback) {
        new AsyncTask<Void, Void, Boolean>() {
            String errorMessage = "";

            @Override
            protected Boolean doInBackground(Void... voids) {
                try {
                    Properties props = new Properties();
                    props.put("mail.smtp.host", SMTP_HOST);
                    props.put("mail.smtp.port", SMTP_PORT);
                    props.put("mail.smtp.auth", "true");
                    props.put("mail.smtp.starttls.enable", "true");
                    props.put("mail.smtp.ssl.trust", SMTP_HOST);

                    Session session = Session.getInstance(props, new Authenticator() {
                        @Override
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(EMAIL, PASSWORD);
                        }
                    });

                    Message message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(EMAIL));
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                    message.setSubject(subject);
                    message.setText(body);

                    Transport.send(message);
                    Log.d(TAG, "Email sent successfully to: " + toEmail);
                    return true;

                } catch (MessagingException e) {
                    e.printStackTrace();
                    errorMessage = e.getMessage();
                    Log.e(TAG, "Failed to send email: " + errorMessage);
                    return false;
                }
            }

            @Override
            protected void onPostExecute(Boolean success) {
                if (callback != null) {
                    if (success) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(errorMessage);
                    }
                }
            }
        }.execute();
    }
}