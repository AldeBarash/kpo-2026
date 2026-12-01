package studying.store.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import studying.store.dto.SubmissionResponse;
import studying.store.entity.Submission;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;
import studying.store.service.SubmissionService;

/** REST API хранилища сдач. */
@RestController
@RequestMapping("/submissions")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService service;

    /**
     * Принимает файл и метаданные сдачи.
     *
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param file файл с исходниками
     * @return данные созданной сдачи
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResponse> create(
            @RequestParam("studentName") final String studentName,
            @RequestParam("assignmentId") final String assignmentId,
            @RequestParam("file") final MultipartFile file) {
        final Submission saved = service.save(studentName, assignmentId,
                file.getOriginalFilename(), readBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SubmissionResponse.from(saved));
    }

    /**
     * Возвращает данные о сдаче.
     *
     * @param id идентификатор сдачи
     * @return данные сдачи
     */
    @GetMapping("/{id}")
    public SubmissionResponse get(@PathVariable("id") final UUID id) {
        return SubmissionResponse.from(service.get(id));
    }

    /**
     * Отдаёт файл сдачи.
     *
     * @param id идентификатор сдачи
     * @return содержимое файла
     */
    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> download(
            @PathVariable("id") final UUID id) {
        final Submission submission = service.get(id);
        final ContentDisposition disposition = ContentDisposition
                .attachment()
                .filename(submission.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(service.loadContent(submission));
    }

    private static byte[] readBytes(final MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new ApplicationException(
                    ApplicationErrorCode.FILE_STORAGE_ERROR,
                    "Не удалось прочитать загруженный файл", e);
        }
    }
}
