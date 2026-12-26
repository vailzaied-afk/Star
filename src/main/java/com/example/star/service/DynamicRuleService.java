package com.example.star.service;

import com.example.star.entity.DynamicRule;
import com.example.star.entity.RuleQuery;
import com.example.star.model.DynamicRuleDto;
import com.example.star.model.RuleQueryDto;
import com.example.star.repository.DynamicRuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class DynamicRuleService {
    private final DynamicRuleRepository repository;

    public DynamicRuleService(DynamicRuleRepository repository) {
        this.repository = repository;
    }

    public DynamicRuleDto create(DynamicRuleDto rule) {
        DynamicRule entity = new DynamicRule();
        entity.setProductName(rule.productName());
        entity.setProductId(rule.productId());
        entity.setProductText(rule.productText());
        if (rule.rule() != null){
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
        return toDto(saved);
    }
    public List<DynamicRuleDto> getAll(){
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }
    public DynamicRuleDto toDto(DynamicRule entity){
        List<RuleQueryDto> queryDtos = entity.getRules() == null
                ? List.of()
                : entity.getRules().stream()
                .map(q -> new RuleQueryDto(
                        q.getQuery(),
                        q.getArguments(),
                        q.isNegate()
                ))
                .toList();
        return  new DynamicRuleDto(
                entity.getId(),
                entity.getProductName(),
                entity.getProductId(),
                entity.getProductText(),
                queryDtos
        );
    }
    public void deleteByProductId(UUID productId){
        repository.deleteByProductId(productId);

    }
}
