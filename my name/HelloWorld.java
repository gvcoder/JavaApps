import java.time.LocalDateTime; // Import the LocalDateTime class to get the current date and time
import java.time.format.DateTimeFormatter; // Import the DateTimeFormatter class to format the date and time

public class HelloWorld { // Define the public class named HelloWorld (must match the filename)
    public static void main(String[] args) { // Main method: the entry point where the program starts running
        LocalDateTime now = LocalDateTime.now(); // Capture the current local date and time from the system clock
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // Create a formatter for "year-month-day hour:minute:second"
        System.out.println("Hello, World! Current date and time: " + now.format(formatter)); // Format the date/time and print it with "Hello, World!"
    } // End of the main method
} // End of the HelloWorld class
