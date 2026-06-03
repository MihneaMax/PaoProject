package ro.pao.biblioteca.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AuditService {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final Path AUDIT_FILE = Path.of("audit.csv");

    private static AuditService instance;

    private AuditService() {
        ensureHeader();
    }

    public static synchronized AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    private void ensureHeader() {
        try {
            if (!Files.exists(AUDIT_FILE)) {
                Files.writeString(AUDIT_FILE, "nume_actiune,timestamp\n");
            }
        } catch (IOException e) {
            System.err.println("Nu s-a putut crea fisierul de audit: " + e.getMessage());
        }
    }

    public void log(String actionName) {
        String line = actionName + "," + LocalDateTime.now().format(ISO) + System.lineSeparator();
        try (BufferedWriter writer = Files.newBufferedWriter(AUDIT_FILE, StandardOpenOption.APPEND)) {
            writer.write(line);
        } catch (IOException e) {
            System.err.println("Eroare la scriere audit: " + e.getMessage());
        }
    }
}
