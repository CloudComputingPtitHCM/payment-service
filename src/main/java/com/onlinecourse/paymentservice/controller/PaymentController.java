package com.onlinecourse.paymentservice.controller;

import com.onlinecourse.paymentservice.feign.CourseFeign;
import com.onlinecourse.paymentservice.model.CourseResponse;
import com.onlinecourse.paymentservice.service.OrderService;
import com.onlinecourse.paymentservice.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/payment-service")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;
    private final CourseFeign courseFeign;
    private final TransactionService transactionService;


    @GetMapping("")
    public ResponseEntity<String> getPayment() {
        return ResponseEntity.ok("Payment service is running");
    }

    @PostMapping("payment/course/{courseId}")
    public ResponseEntity<?> createPayment(@PathVariable("courseId") Long courseId,
                                           @RequestHeader("X-User-Id") String userId,
                                           @RequestHeader("X-User-Role") String role) {
        try {

            if (role == null || role.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid role");
            }
            if (userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid user id");
            }
            if (courseId == null) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid course id");
            }
            CourseResponse dto = courseFeign.getCoursePayment(courseId, Long.parseLong(userId)).getBody();
            return ResponseEntity.ok(orderService.createOrder(Long.parseLong(userId), courseId, dto.getPrice()));
        }catch(Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("payment/check/{orderId}")
    public ResponseEntity<?> checkPaymentStatus(@PathVariable Long orderId,
                                                @RequestHeader("X-User-Id") String userId,
                                                @RequestHeader("X-User-Role") String role) {
        try{
            if(userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid user id");
            }
            if(orderId == null) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid order id");
            }
            if(role == null || role.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid role");
            }

            orderService.checkPaymentStatus(Long.parseLong(userId), orderId);
            return ResponseEntity.ok().build();
        }catch(Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("payment/simulate/{orderId}")
    public ResponseEntity<?> simulatePayment(@PathVariable Long orderId,
                                              @RequestHeader("X-User-Id") String userId,
                                              @RequestHeader("X-User-Role") String role) {
        try{
            if(userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid user id");
            }
            if(orderId == null) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid order id");
            }
            if(role == null || role.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid role");
            }

            transactionService.markTransactionSucceeded(orderId);
            // after marking transaction as succeeded, perform the same check flow to update order and enroll user
            orderService.checkPaymentStatus(Long.parseLong(userId), orderId);
            return ResponseEntity.ok().build();
        }catch(Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("orders")
    public ResponseEntity<?> getOrders(@RequestHeader("X-User-Id") String userId) {
        try{
            if (userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_FORBIDDEN).body("Invalid user id");
            }
            return ResponseEntity.ok(orderService.getOrdersByUser(Long.parseLong(userId)));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("revenue/total")
    public ResponseEntity<Double> getTotalRevenue() {
        try {
            return ResponseEntity.ok(transactionService.getTotalRevenue());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(0.0);
        }
    }
}
