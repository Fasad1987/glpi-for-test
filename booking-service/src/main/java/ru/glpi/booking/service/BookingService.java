package ru.glpi.booking.service;

import java.time.OffsetDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.glpi.booking.client.InventoryClient;
import ru.glpi.booking.dto.BookingRequestDto;

@Service
public class BookingService {
    private final JdbcClient jdbcClient;
    private final InventoryClient inventoryClient;

    BookingService(JdbcClient jdbcClient, InventoryClient inventoryClient) {
        this.jdbcClient = jdbcClient;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public long create(long standId, BookingRequestDto request) {
        if (!request.end().isAfter(request.start()) || !request.end().isAfter(OffsetDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный период");
        }
        inventoryClient.requireActive(standId);
        try {
            return jdbcClient.sql("INSERT INTO bookings(stand_id, engineer, starts_at, ends_at) VALUES (?, ?, ?, ?) RETURNING id")
                    .params(standId, request.engineer().strip(), request.start(), request.end()).query(Long.class).single();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Период занят", e);
        }
    }

    public void close(long standId, long id) {
        int changed = jdbcClient.sql("UPDATE bookings SET closed_at = now() WHERE stand_id = ? AND id = ? AND closed_at IS NULL AND ends_at > now()")
                .params(standId, id).update();
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Действующая бронь не найдена");
        }
    }
}
