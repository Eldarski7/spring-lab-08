package kz.iitu.springlab.tx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferTransactionTest extends AbstractDbTest {

    @Autowired AccountService service;

    @Test
    void successfulTransfer() {
        service.transfer(aliceId, bobId, new BigDecimal("100.00"));
        assertBalance("900.00", aliceId);
        assertBalance("600.00", bobId);
    }

    @Test
    void insufficientFundsChangesNothing() {
        assertThrows(IllegalStateException.class,
                () -> service.transfer(aliceId, bobId, new BigDecimal("5000.00")));
        assertBalance("1000.00", aliceId);
        assertBalance("500.00", bobId);
    }

    @Test
    void uncheckedExceptionAfterDebitRollsBack() {
        assertThrows(IllegalStateException.class,
                () -> service.transferFailAfterDebit(aliceId, bobId, new BigDecimal("100.00")));
        assertBalance("1000.00", aliceId);
        assertBalance("500.00", bobId);
    }

    @Test
    void checkedExceptionDoesNotRollBackByDefault() {
        assertThrows(Exception.class,
                () -> service.transferFailChecked(aliceId, bobId, new BigDecimal("100.00")));
        assertBalance("900.00", aliceId);   // the debit was COMMITTED, the money is lost
        assertBalance("500.00", bobId);
    }

    @Test
    void checkedExceptionWithRollbackForRollsBack() {
        assertThrows(Exception.class,
                () -> service.transferFailCheckedRollbackFor(aliceId, bobId, new BigDecimal("100.00")));
        assertBalance("1000.00", aliceId);
        assertBalance("500.00", bobId);
    }
}
