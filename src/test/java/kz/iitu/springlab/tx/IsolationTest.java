package kz.iitu.springlab.tx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IsolationTest extends AbstractDbTest {

    @Autowired IsolationDemoService demo;
    @Autowired AccountService accountService;

    private BigDecimal[] run(boolean repeatable) {
        ExecutorService other = Executors.newSingleThreadExecutor();
        try {
            // runs in ANOTHER thread, therefore in another transaction and on another connection
            Runnable updateAndCommit = () -> {
                try {
                    other.submit(() -> accountService.deposit(aliceId, new BigDecimal("50.00"))).get();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };
            return repeatable
                    ? demo.readTwiceRepeatableRead(aliceId, updateAndCommit)
                    : demo.readTwiceReadCommitted(aliceId, updateAndCommit);
        } finally {
            other.shutdown();
        }
    }

    @Test
    void readCommitted() {
        BigDecimal[] r = run(false);
        System.out.println(">>> READ_COMMITTED  first=" + r[0] + " second=" + r[1]);
        assertEquals(0, new BigDecimal("1000.00").compareTo(r[0]));
        assertEquals(0, new BigDecimal("1050.00").compareTo(r[1]));   // committed change becomes visible
    }

    @Test
    void repeatableRead() {
        BigDecimal[] r = run(true);
        // Deliberately no assertion on the second value: the lab asks to RECORD what this
        // particular database does. Copy the printed line into the report.
        System.out.println(">>> REPEATABLE_READ first=" + r[0] + " second=" + r[1]);
        assertEquals(0, new BigDecimal("1000.00").compareTo(r[0]));
    }
}
