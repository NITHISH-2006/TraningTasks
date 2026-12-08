package day13.set3.attendance;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AttendanceReportApp {

    public static void main(String[] args) {
        Course javaCourse = new Course("JAV-101", "Java Foundations");
        Course sqlCourse = new Course("SQL-201", "MySQL Reporting");

        AttendanceParser parser = new AttendanceParser();
        List<String> malformed = new ArrayList<>();

        Map<Course, List<AttendanceRecord>> byCourse = new LinkedHashMap<>();

        var javaResult = parser.parse(javaCourse.code(), List.of(
                "L101|Asha|2024-03-01|P",
                "L102|Rahul|2024-03-01|P",
                "L103|Neha|2024-03-01|A",
                "L101|Asha|2024-03-02|P",
                "L102|Rahul|2024-03-02|A",
                "L102|Rahul|bad-date|P",
                "L104||2024-03-02|P",
                "only-three|fields|here",
                "L105|Vikram|2024-03-02|X"));
        byCourse.put(javaCourse, javaResult.valid());
        malformed.addAll(javaResult.malformed());

        var sqlResult = parser.parse(sqlCourse.code(), List.of(
                "L101|Asha|2024-03-04|P",
                "L103|Neha|2024-03-04|P",
                "L103|Neha|2024-03-05|P",
                "L106|Imran|2024-03-05|A",
                "L9999|BadId|2024-03-05|P"));
        byCourse.put(sqlCourse, sqlResult.valid());
        malformed.addAll(sqlResult.malformed());

        System.out.println("DAY 13 SET 3 - ATTENDANCE REPORT GENERATOR");
        System.out.println();

        for (Map.Entry<Course, List<AttendanceRecord>> entry : byCourse.entrySet()) {
            printCourseReport(entry.getKey(), entry.getValue());
        }

        System.out.println("Malformed lines:");
        for (String line : malformed) {
            System.out.println("  " + line);
        }

        System.out.println();
        System.out.println("Learner used as a HashMap key (same id merges across courses):");
        Map<Learner, Integer> sessionsPresent = new HashMap<>();
        for (List<AttendanceRecord> records : byCourse.values()) {
            for (AttendanceRecord record : records) {
                Learner key = new Learner(record.learnerId(), record.learnerName());
                sessionsPresent.merge(key, record.present() ? 1 : 0, Integer::sum);
            }
        }
        sessionsPresent.forEach((learner, present) ->
                System.out.println("  " + learner + " -> present in " + present + " session(s)"));

        System.out.println();
        System.out.println("Immutable AttendanceRecord:");
        AttendanceRecord sample = new AttendanceRecord("L101", "Asha", "JAV-101",
                LocalDate.parse("2024-03-01"), 'P');
        System.out.println("  " + sample + "  (only accessors, no setters)");
        List<AttendanceRecord> source = new ArrayList<>(byCourse.get(javaCourse));
        List<AttendanceRecord> snapshot = List.copyOf(source);
        int before = snapshot.size();
        source.clear();
        System.out.println("  defensive-copy list stays " + before
                + " rows after the source was cleared (now " + snapshot.size() + ").");

        System.out.println();
        System.out.println("String vs StringBuilder vs StringBuffer:");
        System.out.println("  String        : immutable, every change creates a new object.");
        System.out.println("  StringBuilder : mutable, NOT synchronised -> fast, single-thread only.");
        System.out.println("  StringBuffer  : mutable, synchronised -> safe to share across threads.");
        System.out.println("  append synchronised? StringBuilder=" + isAppendSynchronised(StringBuilder.class)
                + ", StringBuffer=" + isAppendSynchronised(StringBuffer.class));
    }

    private static void printCourseReport(Course course, List<AttendanceRecord> records) {
        System.out.println("COURSE: " + course.code() + " - " + course.title());
        String header = String.format(Locale.US, "%-8s %-20s %7s %8s %8s",
                "LEARNER", "NAME", "CLASSES", "PRESENT", "ATTEND%");
        System.out.println(header);
        System.out.println("-".repeat(header.length()));

        Map<String, String> learners = new LinkedHashMap<>();
        for (AttendanceRecord record : records) {
            learners.putIfAbsent(record.learnerId(), record.learnerName());
        }

        for (Map.Entry<String, String> learner : learners.entrySet()) {
            long total = records.stream().filter(r -> r.learnerId().equals(learner.getKey())).count();
            long present = records.stream()
                    .filter(r -> r.learnerId().equals(learner.getKey()) && r.present()).count();
            double percentage = total == 0 ? 0 : present * 100.0 / total;
            String name = learner.getValue().strip();
            if (name.length() > 18) {
                name = name.substring(0, 18);
            }
            System.out.printf(Locale.US, "%-8s %-20s %7d %8d %7.1f%%%n",
                    learner.getKey(), name, total, present, percentage);
        }
        System.out.println("  Learners: " + String.join(", ", learners.keySet()));
        System.out.println();
    }

    private static boolean isAppendSynchronised(Class<?> type) {
        try {
            return Modifier.isSynchronized(type.getMethod("append", String.class).getModifiers());
        } catch (NoSuchMethodException ex) {
            return false;
        }
    }
}
