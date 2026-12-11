package ru.glpi.booking.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingHistoryService {
    private final JdbcClient jdbcClient;

    BookingHistoryService(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Map<String, Object>> history(long standId,
                                             OffsetDateTime start,
                                             OffsetDateTime end) {
        validatePeriod(start, end);
        return jdbcClient.sql("""
                SELECT *, CASE WHEN closed_at <= starts_at THEN 'Отменена'
                    WHEN least(ends_at, closed_at) <= now() THEN 'Завершена'
                    WHEN starts_at > now() THEN 'Запланирована' ELSE 'Активна' END AS status
                FROM bookings WHERE stand_id = ? AND ends_at > ? AND starts_at < ?
                ORDER BY starts_at DESC, id DESC
                """).params(standId, start, end).query().listOfRows();
    }

    public List<Map<String, Object>> statistics(List<Long> stands,
                                                OffsetDateTime start, OffsetDateTime end) {
        validatePeriod(start, end);
        return jdbcClient.sql("""
                        WITH period AS (SELECT cast(:start AS timestamptz) AS a, cast(:end AS timestamptz) AS b),
                        ids AS (SELECT DISTINCT unnest(string_to_array(:ids, ',')::bigint[]) AS stand_id)
                        SELECT ids.stand_id, count(x.id) AS bookings,
                            coalesce(round(100 * sum(greatest(0, extract(epoch FROM
                                least(x.ends_at, x.closed_at, p.b, now()) - greatest(x.starts_at, p.a))))
                                FILTER (WHERE x.id IS NOT NULL) / extract(epoch FROM p.b-p.a), 2), 0) AS utilization
                        FROM ids CROSS JOIN period p LEFT JOIN bookings x
                            ON x.stand_id = ids.stand_id AND x.ends_at > p.a AND x.starts_at < p.b
                        GROUP BY ids.stand_id, p.a, p.b ORDER BY utilization DESC NULLS LAST, ids.stand_id
                        """).param("ids", String.join(",", stands.stream().map(String::valueOf).toList()))
                .param("start", start).param("end", end).query().listOfRows();
    }

    private void validatePeriod(OffsetDateTime start, OffsetDateTime end) {
        if (!end.isAfter(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Конец периода должен быть позже начала");
        }
    }
}
