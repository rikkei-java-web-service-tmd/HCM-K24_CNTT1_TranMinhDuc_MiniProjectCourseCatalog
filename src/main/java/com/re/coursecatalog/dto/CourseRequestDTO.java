package com.re.coursecatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CourseRequestDTO {

    @NotBlank(message = "Course name is required")
    private String name;

    private String description;

    @NotNull(message = "Course price is required")
    @Positive(message = "Course price must be greater than 0")
    private Double price;

    public CourseRequestDTO() {
    }

    public CourseRequestDTO(String name, String description, Double price) {
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
