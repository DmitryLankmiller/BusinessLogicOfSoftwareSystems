package ru.ifmo.se.lab.repository.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ru.ifmo.se.lab.model.PaymentData;

@Repository
public interface PaymentDataRepository extends JpaRepository<PaymentData, Integer> {
}
