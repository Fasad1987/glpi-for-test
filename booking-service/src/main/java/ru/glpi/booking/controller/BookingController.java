package ru.glpi.booking.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.glpi.booking.dto.BookingRequestDto;
import ru.glpi.booking.service.BookingService;

@RestController
@RequestMapping("/api/stands/{standId}/bookings")
public class BookingController {
    private final BookingService service;

    BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public long create(@PathVariable long standId, @Valid @RequestBody BookingRequestDto request) {
        return service.create(standId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable long standId, @PathVariable long id) {
        service.close(standId, id);
    }
}
