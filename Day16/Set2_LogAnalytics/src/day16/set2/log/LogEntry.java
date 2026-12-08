package day16.set2.log;

import java.time.LocalTime;

public record LogEntry(Severity level, LocalTime time, String message, int durationMs) {
}
