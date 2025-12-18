package com.onlinecourse.paymentservice.service;

import com.onlinecourse.paymentservice.model.Order;
import com.onlinecourse.paymentservice.model.OrderItem;
import com.onlinecourse.paymentservice.repo.OrderItemRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepo orderItemRepo;

    public void createOrderItem(Order order, Long courseId) {
        OrderItem orderItem = OrderItem.builder()
                .courseId(courseId)
                .order(order)
                .price(order.getTotalAmount())
                .build();
        orderItemRepo.save(orderItem);
    }
}
