package studying.payments.config;

/** Названия топиков Kafka. */
public final class Topics {
    /** Orders → Payments: запросы на оплату заказа. */
    public static final String PAYMENT_REQUESTS = "payment.requests";

    /** Payments → Orders: результаты оплаты. */
    public static final String PAYMENT_RESULTS = "payment.results";

    private Topics() {
    }
}
