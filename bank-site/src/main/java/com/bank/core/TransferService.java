package com.bank.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bank.domain.Account;
import com.bank.domain.BankTransaction;
import com.bank.domain.TransactionStatus;
import com.bank.model.SoldeDetail;
import com.bank.repository.AccountRepository;
import com.bank.repository.BankTransactionRepository;
import com.bank.service.SoldeInsuffisantException;
import com.bank.support.IbanValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;

    public TransferService(AccountRepository accounts, BankTransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }
    @Transactional(rollbackFor = Exception.class)
    public BankTransaction execute(String reference, String sourceIban, String destinationIban, BigDecimal amount)
            throws SoldeInsuffisantException {
        String src = IbanValidator.normalize(sourceIban);
        String dst = IbanValidator.normalize(destinationIban);

        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence du virement est obligatoire");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
        if (!IbanValidator.isValid(dst)) {
            throw new IllegalArgumentException("IBAN du destinataire invalide");
        }
        if (src.equals(dst)) {
            throw new IllegalArgumentException("Les comptes source et destinataire doivent être différents");
        }
        if (transactions.existsByReference(reference)) {
            throw new IllegalStateException("Référence déjà utilisée : " + reference);
        }

        moveFunds(src, dst, amount);
        return transactions.save(new BankTransaction(
                reference, src, dst, amount, TransactionStatus.COMPLETED, "Virement exécuté"));
    }

    @Transactional
    public BankTransaction approve(Long transactionId, String adminName) {
        BankTransaction tx = pending(transactionId);
        try {
            moveFunds(tx.getSourceIban(), tx.getDestinationIban(), tx.getAmount());
            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setDetail("Validé manuellement par " + adminName);
        } catch (SoldeInsuffisantException e) {
            tx.setStatus(TransactionStatus.FAILED);
            tx.setDetail("Solde insuffisant au moment de la validation (" + adminName + ")");
        }
        tx.setReviewedAt(LocalDateTime.now());
        tx.setReviewedBy(adminName);
        return transactions.save(tx);
    }

    @Transactional
    public BankTransaction reject(Long transactionId, String adminName, String reason) {
        BankTransaction tx = pending(transactionId);
        tx.setStatus(TransactionStatus.REJECTED);
        String motif = (reason == null || reason.isBlank()) ? "" : " : " + reason.trim();
        tx.setDetail("Rejeté par " + adminName + motif);
        tx.setReviewedAt(LocalDateTime.now());
        tx.setReviewedBy(adminName);
        return transactions.save(tx);
    }

    private BankTransaction pending(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Identifiant du virement obligatoire");
        }
        BankTransaction tx = transactions.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Virement introuvable"));
        if (tx.getStatus() != TransactionStatus.PENDING_REVIEW) {
            throw new IllegalStateException("Ce virement n'est plus en attente de validation");
        }
        return tx;
    }

    private void moveFunds(String srcIban, String dstIban, BigDecimal amount) throws SoldeInsuffisantException {
        List<String> order = new ArrayList<>(List.of(srcIban, dstIban));
        Collections.sort(order);

        Map<String, Account> locked = new HashMap<>();
        for (String iban : order) {
            accounts.findByIbanForUpdate(iban).ifPresent(a -> locked.put(iban, a));
        }

        Account src = locked.get(srcIban);
        if (src == null) {
            throw new IllegalArgumentException("Compte source introuvable");
        }
        if (src.getBalance().compareTo(amount) < 0) {
            BigDecimal manquant = amount.subtract(src.getBalance());
            throw new SoldeInsuffisantException(
                    "Solde insuffisant pour exécuter le virement",
                    new SoldeDetail(src.getBalance().doubleValue(), manquant.doubleValue()));
        }

        src.setBalance(src.getBalance().subtract(amount));
        Account dst = locked.get(dstIban);
        if (dst != null) {
            dst.setBalance(dst.getBalance().add(amount));
        }
    }
}
