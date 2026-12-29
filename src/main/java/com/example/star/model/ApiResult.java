package com.example.star.model;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

/**
 * Модель ответа API со списком рекомендаций для пользователя.
 */

public record ApiResult<T>(
        @JsonProperty("user_id")
        UUID userId,
        List<T> recommendations
) {

}


