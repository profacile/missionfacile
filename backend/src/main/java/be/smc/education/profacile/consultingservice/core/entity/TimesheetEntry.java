package be.smc.education.profacile.consultingservice.core.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Individual entry in a timesheet
 */
@Entity
@Table(name = "timesheet_entries", indexes = {
    @Index(name = "idx_timesheet_entries_timesheet_id", columnList = "timesheet_id"),
    @Index(name = "idx_timesheet_entries_work_date", columnList = "work_date")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"timesheet"})
public class TimesheetEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotNull(message = "Timesheet is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timesheet_id", nullable = false)
    private Timesheet timesheet;

    @NotNull(message = "Work date is required")
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @NotNull
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "24.0")
    @Digits(integer = 2, fraction = 2)
    @Column(name = "hours_worked", nullable = false, precision = 4, scale = 2)
    private BigDecimal hoursWorked;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "days_worked", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal daysWorked = BigDecimal.ZERO;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Size(max = 255, message = "Task cannot exceed 255 characters")
    @Column(name = "task", length = 255)
    private String task;

    @Size(max = 100, message = "Project cannot exceed 100 characters")
    @Column(name = "project", length = 100)
    private String project;

    @Column(name = "is_overtime", nullable = false)
    @Builder.Default
    private Boolean isOvertime = false;

    @Column(name = "is_billable", nullable = false)
    @Builder.Default
    private Boolean isBillable = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}