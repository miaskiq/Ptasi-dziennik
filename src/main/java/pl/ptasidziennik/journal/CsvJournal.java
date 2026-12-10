package pl.ptasidziennik.journal;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.READ;
import static java.nio.file.StandardOpenOption.WRITE;

public final class CsvJournal {
    private static final List<String> HEADER = List.of("data", "miejsce", "gatunek");
    private static final CSVFormat INPUT = CSVFormat.DEFAULT.builder().setHeader().get();

    private final Path file;

    public CsvJournal(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    public synchronized void append(Observation observation) throws IOException {
        Files.createDirectories(file.getParent());
        try (FileChannel channel = FileChannel.open(file, CREATE, READ, WRITE);
             FileLock lock = channel.lock()) {
            long originalSize = channel.size();
            StringBuilder csv = new StringBuilder();
            if (originalSize > 0 && needsLineBreak(channel, originalSize)) {
                csv.append(CSVFormat.DEFAULT.getRecordSeparator());
            }
            try (CSVPrinter printer = new CSVPrinter(csv, CSVFormat.DEFAULT)) {
                if (originalSize == 0) {
                    printer.printRecord(HEADER);
                }
                printer.printRecord(observation.date(), observation.place(), observation.species());
            }

            ByteBuffer data = UTF_8.encode(csv.toString());
            channel.position(originalSize);
            try {
                while (data.hasRemaining()) {
                    channel.write(data);
                }
                channel.force(true);
            } catch (IOException writeError) {
                try {
                    channel.truncate(originalSize);
                } catch (IOException rollbackError) {
                    writeError.addSuppressed(rollbackError);
                }
                throw writeError;
            }
        }
    }

    public synchronized List<Observation> load() throws IOException {
        String csv;
        try (FileChannel channel = FileChannel.open(file, READ);
             FileLock lock = channel.lock(0, Long.MAX_VALUE, true)) {
            byte[] data = Channels.newInputStream(channel).readAllBytes();
            csv = UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
        } catch (NoSuchFileException missingFile) {
            return List.of();
        }
        if (csv.isEmpty()) {
            return List.of();
        }

        List<Observation> observations = new ArrayList<>();
        try (CSVParser parser = CSVParser.parse(csv, INPUT)) {
            if (!parser.getHeaderNames().equals(HEADER)) {
                throw new IOException("Nieprawidłowy nagłówek pliku dziennika.");
            }
            for (CSVRecord row : parser.getRecords()) {
                if (!row.isConsistent()) {
                    throw new IOException("Nieprawidłowa liczba kolumn we wpisie dziennika.");
                }
                observations.add(new Observation(LocalDate.parse(row.get("data")),
                        row.get("miejsce"), row.get("gatunek")));
            }
        } catch (UncheckedIOException | DateTimeParseException | IllegalArgumentException invalidFormat) {
            throw new IOException("Nieprawidłowy format pliku dziennika.", invalidFormat);
        }
        return observations;
    }

    private boolean needsLineBreak(FileChannel channel, long size) throws IOException {
        ByteBuffer last = ByteBuffer.allocate(1);
        channel.read(last, size - 1);
        byte character = last.get(0);
        return character != '\n' && character != '\r';
    }
}
