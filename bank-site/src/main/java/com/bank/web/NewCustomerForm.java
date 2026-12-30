package com.bank.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class NewCustomerForm {

    @NotBlank(message = "Identifiant obligatoire")
    @Pattern(regexp = "[A-Za-z0-9._-]{3,30}", message = "3 à 30 caractères : lettres, chiffres, . _ -")
    private String username;

    @NotBlank(message = "Nom complet obligatoire")
    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "E-mail obligatoire")
    @Email(message = "E-mail invalide")
    private String email;

    @NotBlank(message = "Mot de passe obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit faire entre 8 et 72 caractères")
    private String password;

    @NotBlank(message = "Libellé du compte obligatoire")
    @Size(max = 80)
    private String accountLabel = "Compte courant";

    @NotNull(message = "Dépôt initial obligatoire (0 accepté)")
    @DecimalMin(value = "0.00", message = "Le dépôt initial ne peut pas être négatif")
    private BigDecimal openingBalance = BigDecimal.ZERO;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccountLabel() {
        return accountLabel;
    }

    public void setAccountLabel(String accountLabel) {
        this.accountLabel = accountLabel;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}
