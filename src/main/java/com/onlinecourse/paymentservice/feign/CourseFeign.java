package com.onlinecourse.paymentservice.feign;

import com.onlinecourse.paymentservice.config.FeignConfig;
import com.onlinecourse.paymentservice.model.CourseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for Course Service
 * Communicates directly with COURSE-SERVICE via Eureka
 */
@FeignClient(name = "COURSE-SERVICE", configuration = FeignConfig.class)
public interface CourseFeign {

    /**
     * Get course information for payment processing
     */
    @GetMapping("/api/course-service/course/payment")
    ResponseEntity<CourseResponse> getCoursePayment(@RequestParam("courseId") Long courseId,
                                                     @RequestParam("userId") Long userId);

    /**
     * Enroll user in a course after successful payment
     */
    @PostMapping("/api/course-service/course/enrolled")
    ResponseEntity<?> addEnrolled(@RequestParam("userId") Long userId,
                                  @RequestParam("courseId") Long courseId);
}
