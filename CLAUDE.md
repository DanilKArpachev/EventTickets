# Билеты на ивенты — памятка для Claude Code

Экзаменационный проект по ООП на Java (тема 6 «Сайт для покупки билетов на ивенты»), 3 курс.
Авторы: Карпачев Данил, Гвоздев Антон. Стек: Java 21+, Maven, Swing, JDBC, PostgreSQL.

## Правила
- Отвечай по-русски, просто: авторы учатся и должны сами объяснить каждый класс на защите.
- После каждой правки кратко объясни, что изменилось, какой принцип ООП это показывает
  и какой вопрос может задать преподаватель.
- Делай по одной задаче за раз. Проверяй сборку: `mvn -q compile` (или Build в IntelliJ).
- Слои: `ui → service → repository → PostgreSQL`. SQL только в `repository/postgres`,
  проверки и правила только в `service` и `model`, в обработчиках кнопок логики нет.
- Все запросы к базе из окна идут через `thread/Background`; Swing меняем только в потоке интерфейса.
- Только `PreparedStatement` и try-with-resources. Новые библиотеки не добавляй без спроса.
- `db.properties` с паролем не коммитить и не выводить.
- Не перезапускай `sql/event_tickets.sql` без спроса: он удаляет все данные.
- Цвета, шрифты и кнопки бери из `ui/Theme`.

## Что уже работает
Афиша (поиск, фильтры, сортировка), схема зала с бронью на 5 минут, промокоды
`STUDENT` и `GROUP` (от 4 билетов), покупка в транзакции, «Мои билеты» и возврат.

## Где что показывать на защите
| Тема | Где |
|---|---|
| Абстракция, наследование | `BaseEntity → Event → Concert / StandUp / Festival` |
| Полиморфизм | `Event.calculatePrice()` → `priceFactor()` у наследников |
| Инкапсуляция | `private final` поля, конструктор `Ticket` закрыт для других пакетов |
| Композиция | `Order` сам создаёт свои `Ticket` |
| Агрегация | `Event` → `Venue` |
| Ассоциация | `Order` → `Customer` |
| Зависимость | `BookingService.buy()` использует `PromoCodes` |
| Singleton / Factory | `DBConnection` / `EventFactory`, `RepositoryFactory` |
| Strategy / Observer | `model/discount` / `ObservableService` |
| Коллекции | `Map` — кэш ивентов и выбранные места, `Set` — города, `List` — билеты |
| Потоки | `HoldExpiryTask`, `Background` |
| Исключения | `ValidationException`, `SeatAlreadyTakenException` (throw / throws / try-catch) |

## Осталось сделать
1. **Админ-панель**: страница `AdminPage extends Page`, таблица ивентов, Add / Edit / Delete.
   Методы `add`, `update`, `delete`, `getVenues` в `EventService` уже готовы и проверены.
   Подключить одной строкой `addPage(...)` в `MainFrame`. Площадку при Edit менять нельзя.
2. **Статистика**: `StatsRepository` + `StatsService` + `StatsPage`: продано билетов, выручка,
   топ ивентов, заполненность. Считать только билеты со статусом `ACTIVE`.
3. **Тесты** JUnit 5: цены трёх типов ивентов, скидки, сумма заказа.
4. По желанию: QR-код билета, вход с ролями.
