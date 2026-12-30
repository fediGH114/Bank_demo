package com.bank.repository;

import java.util.Collection;
import java.util.List;

import com.bank.domain.BankTransaction;
import com.bank.domain.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    boolean existsByReference(String reference);

    long countByStatus(TransactionStatus status);

    List<BankTransaction> findByStatusOrderByCreatedAtAsc(TransactionStatus status);

    List<BankTransaction> findTop100ByOrderByCreatedAtDesc();

    @Query("select t from BankTransaction t where t.sourceIban in :ibans or t.destinationIban in :ibans "
            + "order by t.createdAt desc")
    List<BankTransaction> findForIbans(@Param("ibans") Collection<String> ibans);
}
