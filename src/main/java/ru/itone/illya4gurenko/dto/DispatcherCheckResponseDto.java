package ru.itone.illya4gurenko.dto;

import java.util.UUID;

/**
 * dto ответа от app-dispatcher на запрос GET /check-register/{uuid}
 */
public record DispatcherCheckResponseDto(
        UUID batchUuid,
        String status,
        String errorMessage
) {
}
