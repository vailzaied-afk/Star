package com.example.star.model;

import java.util.List;

public record RuleQueryDto(String query, List<String> arguments, boolean negate) {

}
