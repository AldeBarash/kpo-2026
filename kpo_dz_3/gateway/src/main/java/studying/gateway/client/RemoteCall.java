package studying.gateway.client;

import java.util.function.Supplier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import studying.gateway.dto.ApiError;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/**
 * Выполняет обращение к другому сервису. Ошибку клиента (4xx) передаёт
 * дальше с тем же кодом, а недоступность (нет соединения, таймаут, 5xx)
 * превращает в код "сервис недоступен".
 */
final class RemoteCall {
    private final String serviceName;
    private final ApplicationErrorCode unavailableCode;

    RemoteCall(final String name, final ApplicationErrorCode code) {
        this.serviceName = name;
        this.unavailableCode = code;
    }

    <T> T execute(final Supplier<T> action) {
        try {
            return action.get();
        } catch (HttpClientErrorException e) {
            throw clientError(e);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            throw new ApplicationException(unavailableCode,
                    "Сервис «" + serviceName
                            + "» недоступен, попробуйте позже", e);
        } catch (RestClientException e) {
            throw new ApplicationException(ApplicationErrorCode.INTERNAL_ERROR,
                    "Неожиданный ответ сервиса «" + serviceName + "»", e);
        }
    }

    private ApplicationException clientError(
            final HttpClientErrorException e) {
        final ApiError error = readError(e);
        if (error == null) {
            return new ApplicationException(
                    ApplicationErrorCode.INVALID_REQUEST,
                    "Сервис «" + serviceName + "» отклонил запрос (HTTP "
                            + e.getStatusCode().value() + ")", e);
        }
        return new ApplicationException(
                ApplicationErrorCode.fromName(error.code()),
                error.message(), e);
    }

    private static ApiError readError(final HttpClientErrorException e) {
        try {
            return e.getResponseBodyAs(ApiError.class);
        } catch (RestClientException ex) {
            return null;
        }
    }
}
