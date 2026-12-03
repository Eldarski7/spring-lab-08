package kz.iitu.springlab.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class IsolationDemoService {

    private final AccountRepository repository;

    public IsolationDemoService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BigDecimal[] readTwiceReadCommitted(Long id, Runnable betweenReads) {
        return readTwice(id, betweenReads);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public BigDecimal[] readTwiceRepeatableRead(Long id, Runnable betweenReads) {
        return readTwice(id, betweenReads);
    }

    private BigDecimal[] readTwice(Long id, Runnable betweenReads) {
        BigDecimal first = repository.findBalanceById(id);
        betweenReads.run();   // another thread updates and COMMITS the same row
        BigDecimal second = repository.findBalanceById(id);
        return new BigDecimal[] { first, second };
    }
}
