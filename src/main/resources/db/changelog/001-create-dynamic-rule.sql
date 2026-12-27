--liquibase formatted sql

--changeset star:001-create-dynamic-rule
CREATE TABLE IF NOT EXISTS dynamic_rule (
    id UUID PRIMARY KEY,
    product_name VARCHAR(255) NOT NULL,
    product_id UUID NOT NULL,
    product_text TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS rule_query (
    id UUID PRIMARY KEY,
    query VARCHAR(255) NOT NULL,
    negate BOOLEAN NOT NULL,
    dynamic_rule_id UUID NOT NULL,
    CONSTRAINT fk_rule_query_dynamic_rule
        FOREIGN KEY (dynamic_rule_id) REFERENCES dynamic_rule (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS rule_query_arguments (
    rule_query_id UUID NOT NULL,
    arguments VARCHAR(255),
    arg_order INT NOT NULL,
    CONSTRAINT fk_rule_query_arguments_rule_query
        FOREIGN KEY (rule_query_id) REFERENCES rule_query (id) ON DELETE CASCADE
);
