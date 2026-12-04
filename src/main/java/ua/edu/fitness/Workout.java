package ua.edu.fitness;

public record Workout(long id, String title, String trainer, int durationMin,
                      int seatsAvailable, String coverUrl) {
}
