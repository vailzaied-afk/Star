package com.example.star.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class RuleStats {
    @Id
    private UUID ruleId;

    private long count;

    @OneToOne
    @MapsId
    @JoinColumn(name = "rule_id")
    private DynamicRule dynamicRule;

    public RuleStats() {

    }

    public UUID getRuleId() {
        return ruleId;
    }

    public void setRuleId(UUID ruleId) {
        this.ruleId = ruleId;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public DynamicRule getDynamicRule() {
        return dynamicRule;
    }

    public void setDynamicRule(DynamicRule dynamicRule) {
        this.dynamicRule = dynamicRule;
    }
}
