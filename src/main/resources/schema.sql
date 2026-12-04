CREATE TABLE IF NOT EXISTS workouts (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(200) NOT NULL,
    trainer           VARCHAR(100) NOT NULL,
    duration_min      INT NOT NULL,
    seats_available   INT NOT NULL,
    cover_url         VARCHAR(300)
);

CREATE TABLE IF NOT EXISTS clients (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name           VARCHAR(100) NOT NULL,
    email               VARCHAR(100) NOT NULL UNIQUE,
    phone               VARCHAR(20),
    registration_date   DATE NOT NULL,
    membership_until    DATE
);

CREATE TABLE IF NOT EXISTS bookings (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    workout_id    BIGINT NOT NULL,
    client_id     BIGINT NOT NULL,
    booking_date  DATE NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    CONSTRAINT fk_bookings_workout FOREIGN KEY (workout_id) REFERENCES workouts(id),
    CONSTRAINT fk_bookings_client  FOREIGN KEY (client_id)  REFERENCES clients(id),
    CONSTRAINT ck_bookings_status  CHECK (status IN ('BOOKED', 'ATTENDED', 'CANCELLED', 'NO_SHOW'))
);
