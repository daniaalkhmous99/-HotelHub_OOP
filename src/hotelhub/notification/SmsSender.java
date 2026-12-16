package hotelhub.notification;

public interface SmsSender {
    void send(String phone, String message);
}