package com.challenge.visa.dto;

import jakarta.validation.constraints.*;

public record CardInsertRequest(
        @Pattern(regexp="\\d{13,19}") String pan,
        @NotBlank @Size(max=100) String holderName,
        @Min(1) @Max(12) Integer expiryMonth,
        @Min(2024) Integer expiryYear,
        @Pattern(regexp="\\d{3,4}") String cvv
) {}
