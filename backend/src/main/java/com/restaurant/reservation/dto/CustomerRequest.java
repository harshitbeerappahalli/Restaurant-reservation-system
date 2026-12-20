package com.restaurant.reservation.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank(message = "Customer name is required")
        @Size(min = 2, max = 120, message = "Customer name must be between 2 and 120 characters")
        String customerName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "Phone number must be 7 to 20 valid characters")
        String phone,

        @Email(message = "Please enter a valid email address")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        String notes
) {}
