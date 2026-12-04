package ua.edu.fitness;

import java.time.LocalDate;

public record CreateBookingRequest(Long workoutId, Long clientId, LocalDate bookingDate, String status) {
}
