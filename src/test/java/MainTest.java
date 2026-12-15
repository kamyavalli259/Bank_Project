

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;

import com.banking.Main;

public class MainTest {

    @Test
    public void testInvalidChoiceAndExit() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                    "10\n9\n".getBytes()));

            System.setOut(new PrintStream(output));

            Main.main(new String[0]);

            String result = output.toString();

            assertTrue(result.contains("Database connection successful"));
            assertTrue(result.contains("Error: Invalid choice number"));
            assertTrue(result.contains("Thank you for using"));
            assertTrue(result.contains("Program ended successfully"));

        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}