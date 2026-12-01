package studying.gateway.client;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Тесты клиента Analyze: сеть подменена, проверяем запросы и ошибки. */
@DisplayName("Клиент File Analysis Service")
class AnalysisClientTest {
    private static final UUID ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String REPORT_JSON = """
            {
              "submissionId": "11111111-1111-1111-1111-111111111111",
              "studentName": "Анна",
              "assignmentId": "HW-1",
              "success": true,
              "status": "SUCCESS",
              "details": ["[OK] a", "[OK] b"],
              "analyzedAt": "2026-11-29T12:00:00Z"
            }""";
    private static final String SUMMARY_JSON = """
            {
              "assignmentId": "HW-1",
              "total": 1,
              "successful": 1,
              "failed": 0,
              "reports": [
                {
                  "submissionId": "11111111-1111-1111-1111-111111111111",
                  "studentName": "Анна",
                  "assignmentId": "HW-1",
                  "success": true,
                  "status": "SUCCESS",
                  "details": ["[OK] a"],
                  "analyzedAt": "2026-11-29T12:00:00Z"
                }
              ]
            }""";
    private static final String NOT_FOUND_JSON = """
            {
              "code": "REPORT_NOT_FOUND",
              "message": "нет отчёта",
              "timestamp": "2026-11-29T12:00:00Z"
            }""";

    private MockRestServiceServer server;
    private AnalysisClient client;

    @BeforeEach
    void setUp() {
        final RestClient.Builder builder =
                RestClient.builder().baseUrl("http://analysis");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new AnalysisClient(builder.build());
    }

    @DisplayName("analyze отправляет файл и метаданные, разбирает отчёт")
    @Test
    void analyzesFile() {
        server.expect(requestTo("http://analysis/analyses"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.MULTIPART_FORM_DATA))
                .andExpect(content().string(
                        containsString("name=\"submissionId\"")))
                .andExpect(content().string(
                        containsString("filename=\"submission\"")))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(REPORT_JSON));

        final AnalysisReport report = client.analyze(ID, "Анна", "HW-1",
                new byte[] {1, 2, 3});

        assertTrue(report.success());
        assertEquals("SUCCESS", report.status());
        assertEquals(2, report.details().size());
        server.verify();
    }

    @DisplayName("getReport: 404 превращается в REPORT_NOT_FOUND")
    @Test
    void mapsMissingReport() {
        server.expect(requestTo("http://analysis/reports/" + ID))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(NOT_FOUND_JSON));

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.getReport(ID));

        assertEquals(ApplicationErrorCode.REPORT_NOT_FOUND, ex.getCode());
    }

    @DisplayName("listByAssignment разбирает отчёты и сводку")
    @Test
    void listsByAssignment() {
        server.expect(requestTo("http://analysis/assignments/HW-1/reports"))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(SUMMARY_JSON));

        final AssignmentReports result = client.listByAssignment("HW-1");

        assertEquals(1, result.total());
        assertEquals(1, result.successful());
        assertEquals(1, result.reports().size());
    }

    @DisplayName("обрыв соединения превращается в ANALYSIS_UNAVAILABLE")
    @Test
    void mapsConnectionFailure() {
        server.expect(requestTo("http://analysis/reports/" + ID))
                .andRespond(request -> {
                    throw new IOException("Connection refused");
                });

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.getReport(ID));

        assertEquals(ApplicationErrorCode.ANALYSIS_UNAVAILABLE, ex.getCode());
    }
}
