# 🚕 Taxi — система заказа такси (Java, ООП)

Консольное приложение для небольшой службы такси. Учебный проект уровня «начинающий+»:
показывает, как разбить задачу на классы и слои. Без БД и без библиотек — данные в CSV.

## Запуск

Нужна Java 17+ (JDK).

```bash
./build.sh run    # собрать и запустить
./build.sh test   # собрать и прогнать проверки
```

При первом запуске создаются 3 демо-водителя (economy / comfort / business) и папка `data/`.

## Что умеет

1. Создать заявку (стоимость = километры × тариф типа авто)
2. Назначить водителя (только свободного и с подходящим типом авто)
3. Начать / завершить поездку (водитель снова становится FREE)
4. Отменить заявку (из статусов NEW и ASSIGNED)
5. Таблица заявок, список водителей
6. Отчёты: сумма и количество поездок по клиентам и по водителям
7. Всё сохраняется в CSV и загружается при старте

Статусы заявки: `NEW → ASSIGNED → IN_PROGRESS → FINISHED`, отмена `→ CANCELED`.

## Структура

```
src/main/java/taxi
├── domain/      Person → Customer, Driver; Trip, Tariff, TariffCatalog, enum-ы (правила тут)
├── storage/     AbstractFileStorage<T> → CsvTripStorage / CsvDriverStorage / CsvCustomerStorage
├── repository/  AbstractRepository<T>: кэш в памяти + выдача id, хранилище внутри (композиция)
├── service/     TripService: сценарии, согласованность заявки и водителя
├── report/      Report → AbstractReport → CustomerReport, DriverReport
├── view/        ConsoleView: весь ввод-вывод
├── App.java     меню диспетчера
└── Main.java    сборка объектов
```

## Идеи ООП, которые здесь показаны

- **Наследование**: `Person → Customer/Driver`, `AbstractFileStorage → Csv*Storage`, `AbstractReport → *Report`.
- **Композиция**: репозиторий *содержит* хранилище, сервис *содержит* репозитории.
- **Инкапсуляция**: смена статуса только через методы `Trip` (`assignDriver`, `start`, `finish`, `cancel`), возвращающие `boolean`.
- **Слои**: домен не знает про файлы и консоль.
- **Расширяемость**: новый тариф — одна строка `tariffs.add(...)` в `Main`; новый отчёт — новый наследник `AbstractReport`.

## Что можно доделать

- `JsonTripStorage` вместо CSV (домен, репозиторий и сервис менять не придётся)
- отчёт `CancelledTripsReport`
- новый тип авто (`CarType.MINIVAN`) + тариф для него
