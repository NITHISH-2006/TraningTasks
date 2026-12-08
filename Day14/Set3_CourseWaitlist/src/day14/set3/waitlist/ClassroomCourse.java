package day14.set3.waitlist;

public class ClassroomCourse extends Course {

    private final String room;

    public ClassroomCourse(String code, String title, int capacity, String room) {
        super(code, title, capacity);
        this.room = room;
    }

    public String room() {
        return room;
    }
}
