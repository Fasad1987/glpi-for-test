package ru.glpi.booking.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.glpi.booking.dto.CheckMarkDto;
import ru.glpi.booking.service.CheckProgressService;

@RestController
@RequestMapping("/api/checks")
public class CheckProgressController {
    private final CheckProgressService service;

    CheckProgressController(CheckProgressService service) {
        this.service = service;
    }

    @GetMapping("/types")
    public List<Map<String, Object>> listCheckTypes() {
        return service.listCheckTypes();
    }

    @GetMapping
    public List<Map<String, Object>> listMarks(@RequestParam String task) {
        return service.listMarks(task);
    }

    @PutMapping("/{standId}/{checkId}")
    public void update(@PathVariable long standId, @PathVariable @Min(1) @Max(5) int checkId,
                       @Valid @RequestBody CheckMarkDto mark) {
        service.update(standId, checkId, mark);
    }
}
