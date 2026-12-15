

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.banking.database.DBConnection;

public class DBConnectionTest {

    @Test
    public void testGetConnection() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
            assertTrue(conn.isValid(2));
            assertEquals("BankingManagement", conn.getCatalog());
        }
    }
}
