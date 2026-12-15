package ru.glpi.booking.service;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import ru.glpi.booking.client.InventoryClient;
import ru.glpi.booking.dto.CheckMarkDto;

@Service
public class CheckProgressService {
    private final JdbcClient jdbcClient;
    private final InventoryClient inventoryClient;

    CheckProgressService(JdbcClient jdbcClient, InventoryClient inventoryClient) {
        this.jdbcClient = jdbcClient;
        this.inventoryClient = inventoryClient;
    }

    public List<Map<String, Object>> listCheckTypes() {
        return jdbcClient.sql("SELECT * FROM check_types ORDER BY id").query().listOfRows();
    }

    public List<Map<String, Object>> listMarks(String task) {
        return jdbcClient.sql("SELECT * FROM check_marks WHERE task = ?").param(task.strip()).query().listOfRows();
    }

    public void update(long standId, int checkId,
                       CheckMarkDto mark) {
        inventoryClient.requireActive(standId);
        if (mark.done()) {
            jdbcClient.sql("""
                    INSERT INTO check_marks(task, stand_id, check_id, engineer)
                    VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING
                    """).params(mark.task().strip(), standId, checkId, mark.engineer().strip()).update();
        } else {
            jdbcClient.sql("DELETE FROM check_marks WHERE task = ? AND stand_id = ? AND check_id = ?")
                    .params(mark.task().strip(), standId, checkId).update();
        }
    }
}
