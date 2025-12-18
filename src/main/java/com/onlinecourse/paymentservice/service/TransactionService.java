package com.onlinecourse.paymentservice.service;

import com.onlinecourse.paymentservice.enumerate.PaymentMethod;
import com.onlinecourse.paymentservice.enumerate.TransactionStatus;
import com.onlinecourse.paymentservice.model.Order;
import com.onlinecourse.paymentservice.model.Transaction;
import com.onlinecourse.paymentservice.repo.TransactionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepo transactionRepo;
    private final com.onlinecourse.paymentservice.repo.OrderRepo orderRepo;

    public void createTransaction(Order order) {
        try{
            Transaction transaction = Transaction.builder()
                    .paymentMethod(PaymentMethod.VNPAY)
                    .order(order)
                    .status(TransactionStatus.PENDING)
                    .paidAt(LocalDateTime.now())
                    .transactionCode("")
                    .build();

            transactionRepo.save(transaction);

        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
    public void markTransactionSucceeded(Long orderId) {
        try{
            Order order = orderRepo.findById(orderId).orElseThrow(
                    () -> new RuntimeException("Order not found")
            );

            Transaction transaction = transactionRepo.findByOrder(order);
            if(transaction == null){
                throw new RuntimeException("Transaction not found");
            }

            transaction.setStatus(TransactionStatus.SUCCEEDED);
            transaction.setPaidAt(LocalDateTime.now());
            transactionRepo.save(transaction);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    public Double getTotalRevenue() {
        try {
            return transactionRepo.findAll().stream()
                    .filter(t -> t.getStatus() == TransactionStatus.SUCCEEDED)
                    .mapToDouble(t -> t.getOrder().getTotalAmount())
                    .sum();
        } catch (Exception e) {
            return 0.0;
        }
    }
}
