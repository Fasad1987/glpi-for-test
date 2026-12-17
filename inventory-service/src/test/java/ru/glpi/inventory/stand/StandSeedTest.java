package ru.glpi.inventory.stand;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class StandSeedTest {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void seedInsertsNinetyStandsWithUniqueInventoryNumbers() {
        Integer total = jdbcClient.sql("SELECT count(*) FROM stands").query(Integer.class).single();
        Integer distinctInventoryNumbers = jdbcClient
                .sql("SELECT count(DISTINCT inventory_number) FROM stands")
                .query(Integer.class).single();

        assertThat(total).isEqualTo(90);
        assertThat(distinctInventoryNumbers).isEqualTo(90);
    }
}
