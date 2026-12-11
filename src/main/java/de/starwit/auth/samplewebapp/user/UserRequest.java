package de.starwit.auth.samplewebapp.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UserRequest(
        @NotBlank String firstname,
        @NotBlank String lastname,
        @NotNull LocalDate birthday) {
}
