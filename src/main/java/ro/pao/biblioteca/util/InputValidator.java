package ro.pao.biblioteca.util;

import ro.pao.biblioteca.exception.InvalidInputException;

public final class InputValidator {
    private InputValidator() {
    }

    public static int parsePositiveInt(String input, String fieldName) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException(fieldName + " nu poate fi gol.");
        }
        try {
            int value = Integer.parseInt(input.trim());
            if (value <= 0) {
                throw new InvalidInputException(fieldName + " trebuie sa fie > 0.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " trebuie sa fie un numar intreg.");
        }
    }

    public static int parseNonNegativeInt(String input, String fieldName) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException(fieldName + " nu poate fi gol.");
        }
        try {
            int value = Integer.parseInt(input.trim());
            if (value < 0) {
                throw new InvalidInputException(fieldName + " trebuie sa fie >= 0.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " trebuie sa fie un numar intreg.");
        }
    }

    public static int parseRating(String input) throws InvalidInputException {
        int rating = parsePositiveInt(input, "Rating");
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Rating trebuie sa fie intre 1 si 5.");
        }
        return rating;
    }

    public static String requireNonBlank(String input, String fieldName) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException(fieldName + " nu poate fi gol.");
        }
        return input.trim();
    }

    public static double parsePositiveDouble(String input, String fieldName) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException(fieldName + " nu poate fi gol.");
        }
        try {
            double value = Double.parseDouble(input.trim());
            if (value <= 0) {
                throw new InvalidInputException(fieldName + " trebuie sa fie > 0.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " trebuie sa fie un numar.");
        }
    }
}
