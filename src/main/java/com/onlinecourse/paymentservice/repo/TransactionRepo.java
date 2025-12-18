package com.onlinecourse.paymentservice.repo;

import com.onlinecourse.paymentservice.model.Order;
import com.onlinecourse.paymentservice.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, Long> {
    Transaction findByOrder(Order order);
}
