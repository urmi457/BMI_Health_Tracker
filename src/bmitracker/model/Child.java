package bmitracker.model;

import bmitracker.exception.InvalidInputException;

/**
 * A user aged 2 to 17. Children's healthy BMI is lower than adults' and
 * changes with age, so this class uses age-based cut-off values.
 *
 * NOTE: These cut-offs are a simplified approximation of the WHO/CDC
 * BMI-for-age charts, suitable for a student project - not medical advice.
 *
 * OOP concepts: Inheritance (extends Person), Polymorphism (overrides getCategory()).
 */
public class Child extends Person {

    public static final int MIN_AGE = 2;

    public Child(int id, String name, int age, String gender) throws InvalidInputException {
        super(id, name, age, gender);
    }

    @Override
    public String getCategory(double bmi) {
        double underweight;
        double overweight;
        double obese;

        int age = getAge();
        if (age <= 5) {
            underweight = 14.0; overweight = 17.5; obese = 18.5;
        } else if (age <= 9) {
            underweight = 14.0; overweight = 18.5; obese = 21.0;
        } else if (age <= 13) {
            underweight = 15.0; overweight = 21.5; obese = 25.0;
        } else {
            underweight = 16.5; overweight = 24.0; obese = 28.5;
        }

        if (bmi < underweight) {
            return "Underweight";
        } else if (bmi < overweight) {
            return "Normal";
        } else if (bmi < obese) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    @Override
    public String getType() {
        return "Child";
    }
}
