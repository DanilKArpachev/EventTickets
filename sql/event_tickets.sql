-- База «Билеты на ивенты» (PostgreSQL)
-- 1) В pgAdmin создайте базу event_tickets
-- 2) Откройте Query Tool на ней и выполните этот скрипт (F5)
-- Внимание: повторный запуск удаляет все данные и создаёт их заново.

DROP TABLE IF EXISTS tickets, orders, customers, seats, events, venues CASCADE;

-- Площадки
CREATE TABLE venues (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    city          VARCHAR(60)  NOT NULL,
    address       VARCHAR(150) NOT NULL,
    rows_count    INT NOT NULL CHECK (rows_count BETWEEN 1 AND 20),
    seats_per_row INT NOT NULL CHECK (seats_per_row BETWEEN 1 AND 24)
);

-- Ивенты (type определяет класс в Java: Concert, StandUp, Festival)
CREATE TABLE events (
    id          SERIAL PRIMARY KEY,
    type        VARCHAR(20)   NOT NULL CHECK (type IN ('CONCERT', 'STANDUP', 'FESTIVAL')),
    title       VARCHAR(120)  NOT NULL,
    description VARCHAR(500)  NOT NULL DEFAULT '',
    venue_id    INT           NOT NULL REFERENCES venues (id),
    event_date  TIMESTAMP     NOT NULL,
    base_price  NUMERIC(10,2) NOT NULL CHECK (base_price > 0)
);

-- Места на конкретный ивент
CREATE TABLE seats (
    id         SERIAL PRIMARY KEY,
    event_id   INT NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    row_num    INT NOT NULL,
    seat_num   INT NOT NULL,
    status     VARCHAR(10) NOT NULL DEFAULT 'FREE' CHECK (status IN ('FREE', 'HELD', 'SOLD')),
    held_by    VARCHAR(40),          -- кто временно забронировал (номер сессии)
    held_until TIMESTAMPTZ,          -- до какого времени держится бронь
    UNIQUE (event_id, row_num, seat_num)
);

-- Покупатели
CREATE TABLE customers (
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20)  NOT NULL
);

-- Заказы
CREATE TABLE orders (
    id          SERIAL PRIMARY KEY,
    customer_id INT           NOT NULL REFERENCES customers (id),
    discount    VARCHAR(60)   NOT NULL,
    total       NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Билеты (не существуют без заказа — композиция)
CREATE TABLE tickets (
    id       SERIAL PRIMARY KEY,
    order_id INT           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    seat_id  INT           NOT NULL REFERENCES seats (id),
    code     VARCHAR(20)   NOT NULL UNIQUE,
    price    NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    status   VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'REFUNDED'))
);

-- На одно место — только один действующий билет (защита на уровне базы)
CREATE UNIQUE INDEX one_active_ticket_per_seat ON tickets (seat_id) WHERE status = 'ACTIVE';
CREATE INDEX idx_tickets_order ON tickets (order_id);
CREATE INDEX idx_orders_customer ON orders (customer_id);

-- ===== Тестовые данные (названия выдуманы) =====
INSERT INTO venues (name, city, address, rows_count, seats_per_row) VALUES
    ('Medeu Hall',      'Алматы', 'пр. Достык, 100',   10, 14),
    ('Клуб «Подвал»',   'Алматы', 'ул. Панфилова, 20',  6, 10),
    ('Astana Stage',    'Астана', 'пр. Мира, 5',       12, 16);

-- Даты считаются от сегодняшнего дня, поэтому афиша всегда актуальна
INSERT INTO events (type, title, description, venue_id, event_date, base_price) VALUES
    ('CONCERT',  'Ночные огни',        'Большой сольный концерт с живым оркестром.',      1, CURRENT_DATE + 12 + TIME '19:00', 9000),
    ('STANDUP',  'Без цензуры',        'Открытый микрофон: шесть комиков за вечер.',      2, CURRENT_DATE + 5  + TIME '20:00', 4500),
    ('FESTIVAL', 'Anime Fest Almaty',  'Косплей, лекции, показы и ярмарка.',              1, CURRENT_DATE + 45 + TIME '11:00', 7000),
    ('CONCERT',  'Indie Weekend',      'Четыре молодые группы на одной сцене.',           3, CURRENT_DATE + 20 + TIME '18:30', 8000),
    ('STANDUP',  'Студенческий вечер', 'Шутки про сессию, дедлайны и общежитие.',         2, CURRENT_DATE + 9  + TIME '19:30', 3500),
    ('FESTIVAL', 'Street Food & Music','Уличная еда, диджеи и мастер-классы.',            3, CURRENT_DATE + 15 + TIME '12:00', 6000);

-- Для каждого ивента создаём все места его площадки
INSERT INTO seats (event_id, row_num, seat_num)
SELECT e.id, r, s
FROM events e
JOIN venues v ON v.id = e.venue_id
CROSS JOIN LATERAL generate_series(1, v.rows_count) r
CROSS JOIN LATERAL generate_series(1, v.seats_per_row) s
ORDER BY e.id, r, s;

SELECT e.title, COUNT(*) AS seats FROM events e JOIN seats s ON s.event_id = e.id GROUP BY e.id ORDER BY e.id;
