package bmitracker.model;

import bmitracker.exception.InvalidInputException;

/**
 * A user aged 18 or older. Uses the standard WHO adult BMI categories.
 *
 * OOP concepts: Inheritance (extends Person), Polymorphism (overrides getCategory()).
 */
public class Adult extends Person {

    public static final int MIN_AGE = 18;

    public Adult(int id, String name, int age, String gender) throws InvalidInputException {
        super(id, name, age, gender);
    }

    @Override
    public String getCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi < 25.0) {
            return "Normal";
        } else if (bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    @Override
    public String getType() {
        return "Adult";
    }
}
