package day14.set3.waitlist;

public class OnlineCourse extends Course {

    private final String platform;

    public OnlineCourse(String code, String title, int capacity, String platform) {
        super(code, title, capacity);
        this.platform = platform;
    }

    public String platform() {
        return platform;
    }
}
