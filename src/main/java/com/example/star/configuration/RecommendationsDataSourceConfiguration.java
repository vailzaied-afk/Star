package com.example.star.configuration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class RecommendationsDataSourceConfiguration {
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.rules")
    public DataSource rulesDataSource(){
        return DataSourceBuilder.create().build();
    }
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.transactions")
    public DataSource transactionsDataSource(){
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate recommendationsJdbcTemplate(@Qualifier("transactionsDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

}
