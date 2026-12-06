package ru.itone.illya4gurenko.dto;

import java.util.UUID;

/**
 * dto ответа от app-dispatcher на запрос POST /register-account
 */
public record DispatcherRegisterResponseDto(
        UUID batchUuid,
        String status
) {
}
