package ru.glpi.inventory.stand;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StandController {
    private final StandRepository standRepository;

    public StandController(StandRepository standRepository) {
        this.standRepository = standRepository;
    }

    @GetMapping("/api/stands/{id}")
    public Stand get(@PathVariable long id) {
        return standRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Стенд не найден"));
    }
}
