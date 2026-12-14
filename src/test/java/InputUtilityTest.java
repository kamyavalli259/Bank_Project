import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Scanner;
import java.math.BigDecimal;

import com.banking.utility.InputUtility;

public class InputUtilityTest {
	
	@Test
    public void testReadValidInt() {
        Scanner sc = new Scanner("25\n");
        assertEquals(25, InputUtility.readInt(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidInt() {
        Scanner sc = new Scanner("abc\n25\n");
        assertEquals(25, InputUtility.readInt(sc));
        sc.close();
    }
    
    
    //Test valid and invalid long input
    @Test
    public void testReadValidLong() {
        Scanner sc = new Scanner("5001\n");
        assertEquals(5001L, InputUtility.readLong(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidLong() {
        Scanner sc = new Scanner("abc\n5001\n");
        assertEquals(5001L, InputUtility.readLong(sc));
        sc.close();
    }
    
    //Test valid and invalid double input
    @Test
    public void testReadValidDouble() {
        Scanner sc = new Scanner("250.50\n");
        assertEquals(250.50, InputUtility.readDouble(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidDouble() {
        Scanner sc = new Scanner("abc\n250.50\n");
        assertEquals(250.50, InputUtility.readDouble(sc));
        sc.close();
    }
    
    //Test valid and invalid BigDecimal input
    @Test
    public void testReadValidBigDecimal() {
        Scanner sc = new Scanner("100.50\n");
        assertEquals(new BigDecimal("100.50"), InputUtility.readBigDecimal(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidBigDecimal() {
        Scanner sc = new Scanner("abc\n100.50\n");
        assertEquals(new BigDecimal("100.50"),InputUtility.readBigDecimal(sc));
        sc.close();
    }
    
    //Test name, email, and phone validation
    @Test
    public void testReadValidName() {
        Scanner sc = new Scanner("John Doe\n");
        assertEquals("John Doe", InputUtility.readName(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidName() {
        Scanner sc = new Scanner("\nJohn Doe\n");
        assertEquals("John Doe", InputUtility.readName(sc));
        sc.close();
    }
    
    //Email validation
    @Test
    public void testReadValidEmail() {
        Scanner sc = new Scanner("john@example.com\n");
        assertEquals("john@example.com", InputUtility.readEmail(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidEmail() {
        Scanner sc = new Scanner("invalid-email\njohn@example.com\n");
        assertEquals("john@example.com", InputUtility.readEmail(sc));
        sc.close();
    }
    
    //Phone number validation
    @Test
    public void testReadValidPhoneNumber() {
        Scanner sc = new Scanner("9876543210\n");
        assertEquals("9876543210", InputUtility.readPhoneNumber(sc));
        sc.close();
    }

    @Test
    public void testReadInvalidThenValidPhoneNumber() {
        Scanner sc = new Scanner("12345\n9876543210\n");
        assertEquals("9876543210", InputUtility.readPhoneNumber(sc));
        sc.close();
    }
    
    //Test maximum character limits
    
    //Name exceeding 100 characters
    @Test
    public void testNameExceedingMaximumLength() {
        String longName = String.join("",java.util.Collections.nCopies(101, "A"));
        Scanner sc = new Scanner(longName + "\nJohn Doe\n");
        assertEquals("John Doe", InputUtility.readName(sc));
        sc.close();
    }
    
    //Email exceeding 100 characters
    @Test
    public void testEmailExceedingMaximumLength() {
        String longEmail = String.join("",
                java.util.Collections.nCopies(101, "a"))
                + "@example.com";
        Scanner sc = new Scanner(
                longEmail + "\njohn@example.com\n");
        assertEquals("john@example.com",InputUtility.readEmail(sc));
        sc.close();
    }
    
    
    
    
    
    

}
