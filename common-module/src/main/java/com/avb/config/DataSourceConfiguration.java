package com.avb.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfiguration{
    @Bean
    public DataSourceInitializer avbDataSourceInitializer(
            @Qualifier("avbDataSource") DataSource dataSource) {
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("liquibase/scripts/schema-init.sql"));

        initializer.setDatabasePopulator(populator);
        return initializer;
    }

    @Bean(name = "avbDataSource")
    public DataSource avbDataSource(
            @Value("${application.url}") String url,
            @Value("${application.username}") String username,
            @Value("${application.password}") String password
    ) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName("org.postgresql.Driver");
        return dataSource;
    }

    @Bean(name = "avbJdbcTemplate")
    public JdbcTemplate avbJdbcTemplate(
            @Qualifier("avbDataSource") DataSource dataSource
    ) {
        return new JdbcTemplate(dataSource);
    }
}