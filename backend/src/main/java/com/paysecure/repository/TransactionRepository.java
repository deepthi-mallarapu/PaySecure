package com.paysecure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paysecure.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByOrderId(String orderId);
}