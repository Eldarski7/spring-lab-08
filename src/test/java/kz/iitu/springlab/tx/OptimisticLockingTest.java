package kz.iitu.springlab.tx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OptimisticLockingTest extends AbstractDbTest {

    @Autowired TransactionTemplate tx;

    @Test
    void staleCopyCannotOverwriteTheFirstUpdate() {
        // two independent persistence contexts: each load runs in its own transaction
        Account copy1 = tx.execute(s -> accounts.findById(aliceId).orElseThrow());
        Account copy2 = tx.execute(s -> accounts.findById(aliceId).orElseThrow());
        assertEquals(copy1.getVersion(), copy2.getVersion());   // both hold version 0

        copy1.credit(new BigDecimal("10.00"));
        accounts.save(copy1);                                   // commits, version 0 -> 1

        copy2.credit(new BigDecimal("20.00"));                  // based on the OLD state
        assertThrows(OptimisticLockingFailureException.class, () -> accounts.save(copy2));

        assertBalance("1010.00", aliceId);                      // only the first update survived
        assertEquals(1L, jdbc.queryForObject(
                "select version from accounts where id = ?", Long.class, aliceId));
    }
}
