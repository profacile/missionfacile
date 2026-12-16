/*
package be.smc.education.profacile.consultingservice.utils;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
public class TransferResponse {
    // Méthode pour vérifier si la réponse indique un succès
    private boolean success;
    private String message;
    private String transactionId; // ID de transaction si disponible
    private LocalDateTime transactionDate;
    private BigDecimal fees;
    private String errorCode;
    private BigDecimal amount; // ✅ NOUVEAU : Montant du transfert

    */
/**
     * Vérifie si la réponse indique un succès
     *//*

    public boolean isSuccess() {
        return success;
    }

    */
/**
     * Constructeur par défaut
     *//*

    public TransferResponse() {
    }

    */
/**
     * ✅ NOUVEAU : Constructeur pour un transfert réussi
     *//*

    public TransferResponse(String transactionId, BigDecimal amount, String message) {
        this.success = true;
        this.transactionId = transactionId;
        this.amount = amount;
        this.message = message;
        this.transactionDate = LocalDateTime.now();
    }

    */
/**
     * ✅ NOUVEAU : Constructeur pour un transfert échoué
     *//*

    public TransferResponse(String errorCode, String message, BigDecimal amount) {
        this.success = false;
        this.errorCode = errorCode;
        this.message = message;
        this.amount = amount;
        this.transactionDate = LocalDateTime.now();
    }

    */
/**
     * ✅ NOUVEAU : Méthode utilitaire pour créer une réponse de succès
     *//*

    public static TransferResponse success(String transactionId, BigDecimal amount, String message, BigDecimal fees) {
        TransferResponse response = new TransferResponse();
        response.setSuccess(true);
        response.setTransactionId(transactionId);
        response.setAmount(amount);
        response.setMessage(message);
        response.setFees(fees);
        response.setTransactionDate(LocalDateTime.now());
        return response;
    }

    */
/**
     * ✅ NOUVEAU : Méthode utilitaire pour créer une réponse d'erreur
     *//*

    public static TransferResponse error(String errorCode, String message, BigDecimal amount) {
        TransferResponse response = new TransferResponse();
        response.setSuccess(false);
        response.setErrorCode(errorCode);
        response.setMessage(message);
        response.setAmount(amount);
        response.setTransactionDate(LocalDateTime.now());
        return response;
    }

    @Override
    public String toString() {
        return "TransferResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", amount=" + amount +
                ", fees=" + fees +
                ", errorCode='" + errorCode + '\'' +
                ", transactionDate=" + transactionDate +
                '}';
    }
}*/
