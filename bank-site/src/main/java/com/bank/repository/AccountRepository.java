package com.bank.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.bank.domain.Account;
import com.bank.domain.AppUser;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByIban(String iban);

    boolean existsByIban(String iban);

    List<Account> findByOwnerOrderByIdAsc(AppUser owner);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.iban = :iban")
    Optional<Account> findByIbanForUpdate(@Param("iban") String iban);

    @Query("select coalesce(sum(a.balance), 0) from Account a")
    BigDecimal totalBalance();
}
