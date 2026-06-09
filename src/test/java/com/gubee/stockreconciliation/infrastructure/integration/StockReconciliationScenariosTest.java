package com.gubee.stockreconciliation.infrastructure.integration;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@DisplayName("Stock Reconciliation Scenarios Tests")
class StockReconciliationScenariosTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Scenario 1: Initial stock adjustment")
    void scenario1_AjusteInicial() throws Exception {
        var eventRequest = EventRequest.builder()
            .eventId("evt-001")
            .type(EventType.STOCK_ADJUSTED)
            .occurredAt(Instant.now())
            .accountId("account-001")
            .sku("ABC-123")
            .available(10)
            .reason("initial_adjustment")
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(eventRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        mockMvc.perform(get("/stocks/account-001/ABC-123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    @Test
    @DisplayName("Scenario 2: Order reduces stock")
    void scenario2_PedidoBaixaEstoque() throws Exception {
        var setupRequest = EventRequest.builder()
            .eventId("evt-setup-1")
            .type(EventType.STOCK_ADJUSTED)
            .occurredAt(Instant.now())
            .accountId("account-002")
            .sku("ABC-124")
            .available(10)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(setupRequest)))
            .andExpect(status().isOk());

        var orderRequest = EventRequest.builder()
            .eventId("evt-002")
            .type(EventType.ORDER_CREATED)
            .occurredAt(Instant.now().plusSeconds(1))
            .accountId("account-002")
            .sku("ABC-124")
            .marketplace("ML")
            .externalOrderId("ML-123")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(orderRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        mockMvc.perform(get("/stocks/account-002/ABC-124"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(8));
    }

    @Test
    @DisplayName("Scenario 3: Order cancellation returns stock")
    void scenario3_CancelamentoDevolveEstoque() throws Exception {
        String accountId = "account-003";
        String sku = "ABC-125";

        setupStock(accountId, sku, 10, "evt-setup-3");

        createOrder(accountId, sku, "ML", "ML-999", 2, "evt-order-3");

        var cancelRequest = EventRequest.builder()
            .eventId("evt-cancel-3")
            .type(EventType.ORDER_CANCELLED)
            .occurredAt(Instant.now().plusSeconds(2))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-999")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cancelRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    @Test
    @DisplayName("Scenario 4: Idempotency by eventId")
    void scenario4_IdempotenciaPorEventId() throws Exception {
        String accountId = "account-004";
        String sku = "ABC-126";
        String eventId = "evt-idempotent";

        var request = EventRequest.builder()
            .eventId(eventId)
            .type(EventType.STOCK_ADJUSTED)
            .occurredAt(Instant.now())
            .accountId(accountId)
            .sku(sku)
            .available(10)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.IGNORED.name()))
            .andExpect(jsonPath("$.message").value("Event already processed"));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    @Test
    @DisplayName("Scenario 5: Duplicate cancellation")
    void scenario5_CancelamentoDuplicado() throws Exception {
        String accountId = "account-005";
        String sku = "ABC-127";

        setupStock(accountId, sku, 10, "evt-setup-5");
        createOrder(accountId, sku, "ML", "ML-555", 2, "evt-order-5");

        var cancelRequest1 = EventRequest.builder()
            .eventId("evt-cancel-1-5")
            .type(EventType.ORDER_CANCELLED)
            .occurredAt(Instant.now().plusSeconds(2))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-555")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cancelRequest1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        var cancelRequest2 = EventRequest.builder()
            .eventId("evt-cancel-2-5")
            .type(EventType.ORDER_CANCELLED)
            .occurredAt(Instant.now().plusSeconds(3))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-555")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cancelRequest2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.DUPLICATE_LOGICAL.name()));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    @Test
    @DisplayName("Scenario 6: Cancellation before order (out of order)")
    void scenario6_CancelamentoAntesDoPedido() throws Exception {
        String accountId = "account-006";
        String sku = "ABC-128";

        setupStock(accountId, sku, 10, "evt-setup-6");

        var cancelRequest = EventRequest.builder()
            .eventId("evt-cancel-6")
            .type(EventType.ORDER_CANCELLED)
            .occurredAt(Instant.now().plusSeconds(1))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-777")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cancelRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PENDING.name()));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));

        createOrder(accountId, sku, "ML", "ML-777", 2, "evt-order-6");

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    @Test
    @DisplayName("Scenario 7: Concurrency on same SKU")
    void scenario7_ConcorrenciaNoMesmoSku() throws Exception {
        String accountId = "account-007";
        String sku = "ABC-129";

        setupStock(accountId, sku, 5, "evt-setup-7");

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(10);

        for (int i = 0; i < 10; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    var request = EventRequest.builder()
                        .eventId("evt-concurrent-" + index)
                        .type(EventType.ORDER_CREATED)
                        .occurredAt(Instant.now().plusMillis(100))
                        .accountId(accountId)
                        .sku(sku)
                        .marketplace("ML")
                        .externalOrderId("ML-concurrent-" + index)
                        .quantity(1)
                        .build();

                    mockMvc.perform(post("/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(request)))
                        .andExpect(status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(0));

        mockMvc.perform(get("/events/inconsistencies"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
    }

    @Test
    @DisplayName("Scenario 8: Marketplace restoration + cancellation")
    void scenario8_RecomposicaoDoMarketplace() throws Exception {
        String accountId = "account-008";
        String sku = "ABC-130";

        setupStock(accountId, sku, 10, "evt-setup-8");
        createOrder(accountId, sku, "ML", "ML-888", 2, "evt-order-8");

        var restoreRequest = EventRequest.builder()
            .eventId("evt-restore-8")
            .type(EventType.MARKETPLACE_STOCK_RESTORED)
            .occurredAt(Instant.now().plusSeconds(2))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-888")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(restoreRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.PROCESSED.name()));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));

        var cancelRequest = EventRequest.builder()
            .eventId("evt-cancel-8")
            .type(EventType.ORDER_CANCELLED)
            .occurredAt(Instant.now().plusSeconds(3))
            .accountId(accountId)
            .sku(sku)
            .marketplace("ML")
            .externalOrderId("ML-888")
            .quantity(2)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cancelRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(EventStatus.DUPLICATE_LOGICAL.name()));

        mockMvc.perform(get("/stocks/" + accountId + "/" + sku))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(10));
    }

    private void setupStock(String accountId, String sku, int available, String eventId) throws Exception {
        var request = EventRequest.builder()
            .eventId(eventId)
            .type(EventType.STOCK_ADJUSTED)
            .occurredAt(Instant.now())
            .accountId(accountId)
            .sku(sku)
            .available(available)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
            .andExpect(status().isOk());
    }

    private void createOrder(String accountId, String sku, String marketplace, String externalOrderId, int quantity, String eventId) throws Exception {
        var request = EventRequest.builder()
            .eventId(eventId)
            .type(EventType.ORDER_CREATED)
            .occurredAt(Instant.now().plusSeconds(1))
            .accountId(accountId)
            .sku(sku)
            .marketplace(marketplace)
            .externalOrderId(externalOrderId)
            .quantity(quantity)
            .build();

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(request)))
            .andExpect(status().isOk());
    }

    private String asJsonString(Object obj) throws Exception {
        return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
    }
}

