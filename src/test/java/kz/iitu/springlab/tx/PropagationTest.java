package kz.iitu.springlab.tx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PropagationTest extends AbstractDbTest {

    @Autowired TransferWithAuditService service;

    @Test
    void requiredAuditIsRolledBackWithOuter() {
        assertThrows(IllegalStateException.class,
                () -> service.transferAuditRequired(aliceId, bobId, new BigDecimal("100.00"), true));
        assertBalance("1000.00", aliceId);
        assertEquals(0, auditCount());   // the audit row joined the outer transaction and vanished
    }

    @Test
    void requiresNewAuditSurvivesOuterRollback() {
        assertThrows(IllegalStateException.class,
                () -> service.transferAuditRequiresNew(aliceId, bobId, new BigDecimal("100.00"), true));
        assertBalance("1000.00", aliceId);   // the transfer itself was rolled back
        assertEquals(1, auditCount());       // the audit row was committed in its own transaction
    }

    @Test
    void bothCommitWhenNothingFails() {
        service.transferAuditRequiresNew(aliceId, bobId, new BigDecimal("100.00"), false);
        assertBalance("900.00", aliceId);
        assertEquals(1, auditCount());
    }
}
