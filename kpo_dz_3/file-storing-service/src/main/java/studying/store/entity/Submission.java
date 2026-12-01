package studying.store.entity;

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

/** Сдача: кто, когда и по какому заданию отправил файл. */
@Entity
@Table(name = "submissions")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Submission {
    @Id
    private UUID id;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "assignment_id", nullable = false)
    private String assignmentId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;
}
