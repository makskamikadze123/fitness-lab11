package ua.edu.fitness;

import java.time.LocalDate;

public record BookingView(long id, String workoutTitle, String clientName,
                          LocalDate bookingDate, String status) {
}
