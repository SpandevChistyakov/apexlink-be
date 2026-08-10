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
     * В state на клиенте у сотрудника хранится количество тикетов в персональных
     * очередях - жалобы и обращения в саппорт
     * Отправляем ему (ключ в мапе это UUID сотрудника) данные его персональных очередей - жалоб и саппорта
     * (вложенная мапа, где ключом является тип обращения -> жалоба или саппорт)
     * Он обновляет state - вычитает subtractCount (значение вложенной очереди) из того, что хранится у него в state
     * соответствущей очереди - жалобы или саппорт
     * В интерфейсе видит новую цифру
     * Ключ String это тип обращения -> COMPLAINT или SUPPORT
     */
    private Map<UUID, Map<String, Integer>> subtractMap;
}
