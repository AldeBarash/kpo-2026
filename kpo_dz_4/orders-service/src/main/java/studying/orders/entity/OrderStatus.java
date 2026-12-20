package studying.orders.entity;

/** Статус заказа. */
public enum OrderStatus {
    /** Заказ создан, оплата ещё идёт. */
    NEW,
    /** Оплата прошла успешно. */
    FINISHED,
    /** Оплата не удалась. */
    CANCELLED
}
