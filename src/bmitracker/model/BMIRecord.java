package bmitracker.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import bmitracker.exception.InvalidInputException;

/**
 * One saved BMI calculation for one person on one date.
 *
 * OOP concepts: Classes and Objects, Encapsulation.
 */
public class BMIRecord {

    private int recordId;
    private int personId;
    private LocalDate date;
    private double weightKg;
    private double heightCm;
    private double bmi;
    private String category;

    public BMIRecord(int recordId, int personId, LocalDate date,
                     double weightKg, double heightCm, double bmi, String category) {
        this.recordId = recordId;
        this.personId = personId;
        this.date = date;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.bmi = bmi;
        this.category = category;
    }

    public int getRecordId() { return recordId; }
    public int getPersonId() { return personId; }
    public LocalDate getDate() { return date; }
    public double getWeightKg() { return weightKg; }
    public double getHeightCm() { return heightCm; }
    public double getBmi() { return bmi; }
    public String getCategory() { return category; }

    public void setCategory(String category) {
        this.category = category;
    }

    public String toCsv() {
        return recordId + "," + personId + "," + date + ","
                + String.format(java.util.Locale.US, "%.2f,%.2f,%.2f", weightKg, heightCm, bmi)
                + "," + category;
    }

    public static BMIRecord fromCsv(String line) throws InvalidInputException {
        String[] p = line.split(",");
        if (p.length != 7) {
            throw new InvalidInputException("Bad record line: " + line);
        }
        try {
            return new BMIRecord(
                    Integer.parseInt(p[0].trim()),
                    Integer.parseInt(p[1].trim()),
                    LocalDate.parse(p[2].trim()),
                    Double.parseDouble(p[3].trim()),
                    Double.parseDouble(p[4].trim()),
                    Double.parseDouble(p[5].trim()),
                    p[6].trim());
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new InvalidInputException("Bad record line: " + line);
        }
    }
}
