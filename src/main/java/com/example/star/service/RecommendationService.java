package com.example.star.service;

import com.example.star.model.ApiResult;
import com.example.star.model.DTO;
import com.example.star.rule.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RecommendationService {
    private final List<RecommendationRuleSet> rules;

    public RecommendationService(List<RecommendationRuleSet> rules) {
        this.rules = rules;
    }
    public ApiResult<DTO> getRecommendations(UUID userId){
        List<DTO> recommendations =rules.stream()
                .map(rule -> rule.evaluate(userId))
                .flatMap(Optional::stream)
                .toList();
        return  new ApiResult<>(userId, recommendations);
    }
}
