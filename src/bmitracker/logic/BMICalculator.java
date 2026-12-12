package bmitracker.logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import bmitracker.exception.InvalidInputException;
import bmitracker.model.BMIRecord;
import bmitracker.model.Person;

/**
 * Helper class that does unit conversion, creates BMI records,
 * compares progress and gives health tips.
 *
 * The actual BMI formula and category rules live in Person / Adult / Child,
 * so this class works with ANY kind of Person through polymorphism.
 */
public class BMICalculator {

    private static final double KG_PER_LB = 0.45359237;
    private static final double CM_PER_INCH = 2.54;

    // ---------------- unit conversion ----------------

    public static double poundsToKg(double lb) throws InvalidInputException {
        if (lb <= 0) {
            throw new InvalidInputException("Weight must be greater than 0.");
        }
        return lb * KG_PER_LB;
    }

    public static double feetInchesToCm(double feet, double inches) throws InvalidInputException {
        if (feet < 0 || inches < 0 || inches >= 12) {
            throw new InvalidInputException("Feet must be 0 or more, inches must be between 0 and 11.");
        }
        double totalInches = feet * 12 + inches;
        if (totalInches <= 0) {
            throw new InvalidInputException("Height must be greater than 0.");
        }
        return totalInches * CM_PER_INCH;
    }

    // ---------------- calculation ----------------

    /**
     * Calculates BMI for the given person and returns a new record (not yet saved).
     * Polymorphism: person.getCategory() runs Adult's or Child's version automatically.
     */
    public static BMIRecord createRecord(int recordId, Person person,
                                         double weightKg, double heightCm) throws InvalidInputException {
        if (person == null) {
            throw new InvalidInputException("Please select a profile first.");
        }
        double bmi = person.calculate(weightKg, heightCm);
        String category = person.getCategory(bmi);
        return new BMIRecord(recordId, person.getId(), LocalDate.now(),
                Math.round(weightKg * 100.0) / 100.0,
                Math.round(heightCm * 100.0) / 100.0,
                bmi, category);
    }

    // ---------------- progress ----------------

    /** Returns the person's records sorted oldest -> newest. */
    public static List<BMIRecord> historyOf(int personId, List<BMIRecord> all) {
        List<BMIRecord> list = new ArrayList<>();
        for (BMIRecord r : all) {
            if (r.getPersonId() == personId) {
                list.add(r);
            }
        }
        list.sort(Comparator.comparing(BMIRecord::getDate).thenComparingInt(BMIRecord::getRecordId));
        return list;
    }

    /**
     * Compares the latest BMI with the previous one.
     * "Improving" means moving closer to the healthy range.
     */
    public static String compareProgress(BMIRecord previous, BMIRecord latest, Person person) {
        if (latest == null) {
            return "No records yet. Calculate your BMI to start tracking.";
        }
        if (previous == null) {
            return "Only one record so far. Calculate again later to see your progress.";
        }
        double diff = Math.round((latest.getBmi() - previous.getBmi()) * 100.0) / 100.0;
        String change = diff > 0 ? "increased by " + diff
                : diff < 0 ? "decreased by " + Math.abs(diff)
                : "did not change";

        double prevDistance = distanceFromNormal(previous.getBmi(), person);
        double lastDistance = distanceFromNormal(latest.getBmi(), person);

        String verdict;
        if (lastDistance < prevDistance) {
            verdict = "Your health is IMPROVING - you are moving towards the healthy range.";
        } else if (lastDistance > prevDistance) {
            verdict = "Your health is getting WORSE - you are moving away from the healthy range.";
        } else if (lastDistance == 0) {
            verdict = "Great - you are staying in the healthy range.";
        } else {
            verdict = "No change - you are still outside the healthy range.";
        }
        return "Your BMI " + change + " (from " + previous.getBmi() + " to " + latest.getBmi() + ").\n" + verdict;
    }

    /** 0 if BMI is "Normal" for this person, otherwise how far away it is. */
    private static double distanceFromNormal(double bmi, Person person) {
        if ("Normal".equals(person.getCategory(bmi))) {
            return 0;
        }
        // search the nearest BMI value that counts as "Normal"
        for (double step = 0.05; step < 60; step += 0.05) {
            if ("Normal".equals(person.getCategory(bmi - step))
                    || "Normal".equals(person.getCategory(bmi + step))) {
                return step;
            }
        }
        return 60;
    }

    // ---------------- health tips ----------------

    public static String getHealthTips(String category) {
        if (category == null) {
            return "";
        }
        switch (category) {
            case "Underweight":
                return "- Eat regular meals with more protein (eggs, fish, lentils, milk).\n"
                     + "- Add healthy snacks such as nuts, bananas and yoghurt.\n"
                     + "- Do light strength exercise to build muscle.\n"
                     + "- Consult a doctor if weight keeps dropping.";
            case "Normal":
                return "- Well done! Keep a balanced diet with fruit and vegetables.\n"
                     + "- Stay active for at least 30 minutes a day.\n"
                     + "- Drink enough water and sleep 7-8 hours.\n"
                     + "- Check your BMI regularly to stay on track.";
            case "Overweight":
                return "- Reduce sugary drinks, fried food and fast food.\n"
                     + "- Walk, cycle or exercise for 30-45 minutes most days.\n"
                     + "- Control portion sizes and eat more vegetables.\n"
                     + "- Avoid late-night snacking.";
            case "Obese":
                return "- Talk to a doctor or nutritionist for a safe plan.\n"
                     + "- Start with gentle exercise like daily walking.\n"
                     + "- Replace processed food with home-cooked meals.\n"
                     + "- Set small, realistic weight-loss goals.";
            default:
                return "";
        }
    }
}
