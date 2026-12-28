package in.pawsaathi.model;

import jakarta.validation.constraints.NotBlank;

public record AdminCustomerStatusRequest(@NotBlank String status) {}
