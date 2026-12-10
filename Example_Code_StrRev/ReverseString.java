import java.util.Scanner;

/**
 * Reverses a given input string and prints the total number of characters in the input.
 */
public class ReverseString {

    public static final String DEFAULT_INPUT = "I am a good boy";

    /**
     * Reverses the given string while preserving Unicode surrogate pairs.
     *
     * @param input the string to reverse
     * @return the reversed string, or {@code null} if {@code input} is {@code null}
     */
    public static String reverseString(String input) {
        if (input == null) {
            return null;
        }
        return new StringBuilder(input).reverse().toString();
    }

    /**
     * Counts the number of characters (Unicode code points) in the given string.
     *
     * @param input the input string
     * @return the character count, or {@code 0} if {@code input} is {@code null}
     */
    public static int countCharacters(String input) {
        if (input == null) {
            return 0;
        }
        return input.codePointCount(0, input.length());
    }

    public static void main(String[] args) {
        String input;

        if (args.length > 0) {
            input = String.join(" ", args);
        } else if (System.console() != null) {
            System.out.print("Enter a string (press Enter for default \"" + DEFAULT_INPUT + "\"): ");
            String line = System.console().readLine();
            input = (line == null || line.isEmpty()) ? DEFAULT_INPUT : line;
        } else {
            try (Scanner scanner = new Scanner(System.in)) {
                if (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    input = line.isEmpty() ? DEFAULT_INPUT : line;
                } else {
                    input = DEFAULT_INPUT;
                }
            }
        }

        String reversed = reverseString(input);
        int charCount = countCharacters(input);

        System.out.println("Original String      : " + input);
        System.out.println("Reversed String      : " + reversed);
        System.out.println("Number of Characters : " + charCount);
    }
}
