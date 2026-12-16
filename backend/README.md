# MissionFacile - Backend

Backend des missions et candidatures de consultants IT. Le nom technique du service reste `consulting-service` (API, Maven et Docker). Depuis la racine de ce depot, le code se trouve dans `missionfacile/backend/`.

# 🏢 Consulting Service - Complete Architecture

## 📋 Overview

The **Consulting Service** is a microservice that manages IT consulting missions and consultant applications for the Profacile B2B space. It follows the same architectural patterns as the Course Service, with clear separation between interfaces and implementations.

---

## 🗂️ Project Structure

```
consulting-service/
├── src/main/java/be/smc/education/profacile/consultingservice/
│   ├── ConsultingServiceApplication.java
│   │
│   ├── config/
│   │   ├── RestClientConfig.java           # RestTemplate configuration
│   │   ├── KafkaConfig.java                # Kafka topics & producers
│   │   ├── AsyncConfig.java                # Async task executors
│   │   ├── SchedulingConfig.java           # Scheduled tasks
│   │   ├── JpaAuditingConfig.java          # JPA auditing
│   │   ├── CacheConfig.java                # Caffeine cache
│   │   ├── SecurityConfig.java             # Spring Security + JWT
│   │   ├── OpenApiConfig.java              # Swagger/OpenAPI
│   │   ├── ValidationConfig.java           # Bean validation
│   │   ├── ApplicationProperties.java      # @ConfigurationProperties
│   │   └── CorsConfig.java                 # CORS configuration
│   │
│   ├── core/
│   │   ├── entity/
│   │   │   ├── Mission.java                # Main mission entity
│   │   │   ├── MissionApplication.java     # Consultant applications
│   │   │   └── enums/
│   │   │       ├── MissionStatus.java
│   │   │       ├── ApplicationStatus.java
│   │   │       ├── SeniorityLevel.java
│   │   │       └── WorkLocationType.java
│   │   │
│   │   ├── repository/
│   │   │   ├── MissionRepository.java
│   │   │   └── MissionApplicationRepository.java
│   │   │
│   │   ├── service/
│   │   │   ├── MissionService.java         # Interface
│   │   │   ├── MissionApplicationService.java
│   │   │   │
│   │   │   ├── impl/
│   │   │   │   ├── MissionServiceImpl.java # Implementation
│   │   │   │   └── MissionApplicationServiceImpl.java
│   │   │   │
│   │   │   └── client/                     # Microservice clients
│   │   │       ├── UserServiceClient.java           # Interface
│   │   │       ├── UserServiceClientImpl.java       # Implementation
│   │   │       ├── NotificationService.java         # Interface
│   │   │       ├── NotificationServiceImpl.java     # Implementation
│   │   │       ├── PaymentServiceClient.java        # Interface
│   │   │       ├── PaymentServiceClientImpl.java    # Implementation
│   │   │       ├── ConsultantInfo.java     # DTO
│   │   │       ├── CompanyInfo.java        # DTO
│   │   │       ├── UserInfo.java           # DTO
│   │   │       └── NotificationInfo.java   # DTO
│   │   │
│   │   ├── dto/
│   │   │   ├── records/
│   │   │   │   ├── MissionStatistics.java
│   │   │   │   ├── DomainStats.java
│   │   │   │   ├── CompanyMissionStats.java
│   │   │   │   ├── StatusCount.java
│   │   │   │   ├── DomainRateAnalysis.java
│   │   │   │   ├── MonthlyMissionReport.java
│   │   │   │   └── MissionTrendsAnalysis.java
│   │   │   │
│   │   │   ├── filter/
│   │   │   │   ├── MissionSearchFilters.java
│   │   │   │   └── ConsultantMissionFilters.java
│   │   │   │
│   │   │   ├── events/
│   │   │   │   ├── mission/
│   │   │   │   │   ├── MissionEvent.java
│   │   │   │   │   ├── MissionPublishedEvent.java
│   │   │   │   │   ├── ConsultantSelectedEvent.java
│   │   │   │   │   ├── MissionStartedEvent.java
│   │   │   │   │   ├── MissionCompletedEvent.java
│   │   │   │   │   └── MissionCancelledEvent.java
│   │   │   │   │
│   │   │   │   └── application/
│   │   │   │       ├── ApplicationEvent.java
│   │   │   │       ├── ApplicationSubmittedEvent.java
│   │   │   │       ├── ApplicationAcceptedEvent.java
│   │   │   │       ├── ApplicationSelectedEvent.java
│   │   │   │       └── ApplicationRejectedEvent.java
│   │   │   │
│   │   │   └── publisher/
│   │   │       ├── EventPublisher.java         # Interface
│   │   │       └── KafkaEventPublisher.java    # Implementation
│   │   │
│   │   └── exception/
│   │       ├── MissionNotFoundException.java
│   │       ├── MissionStateException.java
│   │       ├── MissionValidationException.java
│   │       ├── ApplicationNotFoundException.java
│   │       └── ApplicationStateException.java
│   │
│   ├── rest/
│   │   └── controller/
│   │       ├── MissionController.java
│   │       ├── MissionApplicationController.java
│   │       └── PublicMissionController.java
│   │
│   ├── scheduled/
│   │   └── MissionScheduledTasks.java
│   │
│   └── health/
│       ├── DatabaseHealthIndicator.java
│       └── KafkaHealthIndicator.java
│
└── src/main/resources/
    ├── application.properties              # Main config
    ├── application-dev.properties          # Development
    ├── application-docker.properties       # Docker
    ├── application-test.properties         # Testing
    ├── application-prod.properties         # Production
    └── db/migration/                       # Flyway migrations
        ├── V1__create_missions_table.sql
        └── V2__create_applications_table.sql
```

---

## 🎯 Key Design Patterns

### 1. **Interface-Implementation Separation**

All services follow the pattern:
- **Interface**: Defines the contract (e.g., `MissionService.java`)
- **Implementation**: Provides the logic (e.g., `MissionServiceImpl.java`)

**Benefits**:
- Easy to test with mocks
- Loose coupling
- Clear contracts
- Future-proof for alternative implementations

### 2. **Client Adapter Pattern**

Communication with other microservices uses dedicated client adapters:

```java
// Interface
public interface UserServiceClient {
    Optional<ConsultantInfo> getConsultantProfile(UUID consultantId);
    boolean isConsultantVerified(UUID consultantId);
}

// Implementation
@Component
public class UserServiceClientImpl implements UserServiceClient {
    private final RestTemplate restTemplate;
    // HTTP calls to user-service
}
```

**Benefits**:
- Centralized external communication
- Easy to mock in tests
- Circuit breaker integration point
- Clear API boundaries

### 3. **Event-Driven Architecture**

Uses Kafka for asynchronous communication:

```java
// Event publishing
eventPublisher.publishEvent(new MissionPublishedEvent(mission));

// Notification triggering
notificationService.notifyMissionPublished(mission);
```

---

## 🔄 Microservice Communication

### **User Service Client**

Communicates with User Service for:
- ✅ Consultant profile verification
- ✅ Company information retrieval
- ✅ User status validation
- ✅ Consultant rating updates

**Endpoints Used**:
```
GET  /api/users/{userId}/consultant-profile
GET  /api/companies/{companyId}
GET  /api/users/{userId}/consultant/verification-status
PUT  /api/users/{userId}/consultant/rating
```

### **Notification Service Client**

Sends notifications via Kafka:
- 📧 Mission published notifications
- 📧 Application received/accepted
- 📧 Consultant selection
- 📧 Mission start/completion

**Topics Used**:
```
notifications
mission.published
mission.application.submitted
mission.consultant.selected
```

### **Payment Service Client**

Handles financial transactions:
- 💳 Mission payment creation
- 💰 Consultant payout processing
- 📊 Payment status tracking
- ❌ Payment cancellation

**Endpoints Used**:
```
POST /api/payments
POST /api/payouts
GET  /api/payments/{id}/status
POST /api/payments/{id}/cancel
```

---

## 🗄️ Database Configuration

### **PostgreSQL Setup**

**Development/Test**: Port 5435
```
consulting_db_dev   -> postgres user
consulting_db_test  -> postgres user
```

**Docker**: Port 5432 (internal)
```
consulting_db_dev   -> consulting_service_user
consulting_db_test  -> consulting_service_user
consulting_db_prod  -> consulting_service_user
```

**Production**: Environment variables
```
DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD
```

### **Flyway Migrations**

Located in `src/main/resources/db/migration/`:
- `V1__create_missions_table.sql`
- `V2__create_applications_table.sql`
- `V3__create_indexes.sql`
- etc.

---

## ⚙️ Configuration Highlights

### **Service URLs** (application.properties)

```properties
# Integration with other services
app.integration.user-service.url=http://localhost:8081/user-service
app.integration.notification-service.url=http://localhost:8082/notification-service
app.integration.payment-service.url=http://localhost:8084/payment-service

# Timeouts
app.integration.timeout.connection=5000
app.integration.timeout.read=10000

# Retry
app.integration.retry.max-attempts=3
app.integration.circuit-breaker.enabled=true
```

### **Kafka Topics**

```properties
# Produced by Consulting Service
kafka.topics.mission-published=mission.published
kafka.topics.mission-consultant-selected=mission.consultant.selected
kafka.topics.mission-started=mission.started
kafka.topics.mission-completed=mission.completed

# Consumed from other services
kafka.topics.user-registered=user.registered
kafka.topics.company-verified=company.verified
kafka.topics.payment-completed=payment.completed
```

---

## 🚀 Running the Service

### **Development Mode**

```bash
# Start PostgreSQL + Kafka
docker-compose -f docker-compose-kafka.yml up -d

# Start consulting service
cd consulting-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Access Points**:
- API: http://localhost:8085/consulting-service/api
- Swagger: http://localhost:8085/consulting-service/swagger-ui.html
- Actuator: http://localhost:8085/consulting-service/actuator/health

### **Docker Mode**

```bash
docker-compose up -d
```

**Internal URLs** (within Docker network):
- http://consulting-service:8085/consulting-service/api

---

## 🧪 Testing

### **Unit Tests**
```bash
mvn test -P unit-tests
```

### **Integration Tests**
```bash
mvn verify -P integration-tests
```

**Test Profile**: Uses `consulting_db_test` database on port 5435

---

## 📊 Monitoring & Health

### **Actuator Endpoints**

```
GET /actuator/health          # Overall health
GET /actuator/health/db       # Database health
GET /actuator/health/kafka    # Kafka health
GET /actuator/metrics         # Application metrics
GET /actuator/prometheus      # Prometheus metrics
```

### **Custom Health Indicators**

- `DatabaseHealthIndicator`: Checks PostgreSQL connectivity
- `KafkaHealthIndicator`: Verifies Kafka connection

---

## 🔐 Security

### **JWT Validation**
- Tokens issued by User Service
- Validated by Consulting Service
- Shared secret key configuration

### **Authorization**
```java
@PreAuthorize("hasRole('ADMIN')")  // Admin only
@PreAuthorize("hasRole('CONSULTANT') or hasRole('ADMIN')")
```

---

## 📈 Key Features

### **Mission Management**
- ✅ CRUD operations with validation
- ✅ Workflow state machine (DRAFT → OPEN → SELECTED → IN_PROGRESS → COMPLETED)
- ✅ Auto-expiration of old missions
- ✅ Featured/Urgent flagging

### **Application Management**
- ✅ Consultant applications to missions
- ✅ Company selection process
- ✅ Auto-rejection of non-selected applications
- ✅ Application status tracking

### **Search & Filtering**
- ✅ Advanced search by domain, skills, location
- ✅ Consultant-specific eligible missions
- ✅ Company mission history
- ✅ Keyword search

### **Analytics & Reports**
- ✅ Global statistics
- ✅ Domain-specific metrics
- ✅ Monthly reports
- ✅ Trend analysis

---

## 🔄 Integration Flow Example

### **Mission Publication Flow**

```
1. Company creates mission (DRAFT)
   ↓
2. Company publishes mission
   → MissionServiceImpl.publishMission()
   → Event: MissionPublishedEvent
   → Kafka: mission.published topic
   ↓
3. Notification Service consumes event
   → Sends emails to eligible consultants
   ↓
4. User Service filters consultants by skills
   ↓
5. Consultants receive notification
```

### **Consultant Selection Flow**

```
1. Consultant applies to mission
   → ApplicationSubmittedEvent
   ↓
2. Notification to company
   → NotificationService.notifyNewApplication()
   ↓
3. Company selects consultant
   → MissionServiceImpl.selectConsultant()
   → ConsultantSelectedEvent
   ↓
4. Notification to selected consultant
   → NotificationService.notifyConsultantOfSelection()
   ↓
5. Payment Service creates contract
   → PaymentServiceClient.createMissionPayment()
```

---

## 🛠️ Technology Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.5.4 |
| Database | PostgreSQL 16 |
| Messaging | Apache Kafka |
| Cache | Caffeine |
| API Docs | Swagger/OpenAPI |
| Build Tool | Maven |
| Migrations | Flyway |
| Testing | JUnit 5, TestContainers |

---

## 📦 Maven Dependencies

```xml
<!-- Core Spring Boot -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Data & JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>

<!-- Kafka -->
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>

<!-- Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Actuator & Monitoring -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

---

## ✅ Checklist for Deployment

- [ ] Database created and migrated
- [ ] Kafka cluster accessible
- [ ] Environment variables configured
- [ ] JWT secret configured
- [ ] Service URLs configured
- [ ] Flyway migrations executed
- [ ] Health checks passing
- [ ] Integration tests passing

---

## 🎓 Best Practices Implemented

1. **Separation of Concerns**: Interfaces vs Implementations
2. **Single Responsibility**: Each class has one clear purpose
3. **Dependency Injection**: Constructor injection everywhere
4. **Event-Driven**: Async communication via Kafka
5. **Circuit Breaker**: Resilient external service calls
6. **Caching**: Caffeine for performance
7. **Monitoring**: Actuator + Prometheus metrics
8. **Documentation**: Swagger/OpenAPI
9. **Testing**: Unit + Integration tests
10. **Configuration**: Profile-based properties

---

**🎉 The Consulting Service is now complete and ready for integration!**
