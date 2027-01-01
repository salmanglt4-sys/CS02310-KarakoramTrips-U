package pk.karakoram.trips.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Input checks and formatting. Plain Java, so the unit tests can run without a phone. */
public class Validator {

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");
    }

    /** Firebase needs at least 6 characters. */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /** Phone is optional: empty, or 10 to 13 digits with an optional +. */
    public static boolean isValidPhone(String phone) {
        return phone.isEmpty() || phone.matches("\\+?[0-9]{10,13}");
    }

    /** Returns the number, or -1 when the text is not a number from 0 to 100,000,000. */
    public static double parseBudget(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            return value >= 0 && value <= 100_000_000 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Returns the number, or -1 when the text is not a whole number from 1 to 50. */
    public static int parseTravellers(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 1 && value <= 50 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** True when both dates are real and the end is the same day as the start, or later. */
    public static boolean isValidRange(String start, String end) {
        try {
            return !LocalDate.parse(end).isBefore(LocalDate.parse(start));
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    /** 2027-01-05 becomes 5 Jan 2027. */
    public static String displayDate(String date) {
        try {
            return LocalDate.parse(date).format(DISPLAY);
        } catch (DateTimeParseException | NullPointerException e) {
            return "";
        }
    }

    public static String displayBudget(double budget) {
        return String.format(Locale.ENGLISH, "PKR %,.0f", budget);
    }
}
