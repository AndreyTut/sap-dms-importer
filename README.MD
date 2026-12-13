# SAP-DMS Importer

Застосунок для зіставлення трансформаторних підстанцій SAP та DMS,
імпорту відключень із CSV-файлів та роботи з ними через REST API.

## Вимоги до середовища

- Java 17 або новіша
- Maven
- PostgreSQL

## Підготовка бази даних

1. Створити базу даних PostgreSQL.
2. Виконати скрипт `db/schema.sql` у створеній базі даних.
3. Налаштувати параметри підключення.

## Конфігурація

Параметри застосунку задаються через `application.properties`
або змінні середовища.

| Змінна      | Значення за замовчуванням                |
|-------------|------------------------------------------|
| DB_URL      | jdbc:postgresql://localhost:5433/outages |
| DB_USERNAME | outages                                  |
| DB_PASSWORD | outages                                  |
| SERVER_PORT | 8080                                     |

Якщо PostgreSQL працює на стандартному порту 5432,
необхідно відповідно змінити DB_URL.

## Збірка проєкту

Перед збіркою необхідно запустити PostgreSQL та підготувати
базу даних, оскільки тест Spring-контексту потребує підключення до БД.

З кореневого каталогу проєкту виконати:

mvn clean package


Зібраний JAR-файл буде розташований у каталозі `target`.

## Запуск застосунку

Усі команди виконуються з кореневого каталогу проєкту.

### 1. Побудова мапінгу SAP – DMS


java -jar target/sap-dms-importer-0.0.1-SNAPSHOT.jar mapping data/


### 2. Імпорт першого файлу відключень


java -jar target/sap-dms-importer-0.0.1-SNAPSHOT.jar outages data/sap_outages_1.csv


### 3. Повторний імпорт першого файлу

java -jar target/sap-dms-importer-0.0.1-SNAPSHOT.jar outages data/sap_outages_1.csv


При повторному імпорті таблиця `outage` не змінюється.
Інформація про новий запуск та зауваження записується
в таблиці `import_run` та `import_issue`.

### 4. Імпорт другого файлу відключень


java -jar target/sap-dms-importer-0.0.1-SNAPSHOT.jar outages data/sap_outages_2.csv

Нові відключення додаються, наявні оновлюються лише
за умови отримання новішої версії запису.

Файл `map_codes.csv` повинен знаходитися в тому самому
каталозі, що й файл відключень.

### 5. Запуск REST API


java -jar target/sap-dms-importer-0.0.1-SNAPSHOT.jar serve


За замовчуванням сервер доступний за адресою
http://localhost:8080.

## REST API

### Отримання відключення

GET /api/outages/{sapOutageId}

Приклад:


curl http://localhost:8080/api/outages/4000100397


### Створення або оновлення мапінгу

PUT /api/mapping/{sapCode}

Приклад:


curl -X PUT http://localhost:8080/api/mapping/AX-11-TS0055 \
  -H "Content-Type: application/json" \
  -d '{"dmsCode":"KT.55.11"}'


DMS-код повинен існувати в `dms_object` та не бути
зіставленим з іншою ТП.

Ручна зміна мапінгу не змінює раніше імпортовані
відключення. Повторний запуск `mapping` будує мапінг заново.
