import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Deterministic unit tests for {@link ReverseString}.
 */
public class ReverseStringTest {

    private static int totalTests = 0;
    private static int passedTests = 0;

    public static void main(String[] args) {
        runTest("testDefaultInputConstant", ReverseStringTest::testDefaultInputConstant);
        runTest("testReverseString_DefaultExample", ReverseStringTest::testReverseString_DefaultExample);
        runTest("testReverseString_EmptyAndSingleChar", ReverseStringTest::testReverseString_EmptyAndSingleChar);
        runTest("testReverseString_PalindromeAndWhitespace", ReverseStringTest::testReverseString_PalindromeAndWhitespace);
        runTest("testReverseString_PunctuationAndNumbers", ReverseStringTest::testReverseString_PunctuationAndNumbers);
        runTest("testReverseString_UnicodeBmpAndSurrogatePairs", ReverseStringTest::testReverseString_UnicodeBmpAndSurrogatePairs);
        runTest("testReverseString_NullInput", ReverseStringTest::testReverseString_NullInput);
        runTest("testCountCharacters_DefaultExample", ReverseStringTest::testCountCharacters_DefaultExample);
        runTest("testCountCharacters_EmptyAndWhitespace", ReverseStringTest::testCountCharacters_EmptyAndWhitespace);
        runTest("testCountCharacters_UnicodeSurrogatePairs", ReverseStringTest::testCountCharacters_UnicodeSurrogatePairs);
        runTest("testCountCharacters_NullInput", ReverseStringTest::testCountCharacters_NullInput);
        runTest("testMain_CliMultipleArgs", ReverseStringTest::testMain_CliMultipleArgs);
        runTest("testMain_CliSingleArg", ReverseStringTest::testMain_CliSingleArg);
        runTest("testMain_StdinInput", ReverseStringTest::testMain_StdinInput);
        runTest("testMain_EmptyStdinFallsBackToDefault", ReverseStringTest::testMain_EmptyStdinFallsBackToDefault);
        runTest("testMain_BlankLineStdinFallsBackToDefault", ReverseStringTest::testMain_BlankLineStdinFallsBackToDefault);

        System.out.println("Summary: " + passedTests + "/" + totalTests + " tests passed.");
        if (passedTests != totalTests) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable test) {
        totalTests++;
        try {
            test.run();
            passedTests++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            System.err.println("[FAIL] " + name + ": " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " - expected: <" + expected + "> but was: <" + actual + ">");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static String invokeMainCli(String[] args) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
            ReverseString.main(args);
        } finally {
            System.setOut(originalOut);
        }
        return capturedOut.toString(StandardCharsets.UTF_8);
    }

    private static String invokeMainSubprocess(String[] args, String stdinContent) {
        String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        String classPath = System.getProperty("java.class.path");

        List<String> command = new ArrayList<>();
        command.add(javaBin);
        command.add("-cp");
        command.add(classPath);
        command.add("ReverseString");
        command.addAll(Arrays.asList(args));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        try {
            Process process = pb.start();
            try (OutputStream stdin = process.getOutputStream()) {
                if (stdinContent != null && !stdinContent.isEmpty()) {
                    stdin.write(stdinContent.getBytes(StandardCharsets.UTF_8));
                }
            }
            byte[] stdoutBytes = process.getInputStream().readAllBytes();
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new AssertionError("Subprocess ReverseString timed out");
            }
            String output = new String(stdoutBytes, StandardCharsets.UTF_8);
            assertEquals(0, process.exitValue(), "ReverseString exited with non-zero status; output: " + output);
            return output;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new AssertionError("Failed to execute ReverseString subprocess: " + e.getMessage(), e);
        }
    }

    private static void testDefaultInputConstant() {
        assertEquals("I am a good boy", ReverseString.DEFAULT_INPUT, "DEFAULT_INPUT mismatch");
    }

    private static void testReverseString_DefaultExample() {
        assertEquals("yob doog a ma I", ReverseString.reverseString("I am a good boy"),
                "Should reverse default example sentence");
    }

    private static void testReverseString_EmptyAndSingleChar() {
        assertEquals("", ReverseString.reverseString(""), "Empty string should reverse to empty string");
        assertEquals("a", ReverseString.reverseString("a"), "Single character should remain unchanged");
    }

    private static void testReverseString_PalindromeAndWhitespace() {
        assertEquals("racecar", ReverseString.reverseString("racecar"), "Palindrome should reverse to itself");
        assertEquals("   ", ReverseString.reverseString("   "), "Whitespace-only string should preserve length");
        assertEquals("  cba ", ReverseString.reverseString(" abc  "), "Leading/trailing spaces should be preserved");
    }

    private static void testReverseString_PunctuationAndNumbers() {
        assertEquals("321 !dlroW ,olleH", ReverseString.reverseString("Hello, World! 123"),
                "Should reverse punctuation, spaces, and digits");
    }

    private static void testReverseString_UnicodeBmpAndSurrogatePairs() {
        assertEquals("éfac", ReverseString.reverseString("café"), "Should reverse accented BMP characters");
        assertEquals("語本日", ReverseString.reverseString("日本語"), "Should reverse CJK characters");
        assertEquals("ba\uD83D\uDE00", ReverseString.reverseString("\uD83D\uDE00ab"),
                "Should preserve surrogate pair when reversing");
        assertEquals("\uD83D\uDE80b\uD83D\uDE00a", ReverseString.reverseString("a\uD83D\uDE00b\uD83D\uDE80"),
                "Should preserve multiple surrogate pairs");
    }

    private static void testReverseString_NullInput() {
        assertEquals(null, ReverseString.reverseString(null), "Null input should return null");
    }

    private static void testCountCharacters_DefaultExample() {
        assertEquals(15, ReverseString.countCharacters("I am a good boy"),
                "Default example should have 15 characters including spaces");
    }

    private static void testCountCharacters_EmptyAndWhitespace() {
        assertEquals(0, ReverseString.countCharacters(""), "Empty string should have 0 characters");
        assertEquals(1, ReverseString.countCharacters("x"), "Single char string should have 1 character");
        assertEquals(3, ReverseString.countCharacters("   "), "Three spaces should count as 3 characters");
    }

    private static void testCountCharacters_UnicodeSurrogatePairs() {
        assertEquals(3, ReverseString.countCharacters("\uD83D\uDE00ab"),
                "Surrogate pair plus 2 ASCII chars should count as 3 code points");
        assertEquals(2, ReverseString.countCharacters("\uD83D\uDE00\uD83D\uDE80"),
                "Two emojis should count as 2 code points");
    }

    private static void testCountCharacters_NullInput() {
        assertEquals(0, ReverseString.countCharacters(null), "Null input should return 0 characters");
    }

    private static void testMain_CliMultipleArgs() {
        String output = invokeMainCli(new String[]{"I", "am", "a", "good", "boy"});
        assertTrue(output.contains("Original String      : I am a good boy"),
                "Output should contain joined CLI original string: " + output);
        assertTrue(output.contains("Reversed String      : yob doog a ma I"),
                "Output should contain reversed string: " + output);
        assertTrue(output.contains("Number of Characters : 15"),
                "Output should contain character count 15: " + output);
    }

    private static void testMain_CliSingleArg() {
        String output = invokeMainCli(new String[]{"Java Programming"});
        assertTrue(output.contains("Original String      : Java Programming"),
                "Output should contain single CLI arg: " + output);
        assertTrue(output.contains("Reversed String      : gnimmargorP avaJ"),
                "Output should contain reversed single CLI arg: " + output);
        assertTrue(output.contains("Number of Characters : 16"),
                "Output should contain character count 16: " + output);
    }

    private static void testMain_StdinInput() {
        String output = invokeMainSubprocess(new String[0], "OpenAI & Java\n");
        assertTrue(output.contains("Original String      : OpenAI & Java"),
                "Output should contain stdin string: " + output);
        assertTrue(output.contains("Reversed String      : avaJ & IAnepO"),
                "Output should contain reversed stdin string: " + output);
        assertTrue(output.contains("Number of Characters : 13"),
                "Output should contain character count 13: " + output);
    }

    private static void testMain_EmptyStdinFallsBackToDefault() {
        String output = invokeMainSubprocess(new String[0], "");
        assertTrue(output.contains("Original String      : I am a good boy"),
                "Empty stdin should fall back to default input: " + output);
        assertTrue(output.contains("Reversed String      : yob doog a ma I"),
                "Empty stdin should reverse default input: " + output);
        assertTrue(output.contains("Number of Characters : 15"),
                "Empty stdin should report 15 characters: " + output);
    }

    private static void testMain_BlankLineStdinFallsBackToDefault() {
        String output = invokeMainSubprocess(new String[0], "\n");
        assertTrue(output.contains("Original String      : I am a good boy"),
                "Blank line stdin should fall back to default input: " + output);
        assertTrue(output.contains("Reversed String      : yob doog a ma I"),
                "Blank line stdin should reverse default input: " + output);
        assertTrue(output.contains("Number of Characters : 15"),
                "Blank line stdin should report 15 characters: " + output);
    }
}
