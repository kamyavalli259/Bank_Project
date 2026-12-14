import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import com.banking.exception.InvalidAccountException;
import com.banking.exception.InsufficientBalanceException;
public class ExceptionTest {
	
	 @Test
	    public void testInvalidAccountException() {

	        InvalidAccountException exception = assertThrows(
	                InvalidAccountException.class,
	                () -> {
	                    throw new InvalidAccountException(
	                            "Account not found");
	                }
	        );

	        assertEquals("Account not found",
	                exception.getMessage());
	    }

	    @Test
	    public void testInsufficientBalanceException() {

	        InsufficientBalanceException exception = assertThrows(
	                InsufficientBalanceException.class,
	                () -> {
	                    throw new InsufficientBalanceException(
	                            "Insufficient balance");
	                }
	        );

	        assertEquals("Insufficient balance",
	                exception.getMessage());
	    }

}
