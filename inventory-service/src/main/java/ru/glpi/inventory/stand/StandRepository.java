package ru.glpi.inventory.stand;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class StandRepository {
    private final JdbcClient jdbcClient;

    public StandRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<Stand> findById(long id) {
        return jdbcClient.sql("""
                        SELECT id, name, model, inventory_number, type, cpu, ram, os, building, room, retired
                        FROM stands
                        WHERE id = :id
                        """)
                .param("id", id)
                .query((rs, rowNum) -> new Stand(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("model"),
                        rs.getString("inventory_number"),
                        rs.getString("type"),
                        rs.getString("cpu"),
                        rs.getString("ram"),
                        rs.getString("os"),
                        rs.getString("building"),
                        rs.getString("room"),
                        rs.getBoolean("retired")))
                .optional();
    }

    public long insert(Stand stand) {
        return jdbcClient.sql("""
                        INSERT INTO stands (name, model, inventory_number, type, cpu, ram, os, building, room, retired)
                        VALUES (:name, :model, :inventoryNumber, :type, :cpu, :ram, :os, :building, :room, :retired)
                        RETURNING id
                        """)
                .param("name", stand.name())
                .param("model", stand.model())
                .param("inventoryNumber", stand.inventoryNumber())
                .param("type", stand.type())
                .param("cpu", stand.cpu())
                .param("ram", stand.ram())
                .param("os", stand.os())
                .param("building", stand.building())
                .param("room", stand.room())
                .param("retired", stand.retired())
                .query(Long.class)
                .single();
    }
}
