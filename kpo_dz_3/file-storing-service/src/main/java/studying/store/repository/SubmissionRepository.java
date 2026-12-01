package studying.store.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import studying.store.entity.Submission;

/** Хранилище записей о сдачах. */
public interface SubmissionRepository
        extends JpaRepository<Submission, UUID> {
}
