package day14.set3.waitlist;

public class Course {

    private final String code;
    private final String title;
    private final int capacity;

    public Course(String code, String title, int capacity) {
        this.code = code;
        this.title = title;
        this.capacity = capacity;
    }

    public String code() {
        return code;
    }

    public String title() {
        return title;
    }

    public int capacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return code + " " + title + " (seats " + capacity + ")";
    }
}
