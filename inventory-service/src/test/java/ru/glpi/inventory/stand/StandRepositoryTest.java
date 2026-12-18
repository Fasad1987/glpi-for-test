package ru.glpi.inventory.stand;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class StandRepositoryTest {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    StandRepository standRepository;

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void migrationCreatesStandsTableInInventorySchema() {
        Integer count = jdbcClient.sql("""
                        SELECT count(*) FROM information_schema.tables
                        WHERE table_schema = 'inventory' AND table_name = 'stands'
                        """)
                .query(Integer.class).single();
        assertThat(count).isEqualTo(1);
    }

    @Test
    void insertedStandCanBeFoundById() {
        Stand stand = stand("PC-TEST-001");

        long id = standRepository.insert(stand);

        assertThat(standRepository.findById(id))
                .hasValueSatisfying(found -> {
                    assertThat(found.id()).isEqualTo(id);
                    assertThat(found.name()).isEqualTo(stand.name());
                    assertThat(found.model()).isEqualTo(stand.model());
                    assertThat(found.inventoryNumber()).isEqualTo("PC-TEST-001");
                    assertThat(found.retired()).isFalse();
                });
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertThat(standRepository.findById(Long.MAX_VALUE)).isEmpty();
    }

    @Test
    void inventoryNumberMustBeUnique() {
        standRepository.insert(stand("PC-DUP-001"));

        assertThatThrownBy(() -> standRepository.insert(stand("PC-DUP-001")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private static Stand stand(String inventoryNumber) {
        return new Stand(null, "Стенд", "Dell OptiPlex", inventoryNumber, "PC",
                "Intel i5", "16 GB", "Ubuntu 24.04", "Корпус А", "101", false);
    }
}
