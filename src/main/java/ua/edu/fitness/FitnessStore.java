package ua.edu.fitness;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class FitnessStore {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Workout> WORKOUT = (rs, n) -> new Workout(
            rs.getLong("id"), rs.getString("title"), rs.getString("trainer"),
            rs.getInt("duration_min"), rs.getInt("seats_available"), rs.getString("cover_url"));

    private static final RowMapper<Client> CLIENT = (rs, n) -> new Client(
            rs.getLong("id"), rs.getString("full_name"), rs.getString("email"), rs.getString("phone"),
            rs.getObject("registration_date", LocalDate.class), rs.getObject("membership_until", LocalDate.class));

    private static final RowMapper<Booking> BOOKING = (rs, n) -> new Booking(
            rs.getLong("id"), rs.getLong("workout_id"), rs.getLong("client_id"),
            rs.getObject("booking_date", LocalDate.class), rs.getString("status"));

    private static final RowMapper<BookingView> BOOKING_VIEW = (rs, n) -> new BookingView(
            rs.getLong("id"), rs.getString("title"), rs.getString("full_name"),
            rs.getObject("booking_date", LocalDate.class), rs.getString("status"));

    public FitnessStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Виконує INSERT і повертає ідентифікатор, згенерований базою даних. */
    private long insert(String sql, Object... args) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    // ---------- workouts ----------
    public List<Workout> workouts() {
        return jdbc.query("SELECT * FROM workouts ORDER BY id", WORKOUT);
    }

    public Workout workout(long id) {
        return jdbc.query("SELECT * FROM workouts WHERE id = ?", WORKOUT, id).stream().findFirst().orElse(null);
    }

    public Workout addWorkout(CreateWorkoutRequest w, String cover) {
        long id = insert("INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url) VALUES (?, ?, ?, ?, ?)",
                w.title(), w.trainer(), w.durationMin(), w.seatsAvailable(), cover);
        return workout(id);
    }

    public boolean updateWorkout(long id, CreateWorkoutRequest w, String cover) {
        return jdbc.update("UPDATE workouts SET title=?, trainer=?, duration_min=?, seats_available=?, cover_url=? WHERE id=?",
                w.title(), w.trainer(), w.durationMin(), w.seatsAvailable(), cover, id) > 0;
    }

    public boolean deleteWorkout(long id) {
        return jdbc.update("DELETE FROM workouts WHERE id=?", id) > 0;
    }

    // ---------- clients ----------
    public List<Client> clients() {
        return jdbc.query("SELECT * FROM clients ORDER BY id", CLIENT);
    }

    public Client client(long id) {
        return jdbc.query("SELECT * FROM clients WHERE id = ?", CLIENT, id).stream().findFirst().orElse(null);
    }

    public Client addClient(CreateClientRequest c) {
        long id = insert("INSERT INTO clients (full_name, email, phone, registration_date, membership_until) VALUES (?, ?, ?, ?, ?)",
                c.fullName(), c.email(), c.phone(), c.registrationDate(), c.membershipUntil());
        return client(id);
    }

    public boolean updateClient(long id, CreateClientRequest c) {
        return jdbc.update("UPDATE clients SET full_name=?, email=?, phone=?, registration_date=?, membership_until=? WHERE id=?",
                c.fullName(), c.email(), c.phone(), c.registrationDate(), c.membershipUntil(), id) > 0;
    }

    public boolean deleteClient(long id) {
        return jdbc.update("DELETE FROM clients WHERE id=?", id) > 0;
    }

    // ---------- bookings ----------
    public List<Booking> bookings() {
        return jdbc.query("SELECT * FROM bookings ORDER BY id", BOOKING);
    }

    public Booking booking(long id) {
        return jdbc.query("SELECT * FROM bookings WHERE id = ?", BOOKING, id).stream().findFirst().orElse(null);
    }

    public List<BookingView> bookingDetails() {
        return jdbc.query("SELECT b.id, w.title, c.full_name, b.booking_date, b.status "
                + "FROM bookings b JOIN workouts w ON w.id = b.workout_id "
                + "JOIN clients c ON c.id = b.client_id ORDER BY b.id", BOOKING_VIEW);
    }

    public Booking addBooking(CreateBookingRequest b, String status) {
        long id = insert("INSERT INTO bookings (workout_id, client_id, booking_date, status) VALUES (?, ?, ?, ?)",
                b.workoutId(), b.clientId(), b.bookingDate(), status);
        return booking(id);
    }

    public boolean updateBooking(long id, CreateBookingRequest b, String status) {
        return jdbc.update("UPDATE bookings SET workout_id=?, client_id=?, booking_date=?, status=? WHERE id=?",
                b.workoutId(), b.clientId(), b.bookingDate(), status, id) > 0;
    }

    public boolean deleteBooking(long id) {
        return jdbc.update("DELETE FROM bookings WHERE id=?", id) > 0;
    }
}
