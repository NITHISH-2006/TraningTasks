package day14.set3.waitlist;

import java.util.Objects;

public class Registration implements Comparable<Registration> {

    private final String learner;
    private final String courseCode;
    private final int score;
    private final boolean senior;
    private final long sequence;

    public Registration(String learner, String courseCode, int score, boolean senior, long sequence) {
        this.learner = learner;
        this.courseCode = courseCode;
        this.score = score;
        this.senior = senior;
        this.sequence = sequence;
    }

    public String learner() {
        return learner;
    }

    public String courseCode() {
        return courseCode;
    }

    public int score() {
        return score;
    }

    public boolean senior() {
        return senior;
    }

    public long sequence() {
        return sequence;
    }

    @Override
    public int compareTo(Registration other) {
        int byCourse = courseCode.compareTo(other.courseCode);
        if (byCourse != 0) {
            return byCourse;
        }
        return learner.compareTo(other.learner);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Registration registration
                && learner.equals(registration.learner)
                && courseCode.equals(registration.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(learner, courseCode);
    }

    @Override
    public String toString() {
        return String.format("%-7s %-8s score=%3d senior=%-5s seq=%d",
                learner, courseCode, score, senior, sequence);
    }
}
