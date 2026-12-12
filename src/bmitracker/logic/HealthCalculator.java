package bmitracker.logic;

import bmitracker.exception.InvalidInputException;

/**
 * Defines what every "health calculator" must be able to do,
 * without saying HOW it is done.
 *
 * OOP concept: Abstraction (interface).
 */
public interface HealthCalculator {

    /**
     * Calculates BMI from weight in kilograms and height in centimetres.
     */
    double calculate(double weightKg, double heightCm) throws InvalidInputException;

    /**
     * Returns the BMI category: Underweight, Normal, Overweight or Obese.
     */
    String getCategory(double bmi);
}
