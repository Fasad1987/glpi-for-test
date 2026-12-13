package ru.glpi.booking.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class CatalogController {
    private final RestClient client;

    CatalogController(@Value("${inventory.url}") String inventoryUrl) {
        client = RestClient.create(inventoryUrl);
    }

    @GetMapping(value = "/api/catalog", produces = "application/json")
    public String list(@RequestParam(defaultValue = "0") int page) {
        return client.get().uri("/api/stands?page={page}&size=100", page).retrieve().body(String.class);
    }
}
