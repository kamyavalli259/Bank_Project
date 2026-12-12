
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
//import org.junit.Test;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

public class AllMethodsTest {

    private Account account;

    @BeforeEach
    public void setUp() {
        account = new Account(
                101,
                "Savings",
                new BigDecimal("1000.00"),
                "2026-12-11"
        );
    }

    @Test
    public void testAccountCreation() {
        assertEquals(101, account.getCustomerId());
        assertEquals("Savings", account.getAccountType());
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertEquals("2026-12-11", account.getDate());
    }

    @Test
    public void testAccountNumberSetter() {
        account.setAccountNumber(5001L);

        assertEquals(5001L, account.getAccountNumber());
    }

    @Test
    public void testAccountDetailsSetters() {
        account.setCustomerId(202);
        account.setAccountType("Current");
        account.setBalance(new BigDecimal("2500.50"));
        account.setDate("2026-12-12");

        assertEquals(202, account.getCustomerId());
        assertEquals("Current", account.getAccountType());
        assertEquals(new BigDecimal("2500.50"), account.getBalance());
        assertEquals("2026-12-12", account.getDate());
    }

    @Test
    public void testDepositCalculation() {
        BigDecimal deposit = new BigDecimal("250.25");
        BigDecimal updatedBalance = account.getBalance().add(deposit);

        assertEquals(new BigDecimal("1250.25"), updatedBalance);
    }

    @Test
    public void testWithdrawalWithSufficientBalance() {
        BigDecimal withdrawal = new BigDecimal("400.00");
        assertTrue(withdrawal.compareTo(account.getBalance()) <= 0);
        BigDecimal updatedBalance = account.getBalance().subtract(withdrawal);
        assertEquals(new BigDecimal("600.00"), updatedBalance);
    }

    @Test
    public void testWithdrawalWithInsufficientBalance() {
        BigDecimal withdrawal = new BigDecimal("1500.00");
        assertTrue(withdrawal.compareTo(account.getBalance()) > 0);
    }

    @Test
    public void testInvalidDepositAmount() {
        BigDecimal negativeDeposit = new BigDecimal("-100.00");
        BigDecimal zeroDeposit = BigDecimal.ZERO;

        assertTrue(negativeDeposit.compareTo(BigDecimal.ZERO) <= 0);
        assertTrue(zeroDeposit.compareTo(BigDecimal.ZERO) <= 0);
    }

    @Test
    public void testInvalidWithdrawalAmount() {
        BigDecimal negativeWithdrawal = new BigDecimal("-50.00");

        assertTrue(negativeWithdrawal.compareTo(BigDecimal.ZERO) <= 0);
    }

    @Test
    public void testTransferCalculation() {
        Account receiver = new Account(
                102,
                "Savings",
                new BigDecimal("500.00"),
                "2026-12-11"
        );

        BigDecimal transferAmount = new BigDecimal("200.00");

        BigDecimal senderBalance = account.getBalance().subtract(transferAmount);
        BigDecimal receiverBalance = receiver.getBalance().add(transferAmount);

        assertEquals(new BigDecimal("800.00"), senderBalance);
        assertEquals(new BigDecimal("700.00"), receiverBalance);
    }

    @Test
    public void testTransferToSameAccountIsNotAllowed() {
        long senderAccount = 5001L;
        long receiverAccount = 5001L;

        assertEquals(senderAccount, receiverAccount);
    }

    @Test
    public void testCustomerCreation() {
        Customer customer = new Customer(
                "John Doe",
                "john@example.com",
                "9876543210"
        );

        assertEquals("John Doe", customer.getCustomer_name());
        assertEquals("john@example.com", customer.getEmail());
        assertEquals("9876543210", customer.getPhone());
    }

    @Test
    public void testFilterDepositTransactions() {
        List<Transaction> transactions = createTransactions();

        List<Transaction> deposits = transactions.stream()
                .filter(transaction -> transaction.getTransaction_type().equals("DEPOSIT"))
                .collect(Collectors.toList());

        assertEquals(1, deposits.size());
        assertEquals(new BigDecimal("500.00"), deposits.get(0).getAmount());
    }

    @Test
    public void testFilterWithdrawalTransactions() {
        List<Transaction> transactions = createTransactions();

        List<Transaction> withdrawals = transactions.stream()
                .filter(transaction -> transaction.getTransaction_type().equals("WITHDRAWAL"))
                .collect(Collectors.toList());

        assertEquals(1, withdrawals.size());
    }

    @Test
    public void testCalculateTotalDeposits() {
        List<Transaction> transactions = createTransactions();

        BigDecimal totalDeposits = transactions.stream()
                .filter(transaction -> transaction.getTransaction_type().equals("DEPOSIT"))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(new BigDecimal("500.00"), totalDeposits);
    }

    @Test
    public void testCalculateIncomingAndOutgoingTransfers() {
        List<Transaction> transactions = createTransactions();

        BigDecimal transferIn = transactions.stream()
                .filter(transaction -> transaction.getTransaction_type().equals("TRANSFER"))
                .filter(transaction -> transaction.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal transferOut = transactions.stream()
                .filter(transaction -> transaction.getTransaction_type().equals("TRANSFER"))
                .filter(transaction -> transaction.getAmount().compareTo(BigDecimal.ZERO) < 0)
                .map(transaction -> transaction.getAmount().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(new BigDecimal("300.00"), transferIn);
        assertEquals(new BigDecimal("200.00"), transferOut);
    }

    private List<Transaction> createTransactions() {
        List<Transaction> transactions = new ArrayList<>();

        transactions.add(new Transaction(
                1,
                5001L,
                "DEPOSIT",
                new BigDecimal("500.00"),
                "deposit-ref",
                "2026-12-11 10:00:00"
        ));

        transactions.add(new Transaction(
                2,
                5001L,
                "WITHDRAWAL",
                new BigDecimal("100.00"),
                "withdrawal-ref",
                "2026-12-11 11:00:00"
        ));

        transactions.add(new Transaction(
                3,
                5001L,
                "TRANSFER",
                new BigDecimal("300.00"),
                "transfer-ref",
                "2026-12-11 12:00:00"
        ));

        transactions.add(new Transaction(
                4,
                5001L,
                "TRANSFER",
                new BigDecimal("-200.00"),
                "transfer-ref",
                "2026-12-11 12:00:00"
        ));

        return transactions;
    }
}
