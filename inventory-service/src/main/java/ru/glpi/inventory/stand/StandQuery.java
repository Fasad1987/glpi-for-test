package ru.glpi.inventory.stand;

public record StandQuery(
        String q,
        String type,
        String cpu,
        String ram,
        String os,
        String building,
        String room,
        int page,
        int size
) {
}
