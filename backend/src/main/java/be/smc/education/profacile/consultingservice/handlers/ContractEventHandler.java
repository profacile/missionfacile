package be.smc.education.profacile.consultingservice.handlers;


import be.smc.education.profacile.consultingservice.core.dto.events.*;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event handler for contract-related events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ContractEventHandler {

    private final NotificationService notificationService;

    @EventListener
    @Async
    public void handleContractCreated(ContractCreatedEvent event) {
        log.info("Handling ContractCreated event for contract: {}", event.getContractId());
        
        // Notification to company
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "CONTRACT_CREATED",
            Map.of(
                "contractId", event.getContractId(),
                "missionId", event.getMissionId(),
                "consultantId", event.getConsultantId(),
                "startDate", event.getStartDate(),
                "endDate", event.getEndDate()
            )
        );

        // Notification to consultant
        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "CONTRACT_CREATED_CONSULTANT",
            Map.of(
                "contractId", event.getContractId(),
                "missionId", event.getMissionId(),
                "startDate", event.getStartDate(),
                "dailyRate", event.getDailyRate()
            )
        );

        // Push notifications
        notificationService.sendPushNotification(
            event.getCompanyId(),
            "Contract created",
            "Contract has been created for the mission"
        );

        notificationService.sendPushNotification(
            event.getConsultantId(),
            "Contract created",
            "Your contract is ready. Please review and sign."
        );
    }

    @EventListener
    @Async
    public void handleContractSigned(ContractSignedEvent event) {
        log.info("Handling ContractSigned event for contract: {}", event.getContractId());
        
        // Notification to company
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "CONTRACT_SIGNED",
            Map.of(
                "contractId", event.getContractId(),
                "signedBy", event.getSignedBy(),
                "signedAt", event.getSignedAt()
            )
        );

        // Notification to consultant
        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "CONTRACT_SIGNED_CONSULTANT",
            Map.of(
                "contractId", event.getContractId(),
                "signedAt", event.getSignedAt()
            )
        );
    }

    @EventListener
    @Async
    public void handleContractStarted(ContractStartedEvent event) {
        log.info("Handling ContractStarted event for contract: {}", event.getContractId());
        
        // Notification to both parties
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "CONTRACT_STARTED",
            Map.of(
                "contractId", event.getContractId(),
                "startedAt", event.getStartedAt()
            )
        );

        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "CONTRACT_STARTED_CONSULTANT",
            Map.of(
                "contractId", event.getContractId(),
                "startedAt", event.getStartedAt()
            )
        );
    }

    @EventListener
    @Async
    public void handleContractCompleted(ContractCompletedEvent event) {
        log.info("Handling ContractCompleted event for contract: {}", event.getContractId());
        
        // Notification to company with rating request
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "CONTRACT_COMPLETED",
            Map.of(
                "contractId", event.getContractId(),
                "completedAt", event.getCompletedAt(),
                "totalDaysWorked", event.getTotalDaysWorked(),
                "totalAmount", event.getTotalAmount(),
                "consultantId", event.getConsultantId()
            )
        );

        // Notification to consultant
        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "CONTRACT_COMPLETED_CONSULTANT",
            Map.of(
                "contractId", event.getContractId(),
                "completedAt", event.getCompletedAt(),
                "totalAmount", event.getTotalAmount()
            )
        );

        // Push notification for rating
        notificationService.sendPushNotification(
            event.getCompanyId(),
            "Contract completed",
            "Please rate your experience with the consultant!"
        );
    }

    @EventListener
    @Async
    public void handleContractCancelled(ContractCancelledEvent event) {
        log.info("Handling ContractCancelled event for contract: {}", event.getContractId());
        
        // Notification to both parties
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "CONTRACT_CANCELLED",
            Map.of(
                "contractId", event.getContractId(),
                "reason", event.getReason(),
                "cancelledAt", event.getCancelledAt()
            )
        );

        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "CONTRACT_CANCELLED_CONSULTANT",
            Map.of(
                "contractId", event.getContractId(),
                "reason", event.getReason(),
                "cancelledAt", event.getCancelledAt()
            )
        );
    }
}