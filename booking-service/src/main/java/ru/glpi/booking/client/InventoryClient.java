package ru.glpi.booking.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {
    private final RestClient client;

    InventoryClient(@Value("${inventory.url}") String inventoryUrl) {
        client = RestClient.create(inventoryUrl);
    }

    private record StandDto(long id, boolean retired) {
    }

    public void requireActive(long id) {
        try {
            StandDto stand = client.get().uri("/api/stands/{id}", id).retrieve().body(StandDto.class);
            if (stand == null || stand.id() != id || stand.retired()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Стенд недоступен");
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Стенд не найден");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Каталог недоступен");
        }
    }
}
