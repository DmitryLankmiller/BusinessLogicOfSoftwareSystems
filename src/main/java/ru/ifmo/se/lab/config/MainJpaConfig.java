package ru.ifmo.se.lab.config;

import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.persistenceunit.PersistenceManagedTypes;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import jakarta.persistence.EntityManagerFactory;
import ru.ifmo.se.lab.model.Accommodation;
import ru.ifmo.se.lab.model.Booking;
import ru.ifmo.se.lab.model.BookingRequest;
import ru.ifmo.se.lab.model.User;
import ru.ifmo.se.lab.repository.payment.PaymentConfirmationRepository;
import ru.ifmo.se.lab.repository.payment.PaymentDataRepository;

@Configuration
@EnableJpaRepositories(
        basePackages = "ru.ifmo.se.lab.repository",
        excludeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {PaymentDataRepository.class, PaymentConfirmationRepository.class}),
        entityManagerFactoryRef = "mainEntityManagerFactory",
        transactionManagerRef = "transactionManager")
public class MainJpaConfig {

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean mainEntityManagerFactory(
            @Qualifier("mainDataSource") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setJtaDataSource(dataSource);
        factory.setManagedTypes(PersistenceManagedTypes.of(
                User.class.getName(),
                Accommodation.class.getName(),
                Booking.class.getName(),
                BookingRequest.class.getName()));
        factory.setPersistenceUnitName("main");
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factory.setJpaPropertyMap(Map.of(
                "jakarta.persistence.transactionType",
                "JTA",
                "hibernate.hbm2ddl.auto",
                "validate",
                "hibernate.transaction.jta.platform",
                "org.hibernate.engine.transaction.jta.platform.internal.JBossStandAloneJtaPlatform",
                "hibernate.transaction.coordinator_class",
                "jta"));
        return factory;
    }

    @Bean
    @Primary
    public EntityManagerFactory entityManagerFactory(
            @Qualifier("mainEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return entityManagerFactory;
    }
}
