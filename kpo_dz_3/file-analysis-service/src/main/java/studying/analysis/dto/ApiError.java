package studying.analysis.dto;

import java.time.Instant;

/**
 * Единый формат ошибки для клиента.
 *
 * @param code код ошибки
 * @param message понятное описание
 * @param timestamp время ошибки
 */
public record ApiError(String code, String message, Instant timestamp) {
}
