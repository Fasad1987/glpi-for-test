package ru.glpi.inventory.stand;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StandController {
    private static final int MAX_SIZE = 100;
    private static final int MAX_TEXT_LENGTH = 100;

    private final StandRepository standRepository;

    public StandController(StandRepository standRepository) {
        this.standRepository = standRepository;
    }

    @GetMapping("/api/stands/{id}")
    public Stand get(@PathVariable long id) {
        return standRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Стенд не найден"));
    }

    @GetMapping("/api/stands")
    public StandPage list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String cpu,
            @RequestParam(required = false) String ram,
            @RequestParam(required = false) String os,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) String room,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0) {
            throw badRequest("page должен быть не меньше 0");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw badRequest("size должен быть от 1 до " + MAX_SIZE);
        }
        StandQuery query = new StandQuery(
                text(q, "q"), text(type, "type"), text(cpu, "cpu"), text(ram, "ram"),
                text(os, "os"), text(building, "building"), text(room, "room"),
                page, size);
        long total = standRepository.count(query);
        return StandPage.of(standRepository.search(query), page, size, total);
    }

    /** Пустая строка означает «не задано». Слишком длинные значения отклоняются. */
    private static String text(String value, String name) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw badRequest(name + ": не длиннее " + MAX_TEXT_LENGTH + " символов");
        }
        return trimmed;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
