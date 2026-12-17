package be.smc.education.profacile.consultingservice.utils;


import be.smc.education.profacile.consultingservice.core.entity.enums.NotificationType;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class NotificationMetrics {

    @Autowired
    private MeterRegistry meterRegistry;

    private Counter emailsSent;
    private Counter pushSent;
    private Timer emailDeliveryTime;

    @PostConstruct
    public void init() {
        this.emailsSent = Counter.builder("notifications.emails.sent")
                .description("Nombre d'emails envoyés")
                .register(meterRegistry);

        this.pushSent = Counter.builder("notifications.push.sent")
                .description("Nombre de push notifications envoyées")
                .register(meterRegistry);

        this.emailDeliveryTime = Timer.builder("notifications.emails.delivery")
                .description("Temps de livraison des emails")
                .register(meterRegistry);
    }

    public void recordEmailSent(NotificationType type, boolean success) {
        emailsSent.increment(
        );
    }

    public void recordPushSent(NotificationType type, int deviceCount) {
        pushSent.increment(
        );
    }
}