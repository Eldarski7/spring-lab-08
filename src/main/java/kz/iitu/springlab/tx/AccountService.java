package kz.iitu.springlab.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    // Task A: the whole transfer is one atomic unit
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        to.credit(amount);
        repository.save(from);
        repository.save(to);
    }

    // Task A, test 3: unchecked exception after the debit, before the credit
    @Transactional
    public void transferFailAfterDebit(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        repository.saveAndFlush(from);   // the UPDATE really reaches the database ...
        throw new IllegalStateException("Simulated failure after debit");   // ... and is rolled back
    }

    // Task A, question: a CHECKED exception does not roll back by default
    @Transactional
    public void transferFailChecked(Long fromId, Long toId, BigDecimal amount) throws Exception {
        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        repository.saveAndFlush(from);
        throw new Exception("Simulated checked failure after debit");
    }

    // ... unless rollbackFor says so
    @Transactional(rollbackFor = Exception.class)
    public void transferFailCheckedRollbackFor(Long fromId, Long toId, BigDecimal amount) throws Exception {
        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        repository.saveAndFlush(from);
        throw new Exception("Simulated checked failure after debit");
    }

    // used by Task C: a short independent transaction that changes a balance
    @Transactional
    public void deposit(Long id, BigDecimal amount) {
        repository.findById(id).orElseThrow().credit(amount);
    }
}
