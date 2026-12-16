package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Reads and validates console input. Every method keeps asking until the input is valid. */
public class InputUtil {

    private static final Scanner sc = new Scanner(System.in);

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid number. Please try again.");
            }
        }
    }

    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int n = readInt(prompt);
            if (n >= min && n <= max) return n;
            System.out.println("  Value must be between " + min + " and " + max + ".");
        }
    }

    public static double readDouble(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                double d = Double.parseDouble(sc.nextLine().trim());
                if (d >= min) return d;
                System.out.println("  Value must be at least " + min + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid amount. Please try again.");
            }
        }
    }

    /** Non-empty text. */
    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("  This field cannot be empty.");
        }
    }

    /** Text that may be left empty (returns "" if the user just presses Enter). */
    public static String readOptional(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    /** Phone number must be exactly 10 digits. */
    public static String readPhone(String prompt) {
        while (true) {
            String s = readString(prompt);
            if (s.matches("\\d{10}")) return s;
            System.out.println("  Phone number must be exactly 10 digits.");
        }
    }

    public static String readGender(String prompt) {
        while (true) {
            String s = readString(prompt).toLowerCase();
            if (s.equals("male") || s.equals("female") || s.equals("other"))
                return s.substring(0, 1).toUpperCase() + s.substring(1);
            System.out.println("  Enter Male, Female or Other.");
        }
    }

    /** Date in yyyy-MM-dd format. */
    public static LocalDate readDate(String prompt) {
        while (true) {
            String s = readString(prompt);
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Use the format yyyy-MM-dd (example 2026-12-25).");
            }
        }
    }

    public static boolean confirm(String prompt) {
        System.out.print(prompt + " (y/n): ");
        return sc.nextLine().trim().equalsIgnoreCase("y");
    }

    public static void pause() {
        System.out.print("\nPress Enter to continue...");
        sc.nextLine();
    }
}
