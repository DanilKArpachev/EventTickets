# Билеты на ивенты

Настольное приложение на Java Swing: афиша, выбор мест на схеме зала, покупка и возврат билетов.

**Авторы:** Карпачев Данил, Гвоздев Антон, группа 24.246

## Запуск
1. В pgAdmin создайте базу `event_tickets` и выполните на ней `sql/event_tickets.sql`.
2. Скопируйте `src/main/resources/db.properties.example` в `db.properties` и впишите свой пароль PostgreSQL.
3. Откройте папку в IntelliJ IDEA, загрузите Maven (Ctrl + Shift + O), запустите `org.example.Main`.

## Возможности
- Афиша с поиском, фильтрами по категории и городу, сортировкой.
- Схема зала. Выбранное место бронируется на 5 минут, потом освобождается фоновым потоком.
- Промокоды: `STUDENT` (−10%), `GROUP` (−15%, от 4 билетов).
- «Мои билеты»: поиск по email и возврат.

## Архитектура
`ui → service → repository → PostgreSQL`. Таблицы: `venues`, `events`, `seats`, `customers`, `orders`, `tickets`.
