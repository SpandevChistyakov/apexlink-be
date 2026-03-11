package com.spandev.dating.model;

import com.spandev.dating.dto.user.UserInteractionDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * Класс предоставляет данные для страниц "Гости",
 * "Вам нравятся", "Вы нравитесь", "Взаимные симпатии".
 * Выборка производится из PG
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InteractionUserResponse {

    private List<UserInteractionDto> users;

    private Integer nextCursor;

    private boolean hasMore;
}