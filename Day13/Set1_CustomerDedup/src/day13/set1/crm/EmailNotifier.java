package day13.set1.crm;

public class EmailNotifier implements Notifier {

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public void send(String to, String message) {
        System.out.println("  email -> " + to + " : " + decorate(message));
    }
}
