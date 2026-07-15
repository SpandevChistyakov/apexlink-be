package com.spandev.dating.events.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class SubtractTicketCountEvent {

    /**
     * В state на клиенте у сотрудника хранится количество тикетов в персональной очереди
     * Отправляем ему (ключ в мапе это UUID сотрудника) subtractCount -> значение в мапе
     * Он обновляет state - вычитает subtractCount из того, что хранится у него в state
     * В интерфейсе видит новую цифру
     */
    private Map<UUID, Integer> subtractMap;
}
