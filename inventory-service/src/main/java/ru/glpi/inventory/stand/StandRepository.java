package ru.glpi.inventory.stand;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class StandRepository {
    private static final String COLUMNS =
            "id, name, model, inventory_number, type, cpu, ram, os, building, room, retired";

    private final JdbcClient jdbcClient;

    public StandRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<Stand> findById(long id) {
        return jdbcClient.sql("SELECT " + COLUMNS + " FROM stands WHERE id = :id")
                .param("id", id)
                .query(StandRepository::map)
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

    public List<Stand> search(StandQuery query) {
        Filter filter = filter(query);
        Map<String, Object> params = new HashMap<>(filter.params());
        params.put("limit", query.size());
        params.put("offset", (long) query.page() * query.size());
        return jdbcClient.sql("SELECT " + COLUMNS + " FROM stands" + filter.sql()
                        + " ORDER BY id LIMIT :limit OFFSET :offset")
                .params(params)
                .query(StandRepository::map)
                .list();
    }

    public long count(StandQuery query) {
        Filter filter = filter(query);
        return jdbcClient.sql("SELECT count(*) FROM stands" + filter.sql())
                .params(filter.params())
                .query(Long.class)
                .single();
    }

    private static Filter filter(StandQuery query) {
        StringBuilder sql = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();
        if (query.q() != null) {
            sql.append(" AND (name ILIKE :q OR model ILIKE :q OR inventory_number ILIKE :q)");
            params.put("q", "%" + escapeLike(query.q()) + "%");
        }
        exact(sql, params, "type", query.type());
        exact(sql, params, "building", query.building());
        exact(sql, params, "room", query.room());
        contains(sql, params, "cpu", query.cpu());
        contains(sql, params, "ram", query.ram());
        contains(sql, params, "os", query.os());
        return new Filter(sql.toString(), params);
    }

    /** Имя колонки задаётся только кодом, значение всегда идёт параметром. */
    private static void exact(StringBuilder sql, Map<String, Object> params, String column, String value) {
        if (value != null) {
            sql.append(" AND LOWER(").append(column).append(") = LOWER(:").append(column).append(")");
            params.put(column, value);
        }
    }

    private static void contains(StringBuilder sql, Map<String, Object> params, String column, String value) {
        if (value != null) {
            sql.append(" AND ").append(column).append(" ILIKE :").append(column);
            params.put(column, "%" + escapeLike(value) + "%");
        }
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static Stand map(ResultSet rs, int rowNum) throws SQLException {
        return new Stand(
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
                rs.getBoolean("retired"));
    }

    private record Filter(String sql, Map<String, Object> params) {
    }
}
