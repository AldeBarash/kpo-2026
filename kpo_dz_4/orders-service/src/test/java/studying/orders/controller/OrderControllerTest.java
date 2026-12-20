package studying.orders.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.ShopOrder;
import studying.orders.exception.ApplicationErrorCode;
import studying.orders.exception.ApplicationException;
import studying.orders.service.OrderService;

/** Тесты HTTP-слоя: сервис подменён, ошибки идут через общий обработчик. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API заказов")
class OrderControllerTest {
    private static final String USER = OrderController.USER_HEADER;
    private static final UUID ID = UUID.randomUUID();
    private static final ShopOrder ORDER = new ShopOrder(ID, 1L,
            new BigDecimal("100"), "Кружка", OrderStatus.NEW,
            Instant.parse("2026-12-15T10:00:00Z"));

    @Mock
    private OrderService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("POST /orders создаёт заказ и возвращает 201 со статусом NEW")
    @Test
    void createsOrder() throws Exception {
        when(service.create(1L, new BigDecimal("100"), "Кружка"))
                .thenReturn(ORDER);
        mockMvc.perform(post("/orders")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 100, \"description\": "
                                + "\"Кружка\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.amount").value(100));
    }

    @DisplayName("ошибка валидации из сервиса превращается в 400")
    @Test
    void mapsValidationError() throws Exception {
        when(service.create(1L, new BigDecimal("100"), "Кружка"))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.VALIDATION_ERROR, "плохо"));
        mockMvc.perform(post("/orders")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 100, \"description\": "
                                + "\"Кружка\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @DisplayName("некорректный JSON в теле возвращает 400")
    @Test
    void rejectsBrokenJson() throws Exception {
        mockMvc.perform(post("/orders")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{amount"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("GET /orders возвращает список заказов")
    @Test
    void listsOrders() throws Exception {
        when(service.list(1L)).thenReturn(List.of(ORDER));
        mockMvc.perform(get("/orders").header(USER, "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID.toString()))
                .andExpect(jsonPath("$[0].description").value("Кружка"));
    }

    @DisplayName("GET /orders/{id} возвращает заказ со статусом")
    @Test
    void returnsOrder() throws Exception {
        when(service.get(1L, ID)).thenReturn(ORDER);
        mockMvc.perform(get("/orders/" + ID).header(USER, "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @DisplayName("GET /orders/{id} несуществующего заказа возвращает 404")
    @Test
    void mapsMissingOrder() throws Exception {
        when(service.get(1L, ID)).thenThrow(new ApplicationException(
                ApplicationErrorCode.ORDER_NOT_FOUND, "нет заказа"));
        mockMvc.perform(get("/orders/" + ID).header(USER, "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    @DisplayName("id заказа не в формате UUID возвращает 400")
    @Test
    void rejectsBadId() throws Exception {
        mockMvc.perform(get("/orders/abc").header(USER, "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @DisplayName("без заголовка X-User-Id возвращает 400")
    @Test
    void rejectsMissingHeader() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
