package util;

import java.util.Scanner;

/** Reads typed values from the console; bad input becomes an IllegalArgumentException. */
public class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    public String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        String text = readText(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid whole number.");
        }
    }

    public double readDouble(String prompt) {
        String text = readText(prompt);
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid number.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readText(prompt + " (y/n): ");
            if (text.equalsIgnoreCase("y")) {
                return true;
            }
            if (text.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }

    /** Keeps asking until the user picks 1 or 2. */
    public boolean isFirstChosen(String title, String first, String second) {
        System.out.println(title + "\n1. " + first + "\n2. " + second);
        while (true) {
            String text = readText("Choose (1-2): ");
            if (text.equals("1") || text.equals("2")) {
                return text.equals("1");
            }
            System.out.println("Please enter 1 or 2.");
        }
    }
}
