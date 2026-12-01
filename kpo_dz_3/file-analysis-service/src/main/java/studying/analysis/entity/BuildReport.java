package studying.analysis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Отчёт о проверке одной сдачи: статус, флаг успеха и детали. */
@Entity
@Table(name = "build_reports")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BuildReport {
    /** Разделитель строк в поле деталей. */
    public static final String DETAILS_SEPARATOR = "\n";

    private static final int STATUS_LENGTH = 20;
    private static final int DETAILS_LENGTH = 4000;

    @Id
    private UUID id;

    @Column(name = "submission_id", nullable = false, unique = true)
    private UUID submissionId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "assignment_id", nullable = false)
    private String assignmentId;

    @Column(nullable = false)
    private boolean success;

    @Column(nullable = false, length = STATUS_LENGTH)
    private String status;

    @Column(nullable = false, length = DETAILS_LENGTH)
    private String details;

    @Column(name = "analyzed_at", nullable = false)
    private Instant analyzedAt;
}
