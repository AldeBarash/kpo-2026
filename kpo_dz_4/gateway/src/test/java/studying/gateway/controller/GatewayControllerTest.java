package studying.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;
import studying.gateway.service.RoutingService;

/** Тесты HTTP-слоя Gateway: маршрутизация подменена. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API Gateway")
class GatewayControllerTest {
    @Mock
    private RoutingService routing;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new GatewayController(routing))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("запрос пересылается, ответ сервиса возвращается как есть")
    @Test
    void forwardsRequest() throws Exception {
        when(routing.forward(eq(HttpMethod.GET), eq("/orders"), isNull(),
                eq("1"), isNull(), any(byte[].class)))
                .thenReturn(ResponseEntity.ok(
                        "[]".getBytes(StandardCharsets.UTF_8)));
        mockMvc.perform(get("/orders").header("X-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @DisplayName("недоступный сервис превращается в 503 с кодом ошибки")
    @Test
    void mapsUnavailableService() throws Exception {
        when(routing.forward(eq(HttpMethod.GET), eq("/accounts/balance"),
                isNull(), eq("1"), isNull(), any(byte[].class)))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.SERVICE_UNAVAILABLE,
                        "недоступен"));
        mockMvc.perform(get("/accounts/balance").header("X-User-Id", "1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SERVICE_UNAVAILABLE"));
    }
}
