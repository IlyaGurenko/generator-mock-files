package ru.itone.illya4gurenko.dto;

import java.util.List;

/**
 * dto целевого источника данных и списка счетов для отправки в app-dispatcher
 */
public record DispatcherTargetDto(
        String jdbcUrl,
        String type,
        List<String> accounts
) {
}
