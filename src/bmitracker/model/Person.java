package bmitracker.model;

import bmitracker.exception.InvalidInputException;
import bmitracker.logic.HealthCalculator;

/**
 * Base class for every user profile.
 *
 * OOP concepts:
 *  - Classes and Objects
 *  - Encapsulation (private fields + validated setters)
 *  - Inheritance (Adult and Child extend this class)
 *  - Abstraction (abstract class implementing the HealthCalculator interface)
 *  - Polymorphism (getCategory() is abstract and overridden in subclasses)
 */
public abstract class Person implements HealthCalculator {

    public static final String[] GENDERS = {"Male", "Female", "Other"};

    private int id;
    private String name;
    private int age;
    private String gender;

    protected Person(int id, String name, int age, String gender) throws InvalidInputException {
        setId(id);
        setName(name);
        setAge(age);
        setGender(gender);
    }

    /**
     * Factory method: decides automatically whether the person is an Adult or a Child.
     */
    public static Person create(int id, String name, int age, String gender) throws InvalidInputException {
        if (age < Child.MIN_AGE || age > 120) {
            throw new InvalidInputException("Age must be between " + Child.MIN_AGE + " and 120.");
        }
        if (age < Adult.MIN_AGE) {
            return new Child(id, name, age, gender);
        }
        return new Adult(id, name, age, gender);
    }

    // ---------- common behaviour (inherited by Adult and Child) ----------

    @Override
    public double calculate(double weightKg, double heightCm) throws InvalidInputException {
        if (weightKg < 2 || weightKg > 500) {
            throw new InvalidInputException("Weight must be between 2 kg and 500 kg.");
        }
        if (heightCm < 40 || heightCm > 272) {
            throw new InvalidInputException("Height must be between 40 cm and 272 cm.");
        }
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);
        return Math.round(bmi * 100.0) / 100.0; // 2 decimal places
    }

    /** Each subclass uses its own category rules. */
    @Override
    public abstract String getCategory(double bmi);

    /** "Adult" or "Child" - overridden in subclasses. */
    public abstract String getType();

    // ---------- getters and setters with validation ----------

    public int getId() {
        return id;
    }

    public void setId(int id) throws InvalidInputException {
        if (id <= 0) {
            throw new InvalidInputException("ID must be a positive number.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        String clean = name.trim();
        if (clean.length() > 50) {
            throw new InvalidInputException("Name must be 50 characters or fewer.");
        }
        if (clean.contains(",")) {
            throw new InvalidInputException("Name cannot contain a comma.");
        }
        this.name = clean;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidInputException {
        if (age < Child.MIN_AGE || age > 120) {
            throw new InvalidInputException("Age must be between " + Child.MIN_AGE + " and 120.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) throws InvalidInputException {
        for (String g : GENDERS) {
            if (g.equalsIgnoreCase(gender)) {
                this.gender = g;
                return;
            }
        }
        throw new InvalidInputException("Gender must be Male, Female or Other.");
    }

    /** Converts the object into one CSV line for saving. */
    public String toCsv() {
        return id + "," + name + "," + age + "," + gender;
    }

    /** Used by the profile drop-down lists. */
    @Override
    public String toString() {
        return name + " (" + getType() + ", " + age + ")";
    }
}
