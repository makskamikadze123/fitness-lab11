package ua.edu.fitness;

public record CreateWorkoutRequest(String title, String trainer, Integer durationMin,
                                   Integer seatsAvailable, String coverUrl) {
}
