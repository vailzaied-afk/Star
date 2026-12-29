package com.example.star.service;

import com.example.star.entity.DynamicRule;
import com.example.star.entity.RuleQuery;
import com.example.star.entity.RuleStats;
import com.example.star.model.DynamicRuleDto;
import com.example.star.model.RuleQueryDto;
import com.example.star.model.RuleStatDto;
import com.example.star.model.RuleStatsResponse;
import com.example.star.repository.DynamicRuleRepository;
import com.example.star.repository.RuleStatsRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Сервис управления динамическими правилами рекомендаций и получения статистики их срабатываний.
 */


@Service
public class DynamicRuleService {
    private final DynamicRuleRepository repository;
    private final RuleStatsRepository ruleStatsRepository;

    public DynamicRuleService(DynamicRuleRepository repository, RuleStatsRepository ruleStatsRepository) {
        this.repository = repository;
        this.ruleStatsRepository = ruleStatsRepository;
    }

    /**
     * Сохраняет новое динамическое правило в базу данных и инициализирует для него счётчик статистики нулём.
     *
     * @param rule DTO с описанием продукта и списком условий правила
     * @return сохранённое правило с присвоенным идентификатором
     */

    public DynamicRuleDto create(DynamicRuleDto rule) {
        DynamicRule entity = new DynamicRule();
        entity.setProductName(rule.productName());
        entity.setProductId(rule.productId());
        entity.setProductText(rule.productText());
        if (rule.rule() != null) {
            List<RuleQuery> queries = rule.rule().stream()
                    .map(q -> {
                        RuleQuery ruleQuery = new RuleQuery();
                        ruleQuery.setQuery(q.query());
                        ruleQuery.setArguments(q.arguments());
                        ruleQuery.setNegate(q.negate());
                        ruleQuery.setDynamicRule(entity);
                        return ruleQuery;
                    })
                    .toList();
            entity.setRules(queries);
        }

        DynamicRule saved = repository.save(entity);
        RuleStats stats = new RuleStats();
        stats.setDynamicRule(saved);
        stats.setCount(0L);
        ruleStatsRepository.save(stats);

        return toDto(saved);
    }

    /**
     * Возвращает список всех динамических правил из базы данных.
     *
     * @return список DTO динамических правил
     */

    public List<DynamicRuleDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public DynamicRuleDto toDto(DynamicRule entity) {
        List<RuleQueryDto> queryDtos = entity.getRules() == null
                ? List.of()
                : entity.getRules().stream()
                .map(q -> new RuleQueryDto(
                        q.getQuery(),
                        q.getArguments(),
                        q.isNegate()
                ))
                .toList();
        return new DynamicRuleDto(
                entity.getId(),
                entity.getProductName(),
                entity.getProductId(),
                entity.getProductText(),
                queryDtos
        );
    }

    /**
     * Удаляет динамическое правило по идентификатору продукта.
     * Связанная запись статистики удаляется каскадно на уровне БД.
     *
     * @param productId уникальный идентификатор рекомендованного продукта
     */

    public void deleteByProductId(UUID productId) {
        repository.deleteByProductId(productId);

    }

    /**
     * Возвращает статистику срабатываний по всем динамическим правилам.
     *
     * @return объект со списком идентификаторов правил и количеством их срабатываний
     */

    public RuleStatsResponse getStats() {
        List<RuleStatDto> stats = ruleStatsRepository.findAll().stream()
                .map(s -> new RuleStatDto(s.getRuleId(), s.getCount()))
                .toList();
        return new RuleStatsResponse(stats);
    }


}
