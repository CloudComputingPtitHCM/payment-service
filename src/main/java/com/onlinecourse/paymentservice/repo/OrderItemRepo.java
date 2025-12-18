package com.onlinecourse.paymentservice.repo;

import com.onlinecourse.paymentservice.model.Order;
import com.onlinecourse.paymentservice.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {
    OrderItem findByOrOrder(Order order);
}
