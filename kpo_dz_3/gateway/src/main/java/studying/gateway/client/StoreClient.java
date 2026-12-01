package studying.gateway.client;

import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import studying.gateway.dto.StoredSubmission;
import studying.gateway.exception.ApplicationErrorCode;

/** Клиент File Storing Service. */
public class StoreClient {
    private final RestClient restClient;
    private final RemoteCall call = new RemoteCall("File Storing Service",
            ApplicationErrorCode.STORE_UNAVAILABLE);

    /**
     * Создаёт клиент.
     *
     * @param client настроенный HTTP-клиент с адресом сервиса
     */
    public StoreClient(final RestClient client) {
        this.restClient = client;
    }

    /**
     * Сохраняет сдачу и файл.
     *
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param fileName имя файла
     * @param content байты файла
     * @return сохранённая сдача
     */
    public StoredSubmission save(final String studentName,
                                 final String assignmentId,
                                 final String fileName,
                                 final byte[] content) {
        final MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("studentName", studentName);
        body.add("assignmentId", assignmentId);
        body.add("file", new FileResource(content, fileName));
        return call.execute(() -> restClient.post()
                .uri("/submissions")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(StoredSubmission.class));
    }

    /**
     * Возвращает данные сдачи.
     *
     * @param id идентификатор сдачи
     * @return данные сдачи
     */
    public StoredSubmission get(final UUID id) {
        return call.execute(() -> restClient.get()
                .uri("/submissions/{id}", id)
                .retrieve()
                .body(StoredSubmission.class));
    }

    /**
     * Скачивает файл сдачи.
     *
     * @param id идентификатор сдачи
     * @return байты файла
     */
    public byte[] download(final UUID id) {
        return call.execute(() -> restClient.get()
                .uri("/submissions/{id}/file", id)
                .retrieve()
                .body(byte[].class));
    }
}
