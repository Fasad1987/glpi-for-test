package ru.glpi.inventory.stand;

public record Stand(
        Long id,
        String name,
        String model,
        String inventoryNumber,
        String type,
        String cpu,
        String ram,
        String os,
        String building,
        String room,
        boolean retired
) {
}
