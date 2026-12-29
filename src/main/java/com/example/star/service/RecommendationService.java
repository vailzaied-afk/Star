package com.example.star.service;

import com.example.star.entity.DynamicRule;
import com.example.star.entity.RuleQuery;
import com.example.star.model.ApiResult;
import com.example.star.model.DTO;
import com.example.star.repository.DynamicRuleRepository;
import com.example.star.repository.RecommendationsRepository;
import com.example.star.repository.RuleStatsRepository;
import com.example.star.rule.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Сервис формирования персональных рекомендаций банковских продуктов.
 * Объединяет результаты проверки статических правил и динамических правил из базы данных,
 * а также фиксирует статистику срабатываний динамических правил.
 */


@Service
public class RecommendationService {
    private final List<RecommendationRuleSet> rules;
    private final DynamicRuleRepository dynamicRuleRepository;
    private final RecommendationsRepository recommendationsRepository;

    private final RuleStatsRepository ruleStatsRepository;

    public RecommendationService(
            List<RecommendationRuleSet> rules,
            DynamicRuleRepository dynamicRuleRepository,
            RecommendationsRepository recommendationsRepository,
            RuleStatsRepository ruleStatsRepository) {
        this.rules = rules;
        this.dynamicRuleRepository = dynamicRuleRepository;
        this.recommendationsRepository = recommendationsRepository;
        this.ruleStatsRepository = ruleStatsRepository;
    }


    public ApiResult<DTO> getRecommendations(UUID userId) {
        List<DTO> recommendations = rules.stream()
                .map(rule -> rule.evaluate(userId))
                .flatMap(Optional::stream)
                .collect(Collectors.toCollection(ArrayList::new));
        recommendations.addAll(getDynamicRecommendations(userId));
        return new ApiResult<>(userId, recommendations);
    }

    public List<DTO> getDynamicRecommendations(UUID userId) {
        List<DTO> recommendations = new ArrayList<>();

        for (DynamicRule rule : dynamicRuleRepository.findAll()) {
            List<RuleQuery> queries = rule.getRules();
            if (queries == null || queries.isEmpty()) {
                continue;
            }

            boolean matchesAll = queries.stream()
                    .allMatch(q -> evaluateQuery(userId, q));

            if (matchesAll) {
                recommendations.add(new DTO(
                        rule.getProductId(),
                        rule.getProductName(),
                        rule.getProductText()

                ));
                ruleStatsRepository.incrementCount(rule.getId());
            }
        }

        return recommendations;
    }

    private boolean compare(BigDecimal left, String operator, BigDecimal right) {
        int cmp = left.compareTo(right);

        return switch (operator) {
            case "<" -> cmp < 0;
            case ">" -> cmp > 0;
            case "=" -> cmp == 0;
            case ">=" -> cmp >= 0;
            case "<=" -> cmp <= 0;
            default -> throw new IllegalArgumentException("Unknown operator: " + operator);

        };

    }

    private boolean evaluateQuery(UUID userId, RuleQuery ruleQuery) {
        List<String> args = ruleQuery.getArguments();

        boolean result = switch (ruleQuery.getQuery()) {
            case "USER_OF" -> recommendationsRepository.hasProductTransactions(userId, args.get(0));
            case "ACTIVE_USER_OF" -> recommendationsRepository.countProductTransactions(userId, args.get(0)) >= 5;
            case "TRANSACTION_SUM_COMPARE" -> compare(
                    recommendationsRepository.sumByUserAndTypes(userId, args.get(0), args.get(1)),
                    args.get(2),
                    new BigDecimal(args.get(3))
            );
            case "TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW" -> compare(
                    recommendationsRepository.sumByUserAndTypes(userId, args.get(0), "DEPOSIT"),
                    args.get(1),
                    recommendationsRepository.sumByUserAndTypes(userId, args.get(0), "WITHDRAW")
            );
            default -> throw new IllegalArgumentException("Unknown query: " + ruleQuery.getQuery());
        };

        return ruleQuery.isNegate() ? !result : result;
    }

}
