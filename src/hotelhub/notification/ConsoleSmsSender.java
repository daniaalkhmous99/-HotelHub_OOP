package hotelhub.notification;

public class ConsoleSmsSender implements SmsSender {

    @Override
    public void send(String phone, String message) {
        System.out.println("[SMS] To: " + phone + " | " + message);
    }
}