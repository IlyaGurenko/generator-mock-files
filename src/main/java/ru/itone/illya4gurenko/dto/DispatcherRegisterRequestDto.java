package ru.itone.illya4gurenko.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * dto запроса на регистрацию пачки счетов в сервисе app-dispatcher
 */
public record DispatcherRegisterRequestDto(
        UUID batchUuid,
        String sourceSystem,
        OffsetDateTime createdAt,
        List<DispatcherTargetDto> targets
) {
}
