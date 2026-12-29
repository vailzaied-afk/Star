package com.example.star.controller;

import com.example.star.model.ApiResult;
import com.example.star.model.DTO;
import com.example.star.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST-контроллер для выдачи персональных рекомендаций пользователям.
 */

@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    /**
     * Возвращает персональные рекомендации для пользователя по его UUID.
     *
     * @param userId идентификатор пользователя
     * @return ответ со списком рекомендованных продуктов
     */

    @GetMapping("/{user_id}")
    public ApiResult<DTO> getRecommendations(@PathVariable("user_id") UUID userId) {
        return recommendationService.getRecommendations(userId);
    }
}
