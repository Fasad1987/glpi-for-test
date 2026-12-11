package ru.glpi.booking.controller;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.glpi.booking.service.BookingHistoryService;

@RestController
@RequestMapping("/api")
public class BookingHistoryController {
    private final BookingHistoryService service;

    BookingHistoryController(BookingHistoryService service) {
        this.service = service;
    }

    @GetMapping("/stands/{standId}/bookings")
    public List<Map<String, Object>> history(@PathVariable long standId,
                                             @RequestParam(defaultValue = "1970-01-01T00:00:00Z") OffsetDateTime start,
                                             @RequestParam(defaultValue = "9999-12-31T00:00:00Z") OffsetDateTime end) {
        return service.history(standId, start, end);
    }

    @GetMapping("/statistics")
    public List<Map<String, Object>> statistics(@RequestParam List<Long> stands,
                                                @RequestParam OffsetDateTime start, @RequestParam OffsetDateTime end) {
        return service.statistics(stands, start, end);
    }
}
