--liquibase formatted sql

--changeset star:002-create-rule-stats
CREATE TABLE rule_stats (
    rule_id UUID PRIMARY KEY,
    count BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_rule_stats_dynamic_rule
        FOREIGN KEY (rule_id)
        REFERENCES dynamic_rule (id)
        ON DELETE CASCADE
);
