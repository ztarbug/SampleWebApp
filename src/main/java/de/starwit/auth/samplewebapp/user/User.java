package de.starwit.auth.samplewebapp.user;

import java.time.LocalDate;
import java.util.UUID;

public record User(UUID id, String firstname, String lastname, LocalDate birthday) {
}
