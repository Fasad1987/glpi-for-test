package ru.glpi.booking.controller;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.glpi.booking.dto.QueueEntryDto;
import ru.glpi.booking.service.WaitingQueueService;

@RestController
@RequestMapping("/api/stands/{standId}/queue")
public class WaitingQueueController {
    private final WaitingQueueService service;

    WaitingQueueController(WaitingQueueService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public long join(@PathVariable long standId, @Valid @RequestBody QueueEntryDto entry) {
        return service.join(standId, entry);
    }

    @GetMapping
    public List<Map<String, Object>> listEntries(@PathVariable long standId) {
        return service.listEntries(standId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable long standId, @PathVariable long id) {
        service.leave(standId, id);
    }
}
