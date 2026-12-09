package ru.glpi.booking.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.glpi.booking.client.InventoryClient;
import ru.glpi.booking.dto.QueueEntryDto;

@Service
public class WaitingQueueService {
    private final JdbcClient jdbcClient;
    private final InventoryClient inventoryClient;

    WaitingQueueService(JdbcClient jdbcClient, InventoryClient inventoryClient) {
        this.jdbcClient = jdbcClient;
        this.inventoryClient = inventoryClient;
    }

    public long join(long standId, QueueEntryDto entry) {
        inventoryClient.requireActive(standId);
        return jdbcClient.sql("""
                        INSERT INTO waiting(stand_id, engineer, minutes) VALUES (?, ?, ?)
                        ON CONFLICT DO NOTHING RETURNING id
                        """).params(standId, entry.engineer().strip(), entry.minutes()).query(Long.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Вы уже в очереди"));
    }

    public List<Map<String, Object>> listEntries(long standId) {
        return jdbcClient.sql("SELECT id, engineer, minutes FROM waiting WHERE stand_id = ? ORDER BY id")
                .param(standId).query().listOfRows();
    }

    public void leave(long standId, long id) {
        jdbcClient.sql("DELETE FROM waiting WHERE stand_id = ? AND id = ?").params(standId, id).update();
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void promoteFirstEntries() {
        jdbcClient.sql("""
                WITH first_entries AS (
                    SELECT DISTINCT ON (stand_id) id FROM waiting ORDER BY stand_id, id
                ), candidates AS (
                    SELECT w.* FROM waiting w JOIN first_entries f USING (id)
                    ORDER BY w.stand_id FOR UPDATE OF w SKIP LOCKED
                ), promoted AS (
                    INSERT INTO bookings(stand_id, engineer, starts_at, ends_at)
                    SELECT stand_id, engineer, now(), now() + minutes * interval '1 minute'
                    FROM candidates ON CONFLICT DO NOTHING RETURNING stand_id
                )
                DELETE FROM waiting w USING candidates c JOIN promoted p USING (stand_id)
                WHERE w.id = c.id
                """).update();
    }
}
