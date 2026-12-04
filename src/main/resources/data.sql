-- Початкові дані додаються лише якщо запису ще немає (скрипт виконується під час кожного запуску)
INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url)
SELECT 'Йога', 'Олена Ковальчук', 60, 12, '/images/cover1.svg'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE title = 'Йога');

INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url)
SELECT 'Кросфіт', 'Андрій Мельник', 45, 8, '/images/cover2.svg'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE title = 'Кросфіт');

INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url)
SELECT 'Пілатес', 'Ірина Бондар', 50, 10, '/images/cover3.svg'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE title = 'Пілатес');

INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url)
SELECT 'Зумба', 'Софія Гриценко', 55, 15, '/images/cover4.svg'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE title = 'Зумба');

INSERT INTO workouts (title, trainer, duration_min, seats_available, cover_url)
SELECT 'Бокс', 'Максим Шевчук', 60, 0, '/images/cover5.svg'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE title = 'Бокс');

INSERT INTO clients (full_name, email, phone, registration_date, membership_until)
SELECT 'Марія Іваненко', 'maria@example.com', '+380501112233', DATE '2026-09-01', DATE '2026-12-31'
WHERE NOT EXISTS (SELECT 1 FROM clients WHERE email = 'maria@example.com');

INSERT INTO clients (full_name, email, phone, registration_date, membership_until)
SELECT 'Олег Петренко', 'oleg@example.com', '+380671234567', DATE '2026-09-15', DATE '2027-03-15'
WHERE NOT EXISTS (SELECT 1 FROM clients WHERE email = 'oleg@example.com');

INSERT INTO bookings (workout_id, client_id, booking_date, status)
SELECT w.id, c.id, DATE '2026-10-01', 'BOOKED'
FROM workouts w, clients c
WHERE w.title = 'Йога' AND c.email = 'maria@example.com'
  AND NOT EXISTS (SELECT 1 FROM bookings);
