package kz.iitu.springlab.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferWithAuditService {

    private final AccountService accountService;
    private final AuditService auditService;

    public TransferWithAuditService(AccountService accountService, AuditService auditService) {
        this.accountService = accountService;
        this.auditService = auditService;
    }

    @Transactional
    public void transferAuditRequired(Long from, Long to, BigDecimal amount, boolean failAfterAudit) {
        accountService.transfer(from, to, amount);        // REQUIRED: joins this transaction
        auditService.logRequired("transfer " + amount);   // REQUIRED: joins this transaction
        if (failAfterAudit) throw new IllegalStateException("Simulated failure after audit");
    }

    @Transactional
    public void transferAuditRequiresNew(Long from, Long to, BigDecimal amount, boolean failAfterAudit) {
        accountService.transfer(from, to, amount);
        auditService.logRequiresNew("transfer " + amount);   // own transaction, commits at once
        if (failAfterAudit) throw new IllegalStateException("Simulated failure after audit");
    }
}
