package com.example.star.service;

import com.example.star.entity.DynamicRule;
import com.example.star.entity.RuleQuery;
import com.example.star.model.ApiResult;
import com.example.star.model.DTO;
import com.example.star.repository.DynamicRuleRepository;
import com.example.star.repository.RecommendationsRepository;
import com.example.star.repository.RuleStatsRepository;
import com.example.star.rule.RecommendationRuleSet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private RecommendationRuleSet staticRule;
    @Mock
    private DynamicRuleRepository dynamicRuleRepository;
    @Mock
    private RecommendationsRepository recommendationsRepository;
    @Mock
    private RuleStatsRepository ruleStatsRepository;

    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        recommendationService = new RecommendationService(
                List.of(staticRule),
                dynamicRuleRepository,
                recommendationsRepository,
                ruleStatsRepository
        );
    }

    @Test
    void shouldReturnStaticAndMatchingDynamicRecommendationsAndIncrementStats() {
        UUID userId = UUID.randomUUID();
        UUID staticProductId = UUID.randomUUID();
        UUID dynamicRuleId = UUID.randomUUID();
        UUID dynamicProductId = UUID.randomUUID();

        DTO staticDto = new DTO(staticProductId, "Static Product", "Static Text");
        Mockito.when(staticRule.evaluate(userId)).thenReturn(Optional.of(staticDto));

        RuleQuery userOfDebit = createQuery("USER_OF", List.of("DEBIT"), false);
        RuleQuery notUserOfCredit = createQuery("USER_OF", List.of("CREDIT"), true);
        RuleQuery activeDebit = createQuery("ACTIVE_USER_OF", List.of("DEBIT"), false);
        RuleQuery sumCompare = createQuery("TRANSACTION_SUM_COMPARE", List.of("DEBIT", "DEPOSIT", ">", "10000"), false);
        RuleQuery depositVsWithdraw = createQuery("TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW", List.of("DEBIT", ">"), false);

        DynamicRule dynamicRule = new DynamicRule();
        dynamicRule.setId(dynamicRuleId);
        dynamicRule.setProductId(dynamicProductId);
        dynamicRule.setProductName("Dynamic Product");
        dynamicRule.setProductText("Dynamic Text");
        dynamicRule.setRules(List.of(userOfDebit, notUserOfCredit, activeDebit, sumCompare, depositVsWithdraw));

        Mockito.when(dynamicRuleRepository.findAll()).thenReturn(List.of(dynamicRule));
        Mockito.when(recommendationsRepository.hasProductTransactions(userId, "DEBIT")).thenReturn(true);
        Mockito.when(recommendationsRepository.hasProductTransactions(userId, "CREDIT")).thenReturn(false);
        Mockito.when(recommendationsRepository.countProductTransactions(userId, "DEBIT")).thenReturn(5);
        Mockito.when(recommendationsRepository.sumByUserAndTypes(userId, "DEBIT", "DEPOSIT"))
                .thenReturn(new BigDecimal("25000"));
        Mockito.when(recommendationsRepository.sumByUserAndTypes(userId, "DEBIT", "WITHDRAW"))
                .thenReturn(new BigDecimal("5000"));

        ApiResult<DTO> result = recommendationService.getRecommendations(userId);

        Assertions.assertEquals(userId, result.userId());
        Assertions.assertEquals(2, result.recommendations().size());
        Assertions.assertEquals("Static Product", result.recommendations().get(0).getName());
        Assertions.assertEquals("Dynamic Product", result.recommendations().get(1).getName());
        Mockito.verify(ruleStatsRepository, Mockito.times(1)).incrementCount(dynamicRuleId);
    }

    @Test
    void shouldNotIncludeDynamicRuleAndNotIncrementStatsWhenConditionFails() {
        UUID userId = UUID.randomUUID();
        Mockito.when(staticRule.evaluate(userId)).thenReturn(Optional.empty());

        RuleQuery activeDebit = createQuery("ACTIVE_USER_OF", List.of("DEBIT"), false);
        DynamicRule dynamicRule = new DynamicRule();
        dynamicRule.setId(UUID.randomUUID());
        dynamicRule.setProductId(UUID.randomUUID());
        dynamicRule.setProductName("Dynamic Product");
        dynamicRule.setProductText("Dynamic Text");
        dynamicRule.setRules(List.of(activeDebit));

        Mockito.when(dynamicRuleRepository.findAll()).thenReturn(List.of(dynamicRule));
        Mockito.when(recommendationsRepository.countProductTransactions(userId, "DEBIT")).thenReturn(2);

        ApiResult<DTO> result = recommendationService.getRecommendations(userId);

        Assertions.assertEquals(0, result.recommendations().size());
        Mockito.verify(ruleStatsRepository, Mockito.never()).incrementCount(ArgumentMatchers.any());
    }

    private RuleQuery createQuery(String query, List<String> arguments, boolean negate) {
        RuleQuery ruleQuery = new RuleQuery();
        ruleQuery.setQuery(query);
        ruleQuery.setArguments(arguments);
        ruleQuery.setNegate(negate);
        return ruleQuery;
    }
}

