package studying.analysis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.analysis.check.Zips;
import studying.analysis.entity.BuildReport;
import studying.analysis.repository.BuildReportRepository;

/** Анализ вместе с настоящей (H2) базой данных. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Анализ сдач вместе с базой данных")
class AnalysisServiceIntegrationTest {
    @DisplayName("повторный анализ заменяет отчёт, а не добавляет второй")
    @Test
    void reanalysisReplacesReport(
            @Autowired final AnalysisService service,
            @Autowired final BuildReportRepository repository) {
        final UUID submissionId = UUID.randomUUID();
        final byte[] good = Zips.zip(
                "build.gradle", "",
                "src/main/java/App.java", "class App { void main() { } }");

        final BuildReport first = service.analyze(submissionId, "Анна",
                "HW-flow", new byte[0]);
        final BuildReport second = service.analyze(submissionId, "Анна",
                "HW-flow", good);

        assertFalse(first.isSuccess());
        assertTrue(second.isSuccess());
        assertEquals(first.getId(), second.getId());
        final List<BuildReport> all = repository
                .findByAssignmentIdOrderByAnalyzedAtAsc("HW-flow");
        assertEquals(1, all.size());
        assertTrue(all.get(0).isSuccess());
    }
}
