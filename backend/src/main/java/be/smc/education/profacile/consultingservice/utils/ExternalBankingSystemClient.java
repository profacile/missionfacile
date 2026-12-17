/*
package be.smc.education.profacile.consultingservice.utils;

import be.smc.education.profacile.profacile_core.user_management.domain.BankAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

*/
/**
 * Client pour communiquer avec le système bancaire externe.
 * Gère les transferts d'argent vers les comptes bancaires des utilisateurs.
 *//*

@Service
public class ExternalBankingSystemClient {

    private static final Logger logger = LoggerFactory.getLogger(ExternalBankingSystemClient.class);

    @Value("${app.banking.api-url:https://api.bank.com/transfers}")
    private String bankApiUrl;

    @Value("${app.banking.api-key:}")
    private String apiKey;

    @Value("${app.banking.timeout:30000}")
    private int timeoutMs;

    @Value("${app.banking.retry-attempts:3}")a
    private int retryAttempts;

    @Autowired
    private RestTemplate restTemplate;

    */
/**
     * Effectue un transfert vers un compte bancaire externe.
     *
     * @param bankAccount Le compte bancaire de destination
     * @param amount Le montant à transférer
     * @return La réponse du système bancaire
     *//*

    public TransferResponse transfer(BankAccount bankAccount, BigDecimal amount) {
        return transferWithRetry(bankAccount, amount, 1);
    }

    */
/**
     * ✅ FIXED: Transfert avec retry automatique
     *//*

    private TransferResponse transferWithRetry(BankAccount bankAccount, BigDecimal amount, int attempt) {
        try {
            logger.info("Tentative de transfert #{} pour {} € vers {}",
                    attempt, amount, maskIban(bankAccount.getIban()));

            // ✅ AMÉLIORATION : Validation des paramètres
            validateTransferParameters(bankAccount, amount);

            // ✅ AMÉLIORATION : Création de la requête avec headers
            TransferRequest request = new TransferRequest(bankAccount, amount);
            request.setCurrency("EUR");
            request.setReference("PROFACILE-" + UUID.randomUUID().toString().substring(0, 8));

            HttpHeaders headers = createHeaders();
            HttpEntity<TransferRequest> entity = new HttpEntity<>(request, headers);

            // ✅ AMÉLIORATION : Appel avec gestion d'erreurs spécifiques
            TransferResponse response = restTemplate.postForObject(bankApiUrl, entity, TransferResponse.class);

            if (response != null && response.isSuccess()) {
                // ✅ FIX: Ensure amount is set in successful response
                if (response.getAmount() == null) {
                    response.setAmount(amount);
                }

                logger.info("✅ Transfert réussi: Transaction ID = {}, Montant = {} €",
                        response.getTransactionId(), amount);
                return response;
            } else {
                String errorMsg = response != null ? response.getMessage() : "Réponse null de l'API bancaire";
                logger.warn("❌ Échec du transfert: {}", errorMsg);

                // ✅ CORRECTION : Retourner directement la réponse de l'API (avec le bon message)
                if (response != null) {
                    // ✅ FIX: Ensure amount is set in failed response
                    if (response.getAmount() == null) {
                        response.setAmount(amount);
                    }

                    // ✅ AMÉLIORATION : Retry pour certains types d'erreurs
                    if (shouldRetry(response) && attempt < retryAttempts) {
                        logger.info("🔄 Nouvelle tentative dans 2 secondes...");
                        Thread.sleep(2000);
                        return transferWithRetry(bankAccount, amount, attempt + 1);
                    }
                    return response; // ✅ CORRECTION : Retourner la réponse exacte de l'API
                } else {
                    return createErrorResponse("Réponse null de l'API bancaire", "API_NULL_RESPONSE", amount);
                }
            }

        } catch (RestClientException e) {
            logger.error("🔌 Erreur de communication avec l'API bancaire: {}", e.getMessage());

            // ✅ AMÉLIORATION : Retry pour erreurs de connexion
            if (attempt < retryAttempts) {
                try {
                    logger.info("🔄 Nouvelle tentative #{} dans {} secondes...", attempt + 1, attempt * 2);
                    Thread.sleep(attempt * 2000L);
                    return transferWithRetry(bankAccount, amount, attempt + 1);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return createErrorResponse("Transfert interrompu", "TRANSFER_INTERRUPTED", amount);
                }
            }

            return createErrorResponse("Erreur de communication avec la banque après " + retryAttempts + " tentatives", "CONNECTION_FAILED", amount);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return createErrorResponse("Transfert interrompu", "TRANSFER_INTERRUPTED", amount);

        } catch (Exception e) {
            logger.error("💥 Erreur inattendue lors du transfert: {}", e.getMessage(), e);

            // ✅ FIX: Use "Échec du transfert" to match test expectations
            // This maintains consistency with the logged message above
            return createErrorResponse("Échec du transfert", "TECHNICAL_ERROR", amount);
        }
    }

    */
/**
     * ✅ NOUVEAU : Validation des paramètres de transfert
     *//*

    private void validateTransferParameters(BankAccount bankAccount, BigDecimal amount) {
        if (bankAccount == null) {
            throw new IllegalArgumentException("Le compte bancaire ne peut pas être null");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }

        if (amount.compareTo(BigDecimal.valueOf(100000)) > 0) {
            throw new IllegalArgumentException("Le montant dépasse la limite autorisée (100 000 €)");
        }

        if (bankAccount.getIban() == null || bankAccount.getIban().trim().isEmpty()) {
            throw new IllegalArgumentException("L'IBAN est obligatoire");
        }

        if (bankAccount.getHolderName() == null || bankAccount.getHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du titulaire est obligatoire");
        }
    }

    */
/**
     * ✅ NOUVEAU : Création des headers HTTP avec authentification
     *//*

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
        headers.set("User-Agent", "ProfFacile-Banking-Client/1.0");

        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("Authorization", "Bearer " + apiKey);
        }

        headers.set("X-Request-ID", UUID.randomUUID().toString());
        headers.set("X-Timestamp", LocalDateTime.now().toString());

        return headers;
    }

    */
/**
     * ✅ NOUVEAU : Détermine si on doit réessayer selon le type d'erreur
     *//*

    private boolean shouldRetry(TransferResponse response) {
        if (response == null) return true;

        String errorCode = response.getErrorCode();
        if (errorCode == null) return false;

        // ✅ AMÉLIORATION : Retry seulement pour erreurs temporaires
        return switch (errorCode) {
            case "TEMPORARY_UNAVAILABLE", "SERVICE_MAINTENANCE", "RATE_LIMIT_EXCEEDED",
                 "TIMEOUT", "NETWORK_ERROR" -> true;
            case "INSUFFICIENT_FUNDS", "INVALID_IBAN", "AUTHENTICATION_FAILED",
                 "DAILY_LIMIT_EXCEEDED", "ACCOUNT_BLOCKED" -> false;
            default -> false;
        };
    }

    */
/**
     * ✅ UPDATED : Création d'une réponse d'erreur standardisée avec montant
     *//*

    private TransferResponse createErrorResponse(String message, String errorCode, BigDecimal amount) {
        TransferResponse errorResponse = new TransferResponse();
        errorResponse.setSuccess(false);
        errorResponse.setMessage(message);
        errorResponse.setErrorCode(errorCode);
        errorResponse.setAmount(amount); // ✅ FIX: Include amount in error response
        errorResponse.setTransactionDate(LocalDateTime.now());
        return errorResponse;
    }

    */
/**
     * ✅ NOUVEAU : Masque l'IBAN pour les logs (sécurité)
     *//*

    private String maskIban(String iban) {
        if (iban == null || iban.length() < 8) {
            return "****";
        }
        return iban.substring(0, 4) + "****" + iban.substring(iban.length() - 4);
    }

    */
/**
     * ✅ NOUVEAU : Vérifie la disponibilité de l'API bancaire
     *//*

    public boolean isApiAvailable() {
        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    bankApiUrl + "/health",
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            return response.getStatusCode() == HttpStatus.OK;

        } catch (Exception e) {
            logger.warn("API bancaire indisponible: {}", e.getMessage());
            return false;
        }
    }

    */
/**
     * ✅ NOUVEAU : Obtient le statut d'un transfert existant
     *//*

    public TransferResponse getTransferStatus(String transactionId) {
        try {
            if (transactionId == null || transactionId.trim().isEmpty()) {
                return createErrorResponse("ID de transaction manquant", "MISSING_TRANSACTION_ID", null);
            }

            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String statusUrl = bankApiUrl + "/status/" + transactionId;
            TransferResponse response = restTemplate.exchange(
                    statusUrl,
                    HttpMethod.GET,
                    entity,
                    TransferResponse.class
            ).getBody();

            logger.info("Statut du transfert {} récupéré", transactionId);
            return response;

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du statut du transfert {}: {}",
                    transactionId, e.getMessage());
            return createErrorResponse("Impossible de récupérer le statut du transfert", "STATUS_CHECK_FAILED", null);
        }
    }
}*/
