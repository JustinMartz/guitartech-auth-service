package tech.guitar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerificationCodeDto(
    @NotBlank
        @Size(min = 6, max = 6, message = "Verification code must be six (6) characters.")
        @Pattern(
            regexp = "^[a-zA-Z0-9]+$",
            message = "Verification code must be all alphanumeric characters.")
        @JsonProperty("verification_code")
        String verificationCode) {}
