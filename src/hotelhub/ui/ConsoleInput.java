package hotelhub.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {

    private final Scanner scanner = new Scanner(System.in);

    public String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // the date format is yyyy-MM-dd, for example 2026-03-10
    public LocalDate readDate(String prompt) {
        while (true) {
            String text = readText(prompt + " (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Example: 2026-03-10");
            }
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
            System.out.println("Please answer y or n.");
        }
    }
}