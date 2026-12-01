package studying.gateway.dto;

import java.time.Instant;

/**
 * Единый формат ошибки: так отвечают все три сервиса.
 *
 * @param code код ошибки
 * @param message понятное описание
 * @param timestamp время ошибки
 */
public record ApiError(String code, String message, Instant timestamp) {
}
