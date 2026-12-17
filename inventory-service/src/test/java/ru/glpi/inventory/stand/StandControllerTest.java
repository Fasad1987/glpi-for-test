package ru.glpi.inventory.stand;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class StandControllerTest {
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

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    @Test
    void returnsStandWithIdAndRetiredFlag() {
        long id = standRepository.insert(new Stand(null, "Стенд-API-1", "Dell OptiPlex", "INV-API-001",
                "PC", "Intel i5", "16 GB", "Ubuntu 24.04", "Корпус А", "101", true));

        Stand stand = client().get().uri("/api/stands/{id}", id).retrieve().body(Stand.class);

        assertThat(stand.id()).isEqualTo(id);
        assertThat(stand.name()).isEqualTo("Стенд-API-1");
        assertThat(stand.retired()).isTrue();
    }

    @Test
    void returnsNotFoundForUnknownStand() {
        assertThatThrownByNotFound(() -> client().get().uri("/api/stands/{id}", Long.MAX_VALUE)
                .retrieve().body(Stand.class));
    }

    private static void assertThatThrownByNotFound(Runnable call) {
        try {
            call.run();
        } catch (HttpClientErrorException e) {
            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            return;
        }
        throw new AssertionError("Expected 404 Not Found");
    }
}
