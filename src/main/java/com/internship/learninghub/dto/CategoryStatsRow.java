package com.internship.learninghub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryStatsRow {
    private String category;
    private long   enrollmentCount;
    private double avgRating;
}
