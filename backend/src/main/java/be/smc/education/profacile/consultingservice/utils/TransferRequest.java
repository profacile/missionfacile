/*
package be.smc.education.profacile.consultingservice.utils;

import be.smc.education.profacile.profacile_core.user_management.domain.BankAccount;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

*/
/**
 * Classe représentant une demande de transfert bancaire.
 *//*

public class TransferRequest {

    @NotBlank(message = "Le numéro de compte est obligatoire")
    private String accountNumber; // Numéro de compte ou IBAN

    @NotBlank(message = "Le nom du titulaire est obligatoire")
    private String accountHolderName; // Nom du titulaire du compte

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant doit être positif")
    private BigDecimal amount; // Montant à transférer

    private String currency; // Devise du transfert
    private String reference; // Référence du transfert
    private String description; // Description du transfert

    // Constructeur vide pour la sérialisation/désérialisation
    public TransferRequest() {
        this.currency = "EUR"; // Devise par défaut pour la Belgique
    }

    // Constructeur avec paramètres
    public TransferRequest(BankAccount bankAccount, BigDecimal amount) {
        this();

        // ✅ AMÉLIORATION : Validation des paramètres
        if (bankAccount == null) {
            throw new IllegalArgumentException("Le compte bancaire ne peut pas être null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (bankAccount.getIban() == null || bankAccount.getIban().trim().isEmpty()) {
            throw new IllegalArgumentException("L'IBAN du compte bancaire est obligatoire");
        }
        if (bankAccount.getHolderName() == null || bankAccount.getHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du titulaire est obligatoire");
        }

        this.accountNumber = bankAccount.getIban();
        this.accountHolderName = bankAccount.getHolderName();
        this.amount = amount;
    }

    // ✅ NOUVEAU : Constructeur complet
    public TransferRequest(String accountNumber, String accountHolderName,
                           BigDecimal amount, String currency, String reference, String description) {
        this();

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Le numéro de compte est obligatoire");
        }
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du titulaire est obligatoire");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }

        this.accountNumber = accountNumber.trim();
        this.accountHolderName = accountHolderName.trim();
        this.amount = amount;
        this.currency = currency != null ? currency : "EUR";
        this.reference = reference;
        this.description = description;
    }

    // Getters et setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Le numéro de compte ne peut pas être vide");
        }
        this.accountNumber = accountNumber.trim();
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du titulaire ne peut pas être vide");
        }
        this.accountHolderName = accountHolderName.trim();
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency != null ? currency : "EUR";
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // ✅ NOUVEAU : Méthodes utilitaires

    */
/**
     * Vérifie si la demande de transfert est valide.
     * @return true si valide, false sinon
     *//*

    public boolean isValid() {
        return accountNumber != null && !accountNumber.trim().isEmpty() &&
                accountHolderName != null && !accountHolderName.trim().isEmpty() &&
                amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    */
/**
     * Retourne un résumé de la demande de transfert.
     * @return Résumé sous forme de chaîne
     *//*

    public String getSummary() {
        return String.format("Transfert de %s %s vers %s (%s)",
                amount, currency, accountHolderName,
                accountNumber.substring(Math.max(0, accountNumber.length() - 4)));
    }

    @Override
    public String toString() {
        return "TransferRequest{" +
                "accountNumber='" + (accountNumber != null ?
                accountNumber.substring(0, Math.min(4, accountNumber.length())) + "****" : "null") + '\'' +
                ", accountHolderName='" + accountHolderName + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", reference='" + reference + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        TransferRequest that = (TransferRequest) o;

        if (!accountNumber.equals(that.accountNumber)) return false;
        if (!accountHolderName.equals(that.accountHolderName)) return false;
        if (!amount.equals(that.amount)) return false;
        return currency.equals(that.currency);
    }

    @Override
    public int hashCode() {
        int result = accountNumber.hashCode();
        result = 31 * result + accountHolderName.hashCode();
        result = 31 * result + amount.hashCode();
        result = 31 * result + currency.hashCode();
        return result;
    }
}*/
