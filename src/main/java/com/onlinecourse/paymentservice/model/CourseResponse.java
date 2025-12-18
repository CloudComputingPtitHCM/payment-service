package com.onlinecourse.paymentservice.model;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CourseResponse {
    private String title;
    private String description;
    private String thumbnail;
    private Double price;
    private int isPublished;

}

