package be.smc.education.profacile.consultingservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Application-specific configuration properties.
 */
@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class ApplicationProperties {

    private Integration integration = new Integration();
    private Mission mission = new Mission();
    private Application application = new Application();
    private Scheduling scheduling = new Scheduling();
    private Features features = new Features();
    private Kafka kafka = new Kafka();

    @Data
    public static class Integration {
        private UserService userService = new UserService();
        private NotificationService notificationService = new NotificationService();
        private PaymentService paymentService = new PaymentService();
        private Timeout timeout = new Timeout();
        private Retry retry = new Retry();
        private CircuitBreaker circuitBreaker = new CircuitBreaker();

        @Data
        public static class UserService {
            private String url = "http://localhost:8081";
        }

        @Data
        public static class NotificationService {
            private String url = "http://localhost:8082";
        }

        @Data
        public static class PaymentService {
            private String url = "http://localhost:8084";
        }

        @Data
        public static class Timeout {
            private int connection = 5000;
            private int read = 10000;
        }

        @Data
        public static class Retry {
            private int maxAttempts = 3;
        }

        @Data
        public static class CircuitBreaker {
            private boolean enabled = true;
        }
    }

    @Data
    public static class Mission {
        private boolean autoExpire = true;
        private int expirationDays = 30;
        private int maxApplicationsPerMission = 20;
        private boolean autoRejectExpired = true;
        private int minDurationDays = 1;
        private int maxDurationDays = 365;
    }

    @Data
    public static class Application {
        private int autoExpireDays = 7;
        private int maxPerConsultantPerDay = 5;
        private boolean requireCoverLetter = true;
    }

    @Data
    public static class Scheduling {
        private boolean enabled = true;
        private String cleanupSchedule = "0 2 * * *";
        private String expirationCheckSchedule = "0 1 * * *";
    }

    @Data
    public static class Features {
        private boolean autoMatching = true;
        private boolean aiRecommendations = false;
        private boolean advancedAnalytics = true;
    }

    @Data
    public static class Kafka {
        private boolean enabled = true;
        private boolean autoCreateTopics = true;
    }
}
