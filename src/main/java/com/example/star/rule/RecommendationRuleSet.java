package com.example.star.rule;

import com.example.star.model.DTO;

import java.util.Optional;
import java.util.UUID;

public interface RecommendationRuleSet {
    Optional<DTO> evaluate (UUID userId);

}
