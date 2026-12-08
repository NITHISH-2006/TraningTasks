package day14.set3.waitlist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeSet;

public class WaitlistApp {

    public static void main(String[] args) {
        List<Course> courses = List.of(
                new Course("JAV-101", "Java Foundations", 2),
                new OnlineCourse("SQL-201", "MySQL Reporting", 3, "Zoom"),
                new ClassroomCourse("WEB-301", "Web Basics", 2, "Lab-2"));

        List<Registration> registrations = new ArrayList<>(List.of(
                new Registration("Asha", "JAV-101", 88, true, 1),
                new Registration("Rahul", "JAV-101", 92, false, 2),
                new Registration("Neha", "JAV-101", 75, false, 3),
                new Registration("Asha", "JAV-101", 88, true, 4),
                new Registration("Sara", "SQL-201", 95, false, 5),
                new Registration("Imran", "SQL-201", 81, true, 6),
                new Registration("Sara", "SQL-201", 95, false, 7),
                new Registration("Vikram", "WEB-301", 70, false, 8),
                new Registration("Priya", "WEB-301", 99, true, 9),
                new Registration("Neha", "WEB-301", 85, false, 10),
                new Registration("Rohan", "WEB-301", 60, false, 11)));

        System.out.println("DAY 14 SET 3 - COURSE WAITLIST");
        System.out.println("Registrations received: " + registrations.size());

        System.out.println();
        System.out.println("Step 1 - remove duplicate registrations with HashSet:");
        Set<Registration> unique = new HashSet<>(registrations);
        System.out.println("  unique=" + unique.size() + ", duplicates removed="
                + (registrations.size() - unique.size()));

        System.out.println();
        System.out.println("Step 2 - PriorityQueue (seniors first, then earliest registration):");
        Comparator<Registration> promotion = Comparator.comparing(Registration::senior).reversed()
                .thenComparingLong(Registration::sequence);
        PriorityQueue<Registration> waitlist = new PriorityQueue<>(promotion);
        waitlist.addAll(unique);
        int rank = 0;
        while (!waitlist.isEmpty()) {
            rank++;
            System.out.println("  " + String.format("%2d.", rank) + " " + waitlist.poll());
        }

        System.out.println();
        System.out.println("Step 3 - final roster sorted by course, score desc, then name:");
        List<Registration> roster = new ArrayList<>(unique);
        Comparator<Registration> rosterOrder = Comparator.comparing(Registration::courseCode)
                .thenComparing(Registration::score, Comparator.reverseOrder())
                .thenComparing(Registration::learner);
        roster.sort(rosterOrder);
        roster.forEach(registration -> System.out.println("  " + registration));

        System.out.println();
        System.out.println("Natural Comparable order (course, then learner name):");
        List<Registration> natural = new ArrayList<>(unique);
        Collections.sort(natural);
        natural.forEach(registration -> System.out.println("  " + registration));

        System.out.println();
        System.out.println("Step 4 - TreeSet keeps learners ordered by score (desc, then name):");
        Comparator<Registration> byScore = Comparator.comparing(Registration::score).reversed()
                .thenComparing(Registration::learner);
        TreeSet<Registration> byScoreSet = new TreeSet<>(byScore);
        byScoreSet.addAll(unique);
        byScoreSet.forEach(registration -> System.out.println("  " + registration));

        System.out.println();
        System.out.println("Wildcard method over List<? extends Course>:");
        int seats = totalCapacity(courses);
        System.out.println("  total seats across " + courses.size() + " courses = " + seats);

        System.out.println();
        System.out.println("Step 5 - Arrays and Collections utilities:");
        String[] names = roster.stream().map(Registration::learner).distinct().toArray(String[]::new);
        Arrays.sort(names);
        System.out.println("  Arrays.sort        -> " + Arrays.toString(names));
        int idx = Arrays.binarySearch(names, "Priya");
        System.out.println("  Arrays.binarySearch(Priya) -> index " + idx);
        List<String> reversed = new ArrayList<>(Arrays.asList(names));
        Collections.reverse(reversed);
        System.out.println("  Collections.reverse -> " + reversed);
        List<Registration> frozen = Collections.unmodifiableList(roster);
        System.out.println("  Collections.unmodifiableList size -> " + frozen.size());
        try {
            frozen.add(new Registration("Zara", "JAV-101", 50, false, 99));
        } catch (UnsupportedOperationException ex) {
            System.out.println("  adding to unmodifiableList -> UnsupportedOperationException (expected)");
        }
    }

    private static int totalCapacity(List<? extends Course> courses) {
        int total = 0;
        for (Course course : courses) {
            total += course.capacity();
        }
        return total;
    }
}
