package com.bank.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TransferForm {

    @NotNull(message = "Choisissez le compte à débiter")
    private Long sourceAccountId;

    @NotBlank(message = "Saisissez l'IBAN du destinataire")
    private String destinationIban;

    @NotNull(message = "Saisissez un montant")
    @DecimalMin(value = "0.01", message = "Le montant doit être d'au moins 0,01 €")
    @Digits(integer = 12, fraction = 2, message = "Le montant doit avoir au plus 2 décimales")
    private BigDecimal amount;

    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public void setSourceAccountId(Long sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }

    public String getDestinationIban() {
        return destinationIban;
    }

    public void setDestinationIban(String destinationIban) {
        this.destinationIban = destinationIban;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
