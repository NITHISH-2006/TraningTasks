package day16.set2.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAnalyticsApp {

    private static final String[] WORDS = {"login", "checkout", "search", "cache miss", "db query"};
    private static final Severity[] LEVELS = Severity.values();

    public static void main(String[] args) throws IOException, LogProcessingException {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Path dataDir = base.resolve("data");
        Path outputDir = base.resolve("output");
        Files.createDirectories(dataDir);
        Files.createDirectories(outputDir);
        Path logPath = dataDir.resolve("app.log");

        int generated = generateLog(logPath, 500);

        System.out.println("DAY 16 SET 2 - LOG ANALYTICS PIPELINE");
        System.out.println("Generated " + generated + " log lines -> " + base.relativize(logPath));
        System.out.println();

        List<String> lines;
        try {
            lines = Files.readAllLines(logPath);
        } catch (IOException ex) {
            throw new LogIoException("cannot read log file", ex);
        }

        List<LogEntry> entries = new ArrayList<>();
        Map<String, Integer> failuresByStage = new LinkedHashMap<>();
        List<String> sampleFailures = new ArrayList<>();
        int blankLines = 0;
        int lineNumber = 0;

        for (String raw : lines) {
            lineNumber++;
            if (raw.isBlank()) {
                blankLines++;
                continue;
            }
            try {
                LogEntry entry = parseLine(raw);
                validate(entry);
                entries.add(entry);
            } catch (LogParseException ex) {
                failuresByStage.merge("parse", 1, Integer::sum);
                if (sampleFailures.size() < 5) {
                    sampleFailures.add("line " + lineNumber + " parse  -> " + ex.getMessage());
                }
            } catch (LogValidationException ex) {
                failuresByStage.merge("validate", 1, Integer::sum);
                if (sampleFailures.size() < 5) {
                    sampleFailures.add("line " + lineNumber + " reject -> " + ex.getMessage());
                }
            }
        }

        System.out.println("Pipeline stages: read -> parse -> validate -> store");
        System.out.println("  lines=" + lines.size() + ", blank=" + blankLines
                + ", stored=" + entries.size());
        System.out.println("  failures=" + failuresByStage);
        System.out.println("  sample failures:");
        sampleFailures.forEach(failure -> System.out.println("    " + failure));

        System.out.println();
        System.out.println("ArithmeticException guard (integer division by zero):");
        int totalEntries = 0;
        int errorEntries = 0;
        try {
            int percent = errorEntries * 100 / totalEntries;
            System.out.println("  error rate = " + percent + "%");
        } catch (ArithmeticException ex) {
            System.out.println("  ArithmeticException caught: " + ex.getMessage()
                    + " (empty batch, no entries yet)");
        }
        long errors = entries.stream().filter(e -> e.level() == Severity.ERROR).count();
        double safeRate = entries.isEmpty() ? 0.0 : errors * 100.0 / entries.size();
        System.out.printf(Locale.US, "  safe error rate = %.1f%% (%d/%d)%n", safeRate, errors, entries.size());

        Stats sequential = analyze(entries, false);
        Stats parallel = analyze(entries, true);

        System.out.println();
        System.out.println("Severity counts and average response (streams):");
        System.out.printf(Locale.US, "  %-6s %6s %12s%n", "LEVEL", "COUNT", "AVG MS");
        for (Severity severity : LEVELS) {
            long count = sequential.counts().getOrDefault(severity.name(), 0L);
            double avg = sequential.avgMs().getOrDefault(severity.name(), 0.0);
            System.out.printf(Locale.US, "  %-6s %6d %12.2f%n", severity, count, avg);
        }

        int reps = 200;
        long seqTime = timeAnalysis(entries, false, reps);
        long parTime = timeAnalysis(entries, true, reps);
        System.out.println();
        System.out.println("Sequential vs parallel stream (System.nanoTime, " + reps + " reps):");
        System.out.printf(Locale.US, "  sequential = %.3f ms/run%n", seqTime / (double) reps / 1_000_000);
        System.out.printf(Locale.US, "  parallel   = %.3f ms/run%n", parTime / (double) reps / 1_000_000);
        System.out.println("  (for a small batch the parallel fork/join overhead can dominate)");
        System.out.println("  identical results? " + sequential.equals(parallel));

        System.out.println();
        System.out.println("Retry helper with a throwing Transformer:");
        int[] attempt = {0};
        Transformer<String, String> flaky = input -> {
            attempt[0]++;
            if (attempt[0] < 3) {
                throw new LogProcessingException("transient failure #" + attempt[0]);
            }
            return "processed:" + input;
        };
        try {
            String result = withRetry(flaky, "batch-1", 4);
            System.out.println("  final result = " + result + " after " + attempt[0] + " attempt(s)");
        } catch (Exception ex) {
            System.out.println("  gave up: " + ex.getMessage());
        }
    }

    private static LogEntry parseLine(String raw) throws LogParseException {
        String[] tokens = raw.trim().split("\\s+");
        if (tokens.length < 4) {
            throw new LogParseException("expected at least 4 tokens, found " + tokens.length, null);
        }
        LocalTime time = parseTime(tokens[0]);
        String levelToken = tokens[1];
        String last = tokens[tokens.length - 1];
        int duration;
        try {
            duration = Integer.parseInt(last);
        } catch (NumberFormatException ex) {
            throw new LogParseException("duration not numeric: '" + last + "'", ex);
        }
        StringBuilder message = new StringBuilder();
        for (int i = 2; i < tokens.length - 1; i++) {
            if (i > 2) {
                message.append(' ');
            }
            message.append(tokens[i]);
        }
        Severity level;
        try {
            level = Severity.valueOf(levelToken.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new LogParseException("unknown level '" + levelToken + "'", ex);
        }
        return new LogEntry(level, time, message.toString(), duration);
    }

    private static LocalTime parseTime(String token) throws LogParseException {
        try {
            if (token.contains("T")) {
                return LocalDateTime.parse(token).toLocalTime();
            }
            return LocalTime.parse(token);
        } catch (DateTimeParseException ex) {
            throw new LogParseException("bad timestamp '" + token + "'", ex);
        }
    }

    private static void validate(LogEntry entry) throws LogValidationException {
        if (entry.durationMs() < 0) {
            throw new LogValidationException("negative duration " + entry.durationMs());
        }
        if (entry.message().isBlank()) {
            throw new LogValidationException("empty message");
        }
    }

    private static Stats analyze(List<LogEntry> entries, boolean parallel) {
        Stream<LogEntry> countsStream = parallel ? entries.parallelStream() : entries.stream();
        Map<String, Long> counts = countsStream
                .collect(Collectors.groupingBy(e -> e.level().name(), Collectors.counting()));
        Stream<LogEntry> avgStream = parallel ? entries.parallelStream() : entries.stream();
        Map<String, Double> avgMs = avgStream
                .collect(Collectors.groupingBy(e -> e.level().name(), Collectors.averagingInt(LogEntry::durationMs)));
        return new Stats(counts, avgMs);
    }

    private static long timeAnalysis(List<LogEntry> entries, boolean parallel, int reps) {
        long start = System.nanoTime();
        for (int i = 0; i < reps; i++) {
            analyze(entries, parallel);
        }
        return System.nanoTime() - start;
    }

    private static <T, R> R withRetry(Transformer<T, R> transformer, T input, int attempts) throws Exception {
        Exception last = null;
        for (int i = 1; i <= attempts; i++) {
            try {
                return transformer.apply(input);
            } catch (Exception ex) {
                last = ex;
                System.out.println("  attempt " + i + " failed: " + ex.getMessage());
            }
        }
        throw last;
    }

    private static int generateLog(Path path, int count) throws IOException {
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String level = LEVELS[i % LEVELS.length].name();
            String word = WORDS[i % WORDS.length];
            int duration = 40 + (i * 13) % 900;
            String time = String.format("%02d:%02d:%02d", 8 + (i / 60) % 10, i % 60, (i * 7) % 60);
            String isoTime = String.format("2024-03-15T%02d:%02d:%02d", 8 + (i / 60) % 10, i % 60, (i * 5) % 60);
            String line;
            if (i % 97 == 0) {
                line = "";
            } else if (i % 89 == 0) {
                line = "25:99:00 " + level + " " + word + " " + duration;
            } else if (i % 83 == 0) {
                line = time + " WEIRD " + word + " " + duration;
            } else if (i % 79 == 0) {
                line = time + " " + level;
            } else if (i % 71 == 0) {
                line = time + " " + level + " " + word + " -5";
            } else if (i % 2 == 0) {
                line = isoTime + " " + level + " " + word + " " + duration;
            } else {
                line = time + " " + level + " " + word + " " + duration;
            }
            lines.add(line);
        }
        Files.write(path, lines);
        return count;
    }

    private record Stats(Map<String, Long> counts, Map<String, Double> avgMs) {
    }
}
