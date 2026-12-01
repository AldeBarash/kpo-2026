package studying.gateway.client;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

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
import studying.gateway.dto.StoredSubmission;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Тесты клиента Store: сеть подменена, проверяем запросы и ошибки. */
@DisplayName("Клиент File Storing Service")
class StoreClientTest {
    private static final UUID ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String SUBMISSION_JSON = """
            {
              "id": "11111111-1111-1111-1111-111111111111",
              "studentName": "Анна",
              "assignmentId": "HW-1",
              "fileName": "a.zip",
              "sizeBytes": 3,
              "submittedAt": "2026-11-29T12:00:00Z"
            }""";
    private static final String NOT_FOUND_JSON = """
            {
              "code": "SUBMISSION_NOT_FOUND",
              "message": "нет такой сдачи",
              "timestamp": "2026-11-29T12:00:00Z"
            }""";

    private MockRestServiceServer server;
    private StoreClient client;

    @BeforeEach
    void setUp() {
        final RestClient.Builder builder =
                RestClient.builder().baseUrl("http://store");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new StoreClient(builder.build());
    }

    @DisplayName("save отправляет multipart с файлом и разбирает ответ")
    @Test
    void savesSubmission() {
        server.expect(requestTo("http://store/submissions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.MULTIPART_FORM_DATA))
                .andExpect(content().string(
                        containsString("filename=\"a.zip\"")))
                .andExpect(content().string(containsString("studentName")))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(SUBMISSION_JSON));

        final StoredSubmission result = client.save("Анна", "HW-1", "a.zip",
                new byte[] {1, 2, 3});

        assertEquals(ID, result.id());
        assertEquals("a.zip", result.fileName());
        server.verify();
    }

    @DisplayName("download возвращает байты файла")
    @Test
    void downloadsFile() {
        final byte[] bytes = {5, 6, 7};
        server.expect(requestTo("http://store/submissions/" + ID + "/file"))
                .andRespond(withSuccess(bytes,
                        MediaType.APPLICATION_OCTET_STREAM));

        assertArrayEquals(bytes, client.download(ID));
    }

    @DisplayName("404 от сервиса превращается в SUBMISSION_NOT_FOUND")
    @Test
    void mapsNotFound() {
        server.expect(requestTo("http://store/submissions/" + ID))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(NOT_FOUND_JSON));

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.get(ID));

        assertEquals(ApplicationErrorCode.SUBMISSION_NOT_FOUND, ex.getCode());
        assertEquals("нет такой сдачи", ex.getMessage());
    }

    @DisplayName("4xx без понятного тела превращается в INVALID_REQUEST")
    @Test
    void mapsUnreadableClientError() {
        server.expect(requestTo("http://store/submissions/" + ID))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).body("oops"));

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.get(ID));

        assertEquals(ApplicationErrorCode.INVALID_REQUEST, ex.getCode());
    }

    @DisplayName("5xx от сервиса превращается в STORE_UNAVAILABLE")
    @Test
    void mapsServerError() {
        server.expect(requestTo("http://store/submissions/" + ID))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.get(ID));

        assertEquals(ApplicationErrorCode.STORE_UNAVAILABLE, ex.getCode());
        assertTrue(ex.getMessage().contains("недоступен"));
    }

    @DisplayName("обрыв соединения превращается в STORE_UNAVAILABLE")
    @Test
    void mapsConnectionFailure() {
        server.expect(requestTo("http://store/submissions/" + ID))
                .andRespond(request -> {
                    throw new IOException("Connection refused");
                });

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.get(ID));

        assertEquals(ApplicationErrorCode.STORE_UNAVAILABLE, ex.getCode());
    }
}
