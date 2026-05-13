package ru.ifmo.se.lab.config;

import javax.sql.DataSource;

import org.postgresql.xa.PGXADataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.XADataSourceWrapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.main")
    public XaDataSourceProperties mainDataSourceProperties() {
        return new XaDataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("app.datasource.payment")
    public XaDataSourceProperties paymentDataSourceProperties() {
        return new XaDataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource mainDataSource(
            XADataSourceWrapper xaDataSourceWrapper,
            @Qualifier("mainDataSourceProperties") XaDataSourceProperties properties) throws Exception {
        return xaDataSourceWrapper.wrapDataSource(pgXaDataSource(properties));
    }

    @Bean
    public DataSource paymentDataSource(
            XADataSourceWrapper xaDataSourceWrapper,
            @Qualifier("paymentDataSourceProperties") XaDataSourceProperties properties) throws Exception {
        return xaDataSourceWrapper.wrapDataSource(pgXaDataSource(properties));
    }

    private PGXADataSource pgXaDataSource(XaDataSourceProperties properties) {
        PGXADataSource dataSource = new PGXADataSource();
        dataSource.setUrl(properties.getUrl());
        dataSource.setUser(properties.getUsername());
        dataSource.setPassword(properties.getPassword());
        return dataSource;
    }
}
