package hotelhub.notification;

import hotelhub.model.Email;

public interface EmailSender {
    void send(Email to, String subject, String body);
}