package ua.edu.fitness;

import java.time.LocalDate;

public record Client(long id, String fullName, String email, String phone,
                     LocalDate registrationDate, LocalDate membershipUntil) {
}
