package com.onlinecourse.paymentservice.repo;

import com.onlinecourse.paymentservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {
	java.util.List<Order> findAllByUserId(Long userId);
}
