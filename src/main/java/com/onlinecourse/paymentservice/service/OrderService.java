package com.onlinecourse.paymentservice.service;

import com.onlinecourse.paymentservice.enumerate.OrderStatus;
import com.onlinecourse.paymentservice.enumerate.TransactionStatus;
import com.onlinecourse.paymentservice.feign.CourseFeign;
import com.onlinecourse.paymentservice.model.Order;
import com.onlinecourse.paymentservice.model.OrderItem;
import com.onlinecourse.paymentservice.model.Transaction;
import com.onlinecourse.paymentservice.repo.OrderItemRepo;
import com.onlinecourse.paymentservice.repo.OrderRepo;
import com.onlinecourse.paymentservice.repo.TransactionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final OrderItemService orderItemService;
    private final TransactionService transactionService;
    private final OrderItemRepo orderItemRepo;
    private final TransactionRepo transactionRepo;
    private final CourseFeign courseFeign;


    public Order createOrder(Long userId, Long courseId, Double totalAmount) {
        try{
            if(userId == null || courseId == null || totalAmount == null){
                throw new RuntimeException("userId or courseId or totalAmount is null");
            }
            Order order = new Order();
            order.setUserId(userId);
            order.setStatus(OrderStatus.PENDING);
            order.setTotalAmount(totalAmount);
            order.setCreatedAt(LocalDate.now());
            order = orderRepo.save(order);

            orderItemService.createOrderItem(order, courseId);

            transactionService.createTransaction(order);

            return order;


        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    public void checkPaymentStatus(Long userId, Long orderId){
        try{
        Order order = orderRepo.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order not found")
        );

        OrderItem orderItem = orderItemRepo.findByOrOrder(order);
        if(orderItem == null){
            throw new RuntimeException("Order have no item");
        }

            Transaction transaction = transactionRepo.findByOrder(order);
            if(transaction == null){
                throw new RuntimeException("Transaction not found");
            }
            if (transaction.getStatus().equals(TransactionStatus.PENDING) || transaction.getStatus().equals(TransactionStatus.FAILED)){
                throw new RuntimeException("Transaction is not paid or failed");
            }

            order.setStatus(OrderStatus.PAID);
            orderRepo.save(order);

            courseFeign.addEnrolled(userId, orderItem.getCourseId());
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public java.util.List<Order> getOrdersByUser(Long userId) {
        try{
            return orderRepo.findAllByUserId(userId);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

}
