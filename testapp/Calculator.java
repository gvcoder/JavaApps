import java.util.Scanner;

/**
 * A simple console-based calculator supporting addition and multiplication only.
 */
public class Calculator {

    public static double add(double a, double b) {
        return a + b;
    }

    public static double multiply(double a, double b) {
        return a * b;
    }

    private static String formatNumber(double value) {
        if (value == 0.0) {
            value = 0.0;
        }
        if (Double.isFinite(value) && value == Math.rint(value)
                && Math.abs(value) <= (1L << 53)) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    private static Double readNumber(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println("Please enter a valid finite number.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Simple Console Calculator ===");
            System.out.println("Supported operations: Addition (+) and Multiplication (*)");

            while (true) {
                System.out.println();
                System.out.println("Select an operation:");
                System.out.println("  1) Addition (+)");
                System.out.println("  2) Multiplication (*)");
                System.out.println("  3) Exit");
                System.out.print("Enter your choice (1/2/3 or +/*): ");

                if (!scanner.hasNextLine()) {
                    break;
                }
                String choice = scanner.nextLine().trim().toLowerCase();

                if (choice.equals("3") || choice.equals("exit") || choice.equals("q") || choice.equals("quit")) {
                    System.out.println("Goodbye!");
                    break;
                }

                boolean isAdd = choice.equals("1") || choice.equals("+") || choice.equals("add");
                boolean isMultiply = choice.equals("2") || choice.equals("*") || choice.equals("multiply");

                if (!isAdd && !isMultiply) {
                    System.out.println("Invalid choice. Only addition (+) and multiplication (*) are supported.");
                    continue;
                }

                Double first = readNumber(scanner, "Enter first number: ");
                if (first == null) {
                    break;
                }

                Double second = readNumber(scanner, "Enter second number: ");
                if (second == null) {
                    break;
                }

                if (isAdd) {
                    double result = add(first, second);
                    System.out.println("Result: " + formatNumber(first) + " + " + formatNumber(second)
                            + " = " + formatNumber(result));
                } else {
                    double result = multiply(first, second);
                    System.out.println("Result: " + formatNumber(first) + " * " + formatNumber(second)
                            + " = " + formatNumber(result));
                }
            }
        }
    }
}
