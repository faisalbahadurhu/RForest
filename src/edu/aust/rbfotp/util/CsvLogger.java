package edu.aust.rbfotp.util;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Simple CSV logger for RF predictor logs.
 */
public class CsvLogger implements Closeable {
    private final BufferedWriter writer;

    public CsvLogger(Path path, String header) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        writer = Files.newBufferedWriter(path,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
        writer.write(header);
        writer.newLine();
        writer.flush();
    }

    public synchronized void writeRow(String row) {
        try {
            writer.write(row);
            writer.newLine();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write CSV row", e);
        }
    }

    @Override
    public synchronized void close() throws IOException {
        writer.flush();
        writer.close();
    }
}
