package in.pawsaathi.model;

import jakarta.validation.constraints.NotBlank;

public record AdminDecisionRequest(@NotBlank String status) {}
