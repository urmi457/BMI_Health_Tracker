package bmitracker.logic;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bmitracker.exception.InvalidInputException;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Saves and loads profiles and BMI records as CSV text files,
 * so the data stays after the program is closed.
 *
 * Files are created in a "data" folder next to where the program runs:
 *   data/profiles.csv  ->  id,name,age,gender
 *   data/records.csv   ->  recordId,personId,date,weightKg,heightCm,bmi,category
 */
public class FileManager {

    private static final String PROFILE_HEADER = "id,name,age,gender";
    private static final String RECORD_HEADER = "recordId,personId,date,weightKg,heightCm,bmi,category";

    private final File profileFile;
    private final File recordFile;

    public FileManager(String folder) {
        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        profileFile = new File(dir, "profiles.csv");
        recordFile = new File(dir, "records.csv");
    }

    // ---------------- profiles ----------------

    public List<Person> loadProfiles() throws IOException {
        List<Person> list = new ArrayList<>();
        for (String line : readLines(profileFile)) {
            try {
                String[] p = line.split(",");
                if (p.length != 4) {
                    throw new InvalidInputException("Bad profile line");
                }
                list.add(Person.create(Integer.parseInt(p[0].trim()), p[1],
                        Integer.parseInt(p[2].trim()), p[3].trim()));
            } catch (InvalidInputException | NumberFormatException e) {
                System.err.println("Skipping invalid profile line: " + line);
            }
        }
        return list;
    }

    public void saveProfiles(List<Person> people) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Person p : people) {
            lines.add(p.toCsv());
        }
        writeLines(profileFile, PROFILE_HEADER, lines);
    }

    // ---------------- records ----------------

    public List<BMIRecord> loadRecords() throws IOException {
        List<BMIRecord> list = new ArrayList<>();
        for (String line : readLines(recordFile)) {
            try {
                list.add(BMIRecord.fromCsv(line));
            } catch (InvalidInputException e) {
                System.err.println(e.getMessage());
            }
        }
        return list;
    }

    public void saveRecords(List<BMIRecord> records) throws IOException {
        List<String> lines = new ArrayList<>();
        for (BMIRecord r : records) {
            lines.add(r.toCsv());
        }
        writeLines(recordFile, RECORD_HEADER, lines);
    }

    // ---------------- helpers ----------------

    /** Reads all non-empty lines except the header. Missing file = empty list. */
    private List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {          // skip header row
                    first = false;
                    continue;
                }
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    private void writeLines(File file, String header, List<String> lines) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(header);
            writer.newLine();
            for (String l : lines) {
                writer.write(l);
                writer.newLine();
            }
        }
    }
}
