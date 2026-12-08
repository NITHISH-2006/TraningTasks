package day13.set3.attendance;

import java.time.LocalDate;

/**
 * Immutable record: its components are implicitly final and there are no
 * setters. Once created, the values cannot be changed.
 */
public record AttendanceRecord(String learnerId, String learnerName, String courseCode,
                               LocalDate date, char status) {

    public AttendanceRecord {
        if (status != 'P' && status != 'A') {
            throw new IllegalArgumentException("status must be P or A");
        }
    }

    public boolean present() {
        return status == 'P';
    }
}
