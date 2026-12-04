package ua.edu.fitness;

import java.util.List;
import java.util.Set;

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
@RequestMapping("/bookings")
public class BookingController {

    private static final Set<String> STATUSES = Set.of("BOOKED", "ATTENDED", "CANCELLED", "NO_SHOW");

    private final FitnessStore store;

    public BookingController(FitnessStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Booking> getAll() {
        return store.bookings();
    }

    /** Записи разом із назвою заняття та іменем клієнта (SQL JOIN). */
    @GetMapping("/details")
    public List<BookingView> getDetails() {
        return store.bookingDetails();
    }

    @GetMapping("/{id}")
    public Booking getById(@PathVariable long id) {
        Booking booking = store.booking(id);
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запис не знайдено");
        }
        return booking;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@RequestBody CreateBookingRequest request) {
        return store.addBooking(request, validate(request));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long id, @RequestBody CreateBookingRequest request) {
        if (!store.updateBooking(id, request, validate(request))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запис не знайдено");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!store.deleteBooking(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запис не знайдено");
        }
    }

    /** Перевіряє дані запису та повертає статус (за замовчуванням BOOKED). */
    private static String validate(CreateBookingRequest r) {
        if (r.workoutId() == null || r.clientId() == null || r.bookingDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Заняття, клієнт і дата запису обов’язкові");
        }
        String status = r.status() == null || r.status().isBlank() ? "BOOKED" : r.status().trim();
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Статус має бути одним із: BOOKED, ATTENDED, CANCELLED, NO_SHOW");
        }
        return status;
    }
}
