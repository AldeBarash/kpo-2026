package studying.gateway.client;

import org.springframework.core.io.ByteArrayResource;

/** Байты файла с именем, чтобы Spring отправил их как файл multipart. */
final class FileResource extends ByteArrayResource {
    private final String filename;

    FileResource(final byte[] content, final String fileName) {
        super(content);
        this.filename = fileName;
    }

    @Override
    public String getFilename() {
        return filename;
    }
}
