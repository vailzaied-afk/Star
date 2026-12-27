package com.example.star.entity;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
public class RuleQuery {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String query;
    private boolean negate;
    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn(name = "arg_order")
    private List<String> arguments;

    @ManyToOne
    @JoinColumn(name = "dynamic_rule_id")
    private DynamicRule dynamicRule;

    public RuleQuery() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public boolean isNegate() {
        return negate;
    }

    public void setNegate(boolean negate) {
        this.negate = negate;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public void setArguments(List<String> arguments) {
        this.arguments = arguments;
    }

    public DynamicRule getDynamicRule() {
        return dynamicRule;
    }

    public void setDynamicRule(DynamicRule dynamicRule) {
        this.dynamicRule = dynamicRule;
    }
}
