package org.example.springintegrationflowdemo.demopatterns;

import java.util.List;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteItemRequest;
import org.example.springintegrationflowdemo.demopatterns.api.QuoteRequest;
import org.example.springintegrationflowdemo.demopatterns.api.QuoteResponse;
import org.example.springintegrationflowdemo.demopatterns.model.AuditEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет сценарии модуля с паттернами Spring Integration.
 */
@DisplayName("demo-patterns: splitter, aggregator и audit patterns")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuotePatternsFlowTest {

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("должен рассчитать quote через split и aggregate")
    void shouldCalculateQuote() {
        QuoteResponse response = client().post()
                .uri("/demo/patterns/quotes")
                .body(new QuoteRequest(
                        "customer-1",
                        "gold",
                        List.of(new QuoteItemRequest("BOOK-1", 2), new QuoteItemRequest("PEN-1", 5))
                ))
                .retrieve()
                .body(QuoteResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.successful()).isTrue();
        assertThat(response.lines()).hasSize(2);
        assertThat(response.message()).isEqualTo("Quote was calculated successfully");
    }

    @Test
    @DisplayName("должен вернуть error response через errorChannel при ошибке enrichment")
    void shouldReturnErrorResponse() {
        QuoteResponse response = client().post()
                .uri("/demo/patterns/quotes")
                .body(new QuoteRequest("customer-2", "silver", List.of(new QuoteItemRequest("ERR-500", 1))))
                .retrieve()
                .body(QuoteResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.successful()).isFalse();
        assertThat(response.message()).contains("Technical error");
    }

    @Test
    @DisplayName("должен накапливать аудит через tap и publish-subscribe")
    void shouldExposeAuditEntries() {
        client().post()
                .uri("/demo/patterns/quotes")
                .body(new QuoteRequest("customer-3", "silver", List.of(new QuoteItemRequest("BOOK-1", 1))))
                .retrieve()
                .body(QuoteResponse.class);

        List<AuditEntry> entries = client().get()
                .uri("/demo/patterns/audit")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        assertThat(entries).isNotNull();
        assertThat(entries).isNotEmpty();
        assertThat(entries.getFirst().type()).isNotBlank();
    }

    private RestClient client() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
