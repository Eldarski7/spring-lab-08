package kz.iitu.springlab.tx;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByOwnerName(String ownerName);

    // scalar query: always goes to the database, bypasses the first-level cache (used in Task C)
    @Query("select a.balance from Account a where a.id = :id")
    BigDecimal findBalanceById(@Param("id") Long id);
}
