package ru.ifmo.se.lab.config;

import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.persistenceunit.PersistenceManagedTypes;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import ru.ifmo.se.lab.model.PaymentConfirmation;
import ru.ifmo.se.lab.model.PaymentData;
import ru.ifmo.se.lab.model.YookassaPaymentData;
import ru.ifmo.se.lab.repository.payment.PaymentConfirmationRepository;

@Configuration
@EnableJpaRepositories(
        basePackageClasses = PaymentConfirmationRepository.class,
        entityManagerFactoryRef = "paymentEntityManagerFactory",
        transactionManagerRef = "transactionManager")
public class PaymentJpaConfig {

    @Bean
    public LocalContainerEntityManagerFactoryBean paymentEntityManagerFactory(
            @Qualifier("paymentDataSource") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setJtaDataSource(dataSource);
        factory.setManagedTypes(PersistenceManagedTypes.of(
                PaymentData.class.getName(),
                YookassaPaymentData.class.getName(),
                PaymentConfirmation.class.getName()));
        factory.setPersistenceUnitName("payment");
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
}
