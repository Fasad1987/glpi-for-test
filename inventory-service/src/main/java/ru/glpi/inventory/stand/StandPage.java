package ru.glpi.inventory.stand;

import java.util.List;

/** Ответ списка в формате, который ожидает фронт (content, last, totalPages). */
public record StandPage(
        List<Stand> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static StandPage of(List<Stand> content, int number, int size, long total) {
        int totalPages = (int) ((total + size - 1) / size);
        return new StandPage(content, number, size, total, totalPages,
                number == 0, number + 1 >= totalPages);
    }
}
