package hotelhub.notification;

import hotelhub.model.Email;

public class ConsoleEmailSender implements EmailSender {

    @Override
    public void send(Email to, String subject, String body) {
        System.out.println("[EMAIL] To: " + to + " | Subject: " + subject);
        System.out.println("[EMAIL] " + body);
    }
}