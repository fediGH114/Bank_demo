package com.bank.core;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransferOutcome implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Kind {
        ACCEPTED, INSUFFICIENT_FUNDS, PENDING_REVIEW, FAILED
    }

    private final Kind kind;
    private final String reference;
    private final String message;
    private final BigDecimal solde;
    private final BigDecimal manquant;

    private TransferOutcome(Kind kind, String reference, String message, BigDecimal solde, BigDecimal manquant) {
        this.kind = kind;
        this.reference = reference;
        this.message = message;
        this.solde = solde;
        this.manquant = manquant;
    }

    public static TransferOutcome accepted(String reference) {
        return new TransferOutcome(Kind.ACCEPTED, reference, "Votre virement a été exécuté.", null, null);
    }

    public static TransferOutcome insufficient(String reference, BigDecimal solde, BigDecimal manquant) {
        return new TransferOutcome(Kind.INSUFFICIENT_FUNDS, reference,
                "Le solde du compte est insuffisant pour ce virement.", solde, manquant);
    }

    public static TransferOutcome pending(String reference) {
        return new TransferOutcome(Kind.PENDING_REVIEW, reference,
                "Ce montant dépasse le plafond réglementaire : le virement est en attente de validation manuelle.",
                null, null);
    }

    public static TransferOutcome failed(String reference, String message) {
        return new TransferOutcome(Kind.FAILED, reference, message, null, null);
    }

    public Kind getKind() {
        return kind;
    }

    public String getReference() {
        return reference;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public BigDecimal getManquant() {
        return manquant;
    }

    public boolean isAccepted() {
        return kind == Kind.ACCEPTED;
    }

    public boolean isInsufficient() {
        return kind == Kind.INSUFFICIENT_FUNDS;
    }

    public boolean isPending() {
        return kind == Kind.PENDING_REVIEW;
    }

    public boolean isFailed() {
        return kind == Kind.FAILED;
    }
}
