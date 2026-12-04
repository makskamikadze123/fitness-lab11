package ua.edu.fitness;

import java.time.LocalDate;

public record CreateClientRequest(String fullName, String email, String phone,
                                  LocalDate registrationDate, LocalDate membershipUntil) {
}
