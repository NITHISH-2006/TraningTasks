package day16.set1.payment;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LineSource implements AutoCloseable {

    private final BufferedReader reader;

    public LineSource(Path path) throws IOException {
        this.reader = Files.newBufferedReader(path);
    }

    public List<String> readAll() throws IOException {
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isBlank()) {
                lines.add(line);
            }
        }
        return lines;
    }

    @Override
    public void close() throws IOException {
        System.out.println("  [close] LineSource (BufferedReader) closed second");
        reader.close();
    }
}
