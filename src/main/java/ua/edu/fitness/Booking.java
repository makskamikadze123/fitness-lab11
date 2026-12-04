package ua.edu.fitness;

import java.time.LocalDate;

public record Booking(long id, long workoutId, long clientId, LocalDate bookingDate, String status) {
}
