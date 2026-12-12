package bmitracker.exception;

/**
 * Custom checked exception thrown whenever the user enters invalid data
 * (empty name, negative weight, impossible height, etc.).
 *
 * OOP concept: Exception Handling (custom exception class).
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
