package day13.set3.attendance;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceParser {

    public record ParseResult(List<AttendanceRecord> valid, List<String> malformed) {
    }

    public ParseResult parse(String courseCode, List<String> lines) {
        List<AttendanceRecord> valid = new ArrayList<>();
        List<String> malformed = new ArrayList<>();

        for (String raw : lines) {
            String[] parts = raw.split("\\|", -1);
            if (parts.length != 4) {
                malformed.add(raw + "  -> expected 4 fields, found " + parts.length);
                continue;
            }

            String id = parts[0].strip();
            String name = parts[1].strip();
            String dateText = parts[2].strip();
            String statusText = parts[3].strip();

            if (!id.matches("L\\d{3}")) {
                malformed.add(raw + "  -> bad learner id '" + id + "'");
                continue;
            }
            if (name.isEmpty()) {
                malformed.add(raw + "  -> blank learner name");
                continue;
            }
            LocalDate date;
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException ex) {
                malformed.add(raw + "  -> bad date '" + dateText + "'");
                continue;
            }
            if (!statusText.equals("P") && !statusText.equals("A")) {
                malformed.add(raw + "  -> bad status '" + statusText + "'");
                continue;
            }

            valid.add(new AttendanceRecord(id, name, courseCode, date, statusText.charAt(0)));
        }
        return new ParseResult(valid, malformed);
    }
}
