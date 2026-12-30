package com.bank.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;

import com.bank.domain.Account;
import com.bank.domain.AppUser;
import com.bank.domain.BankTransaction;
import com.bank.domain.TransactionStatus;
import com.bank.handler.AuditSecurityHandler;
import com.bank.model.OrdreVirement;
import com.bank.model.SoldeDetail;
import com.bank.repository.AccountRepository;
import com.bank.repository.BankTransactionRepository;
import com.bank.service.SoldeInsuffisantException;
import com.bank.soap.VirementSoapClient;
import com.bank.support.IbanValidator;
import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;
import org.springframework.stereotype.Service;


@Service
public class TransferFacade {

    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final VirementSoapClient soap;
    private final AuditService audit;

    public TransferFacade(AccountRepository accounts, BankTransactionRepository transactions,
                          VirementSoapClient soap, AuditService audit) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.soap = soap;
        this.audit = audit;
    }
    public TransferOutcome submit(AppUser user, Long sourceAccountId, String destinationIban, BigDecimal rawAmount) {
        if (sourceAccountId == null) {
            throw new IllegalArgumentException("Compte source invalide");
        }
        Account source = accounts.findById(sourceAccountId)
                .filter(a -> a.getOwner().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Compte source invalide"));

        String destination = IbanValidator.normalize(destinationIban);
        if (!IbanValidator.isValid(destination)) {
            throw new IllegalArgumentException("IBAN du destinataire invalide");
        }
        if (destination.equals(source.getIban())) {
            throw new IllegalArgumentException("Le compte destinataire doit être différent du compte source");
        }
        BigDecimal amount = rawAmount == null ? BigDecimal.ZERO : rawAmount.setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 0");
        }

        String reference = newReference();
        OrdreVirement ordre = new OrdreVirement(reference, source.getIban(), destination, amount.doubleValue(), null);
        String actor = user.getUsername();
        String resume = reference + " : " + amount + " EUR, " + source.getIban() + " -> " + destination;

        try {
            soap.executerVirement(ordre);
            audit.log(actor, "TRANSFER_COMPLETED", resume);
            return TransferOutcome.accepted(reference);

        } catch (SoldeInsuffisantException e) {
            record(reference, source.getIban(), destination, amount, TransactionStatus.FAILED, "Solde insuffisant");
            audit.log(actor, "TRANSFER_FAILED_FUNDS", resume);
            SoldeDetail detail = e.getFaultInfo();
            return TransferOutcome.insufficient(reference,
                    BigDecimal.valueOf(detail.getSoldeActuel()).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(detail.getMontantManquant()).setScale(2, RoundingMode.HALF_UP));

        } catch (SOAPFaultException e) {
            String message = e.getFault() != null ? e.getFault().getFaultString() : e.getMessage();
            if (AuditSecurityHandler.MSG_PLAFOND.equals(message)) {
                record(reference, source.getIban(), destination, amount, TransactionStatus.PENDING_REVIEW,
                        "En attente de validation manuelle (plafond réglementaire)");
                audit.log(actor, "TRANSFER_PENDING_REVIEW", resume);
                return TransferOutcome.pending(reference);
            }
            record(reference, source.getIban(), destination, amount, TransactionStatus.FAILED, message);
            audit.log(actor, "TRANSFER_REJECTED", resume + " | " + message);
            return TransferOutcome.failed(reference, "Le virement a été refusé : " + message);

        } catch (WebServiceException e) {
            record(reference, source.getIban(), destination, amount, TransactionStatus.FAILED,
                    "Service de virement indisponible");
            audit.log(actor, "TRANSFER_ERROR", resume + " | " + e.getMessage());
            return TransferOutcome.failed(reference, "Le service de virement est momentanément indisponible.");
        }
    }

    private void record(String reference, String src, String dst, BigDecimal amount,
                        TransactionStatus status, String detail) {
        transactions.save(new BankTransaction(reference, src, dst, amount, status, detail));
    }

    private String newReference() {
        String reference;
        do {
            reference = String.format("VIR-%d-%06d", Year.now().getValue(), ThreadLocalRandom.current().nextInt(1_000_000));
        } while (transactions.existsByReference(reference));
        return reference;
    }
}
