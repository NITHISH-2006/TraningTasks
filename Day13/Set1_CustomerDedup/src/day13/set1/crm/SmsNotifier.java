package day13.set1.crm;

public class SmsNotifier implements Notifier {

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public void send(String to, String message) {
        System.out.println("  sms   -> " + StringUtils.maskPhone(to) + " : " + decorate(message));
    }
}
