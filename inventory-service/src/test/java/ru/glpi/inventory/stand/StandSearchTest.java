package ru.glpi.inventory.stand;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class StandSearchTest {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @LocalServerPort
    int port;

    @Autowired
    StandRepository standRepository;

    @Test
    void searchByQueryFindsNameModelAndInventoryNumber() {
        insert("INV-Q-001", "Стенд-Q-alpha", "ModelQ", "TYPEQ", "CPU1");
        insert("INV-Q-002", "Other", "ModelQ-beta", "TYPEQ", "CPU1");
        insert("INV-Q-003", "Other2", "Other", "TYPEQ", "CPU1");

        assertThat(search(Map.of("q", "alpha")).totalElements()).isEqualTo(1);
        assertThat(search(Map.of("q", "modelq")).totalElements()).isEqualTo(2);
        assertThat(search(Map.of("q", "INV-Q-003")).totalElements()).isEqualTo(1);
    }

    @Test
    void filtersAreCaseInsensitiveAndCpuIsContainsMatch() {
        insert("INV-F-001", "F1", "M", "FILTERTYPE", "Xeon E5");
        insert("INV-F-002", "F2", "M", "FILTERTYPE", "Core i5");

        assertThat(search(Map.of("type", "filtertype")).totalElements()).isEqualTo(2);
        assertThat(search(Map.of("type", "FILTERTYPE", "cpu", "xeon")).totalElements()).isEqualTo(1);
    }

    @Test
    void pagingReturnsPageMetadataForFrontend() {
        insert("INV-P-001", "P1", "M", "PAGETYPE", "CPU");
        insert("INV-P-002", "P2", "M", "PAGETYPE", "CPU");
        insert("INV-P-003", "P3", "M", "PAGETYPE", "CPU");

        StandPage first = search(Map.of("type", "PAGETYPE", "size", "2", "page", "0"));
        assertThat(first.content()).hasSize(2);
        assertThat(first.totalElements()).isEqualTo(3);
        assertThat(first.totalPages()).isEqualTo(2);
        assertThat(first.first()).isTrue();
        assertThat(first.last()).isFalse();

        StandPage second = search(Map.of("type", "PAGETYPE", "size", "2", "page", "1"));
        assertThat(second.content()).hasSize(1);
        assertThat(second.last()).isTrue();
    }

    @Test
    void percentSignInQueryIsTreatedAsLiteral() {
        insert("INV-L-001", "L1", "M", "LIKETYPE", "CPU");

        assertThat(search(Map.of("q", "%")).totalElements()).isZero();
    }

    @Test
    void invalidParametersReturnBadRequest() {
        assertBadRequest(() -> search(Map.of("size", "0")));
        assertBadRequest(() -> search(Map.of("size", "101")));
        assertBadRequest(() -> search(Map.of("page", "-1")));
    }

    private void insert(String inventoryNumber, String name, String model, String type, String cpu) {
        standRepository.insert(new Stand(null, name, model, inventoryNumber, type, cpu,
                "16 GB", "Ubuntu 24.04", "Корпус А", "101", false));
    }

    private StandPage search(Map<String, String> params) {
        return client().get().uri(b -> {
            b.path("/api/stands");
            params.forEach((k, v) -> b.queryParam(k, v));
            return b.build();
        }).retrieve().body(StandPage.class);
    }

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    private static void assertBadRequest(Runnable call) {
        try {
            call.run();
        } catch (HttpClientErrorException.BadRequest e) {
            return;
        }
        throw new AssertionError("Expected 400 Bad Request");
    }
}
