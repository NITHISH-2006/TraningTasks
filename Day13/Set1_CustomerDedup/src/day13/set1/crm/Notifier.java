package day13.set1.crm;

public interface Notifier {

    String channel();

    void send(String to, String message);

    default String decorate(String message) {
        return "[" + channel() + "] " + message;
    }

    static Notifier forChannel(String channel) {
        return switch (channel.toUpperCase()) {
            case "EMAIL" -> new EmailNotifier();
            case "SMS" -> new SmsNotifier();
            default -> throw new IllegalArgumentException("Unknown channel: " + channel);
        };
    }
}
