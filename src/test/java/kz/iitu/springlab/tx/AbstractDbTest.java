package kz.iitu.springlab.tx;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

// NOTE: no @Transactional on the test classes. A transactional test would wrap the whole
// test in one transaction and hide commits, rollbacks and propagation (Tasks B, C, D).
@SpringBootTest
abstract class AbstractDbTest {

    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected AccountRepository accounts;

    protected Long aliceId;
    protected Long bobId;

    @BeforeEach
    void resetData() {
        jdbc.update("delete from audit_log");
        jdbc.update("update accounts set balance = 1000.00, version = 0 where owner_name = 'Alice'");
        jdbc.update("update accounts set balance = 500.00, version = 0 where owner_name = 'Bob'");
        aliceId = accounts.findByOwnerName("Alice").orElseThrow().getId();
        bobId = accounts.findByOwnerName("Bob").orElseThrow().getId();
    }

    protected BigDecimal balanceOf(Long id) {
        return jdbc.queryForObject("select balance from accounts where id = ?", BigDecimal.class, id);
    }

    protected void assertBalance(String expected, Long id) {
        assertEquals(0, new BigDecimal(expected).compareTo(balanceOf(id)),
                "expected " + expected + " but was " + balanceOf(id));
    }

    protected int auditCount() {
        return jdbc.queryForObject("select count(*) from audit_log", Integer.class);
    }
}
