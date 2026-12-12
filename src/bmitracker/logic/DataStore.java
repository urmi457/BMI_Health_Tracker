package bmitracker.logic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import bmitracker.exception.InvalidInputException;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Keeps all profiles and records in memory and saves every change to file.
 * The GUI talks only to this class, so the GUI and the logic stay separate.
 */
public class DataStore {

    private final FileManager fileManager;
    private final List<Person> people;
    private final List<BMIRecord> records;

    public DataStore(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        this.people = fileManager.loadProfiles();
        this.records = fileManager.loadRecords();
    }

    public List<Person> getPeople() {
        return new ArrayList<>(people);
    }

    public List<BMIRecord> getRecords() {
        return new ArrayList<>(records);
    }

    public Person findPerson(int id) {
        for (Person p : people) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // ---------------- profiles ----------------

    public Person addPerson(String name, int age, String gender) throws InvalidInputException, IOException {
        int nextId = 1;
        for (Person p : people) {
            nextId = Math.max(nextId, p.getId() + 1);
        }
        Person person = Person.create(nextId, name, age, gender);
        people.add(person);
        fileManager.saveProfiles(people);
        return person;
    }

    /**
     * Updates a profile. If the new age moves the person between Child and Adult,
     * a new object of the right class replaces the old one, and old record
     * categories are recalculated with the new rules.
     */
    public void updatePerson(int id, String name, int age, String gender) throws InvalidInputException, IOException {
        Person old = findPerson(id);
        if (old == null) {
            throw new InvalidInputException("Profile not found.");
        }
        Person updated = Person.create(id, name, age, gender);
        people.set(people.indexOf(old), updated);
        for (BMIRecord r : records) {
            if (r.getPersonId() == id) {
                r.setCategory(updated.getCategory(r.getBmi()));
            }
        }
        fileManager.saveProfiles(people);
        fileManager.saveRecords(records);
    }

    /** Deletes a profile together with all of its BMI records. */
    public void deletePerson(int id) throws IOException {
        Person p = findPerson(id);
        if (p == null) {
            return;
        }
        people.remove(p);
        Iterator<BMIRecord> it = records.iterator();
        while (it.hasNext()) {
            if (it.next().getPersonId() == id) {
                it.remove();
            }
        }
        fileManager.saveProfiles(people);
        fileManager.saveRecords(records);
    }

    // ---------------- records ----------------

    public BMIRecord addRecord(Person person, double weightKg, double heightCm)
            throws InvalidInputException, IOException {
        int nextId = 1;
        for (BMIRecord r : records) {
            nextId = Math.max(nextId, r.getRecordId() + 1);
        }
        BMIRecord record = BMICalculator.createRecord(nextId, person, weightKg, heightCm);
        records.add(record);
        fileManager.saveRecords(records);
        return record;
    }

    public void deleteRecord(int recordId) throws IOException {
        Iterator<BMIRecord> it = records.iterator();
        while (it.hasNext()) {
            if (it.next().getRecordId() == recordId) {
                it.remove();
            }
        }
        fileManager.saveRecords(records);
    }
}
