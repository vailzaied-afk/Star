package com.example.star.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record RuleStatDto(@JsonProperty("rule_id") UUID ruleId, long count) {
}
