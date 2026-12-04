package ua.edu.fitness;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/workouts")
public class WorkoutController {

    private static final String DEFAULT_COVER = "/images/default.svg";

    private final FitnessStore store;

    public WorkoutController(FitnessStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Workout> getAll() {
        return store.workouts();
    }

    @GetMapping("/{id}")
    public Workout getById(@PathVariable long id) {
        Workout workout = store.workout(id);
        if (workout == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заняття не знайдено");
        }
        return workout;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout create(@RequestBody CreateWorkoutRequest request) {
        validate(request);
        return store.addWorkout(request, cover(request));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long id, @RequestBody CreateWorkoutRequest request) {
        validate(request);
        if (!store.updateWorkout(id, request, cover(request))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заняття не знайдено");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!store.deleteWorkout(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заняття не знайдено");
        }
    }

    private static String cover(CreateWorkoutRequest r) {
        return r.coverUrl() == null || r.coverUrl().isBlank() ? DEFAULT_COVER : r.coverUrl().trim();
    }

    private static void validate(CreateWorkoutRequest r) {
        if (r.title() == null || r.title().isBlank() || r.trainer() == null || r.trainer().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Назва й тренер обов’язкові");
        }
        if (r.durationMin() == null || r.durationMin() < 10 || r.durationMin() > 240) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тривалість має бути від 10 до 240 хвилин");
        }
        if (r.seatsAvailable() == null || r.seatsAvailable() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Кількість місць не може бути від’ємною");
        }
    }
}
