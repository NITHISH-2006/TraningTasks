package day16.set1.payment;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AuditWriter implements AutoCloseable {

    private final BufferedWriter writer;

    public AuditWriter(Path path) throws IOException {
        this.writer = Files.newBufferedWriter(path);
    }

    public void log(String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        System.out.println("  [close] AuditWriter closed first (declared last in try-with-resources)");
        writer.close();
    }
}
