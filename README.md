# Викторина ПДД (pddMacOsQwiz)

Настольное приложение-викторина по экзаменационным вопросам ПДД РФ для macOS
(Kotlin + Compose Desktop + PostgreSQL).

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-blue) ![Compose](https://img.shields.io/badge/Compose%20Desktop-1.6.0-blue) ![JDK](https://img.shields.io/badge/JDK-17-orange) ![License: MIT](https://img.shields.io/badge/License-MIT-green)

## Возможности

- Выбор категории экзамена: **A, B** или **C, D**
- Случайная выборка вопросов из базы PostgreSQL (до 10 за раз)
- Вопросы с иллюстрациями (изображения хранятся в БД как bytea)
- Подсчёт результата и экран итогов с возможностью рестарта
- Понятные экраны загрузки, ошибки и пустой выборки

## Технологии

- **Kotlin 1.9.22** + **JetBrains Compose for Desktop 1.6.0** (Material 3)
- **PostgreSQL** (драйвер `postgresql:42.7.3`, пул соединений HikariCP 5.1.0)
- **Gradle 9.4.1** (wrapper в репозитории), JVM toolchain 17
- Ручная DI-контейнерная сборка, слоистая архитектура: UI → ViewModel → Repository → DataSource → БД
- Юнит-тесты ViewModel (kotlin.test + kotlinx-coroutines-test)

## Требования

- **JDK 17** (например, `brew install openjdk@17`)
- **PostgreSQL 14+** (например, `brew install postgresql@18 && brew services start postgresql@18`)
- **Python 3** — только для разового импорта вопросов
- Доступ к интернету для первой сборки Gradle (зависимости тянутся из Maven Central)

## Установка и запуск

### 1. База данных

Создайте базу и примените схему:

```bash
createdb pdd_bot            # или: psql -d postgres -c "CREATE DATABASE pdd_bot;"
psql -d pdd_bot -f db/schema.sql
```

### 2. Наполнение вопросами

Экзаменационные вопросы берутся из открытого набора [etspring/pdd_russia](https://github.com/etspring/pdd_russia):

```bash
git clone https://github.com/etspring/pdd_russia.git .pdd-source
python3 scripts/import_pdd.py        # сгенерирует .pdd-import.sql (вопросы + картинки)
psql -d pdd_bot -f .pdd-import.sql   # импортирует в БД (~1600 вопросов)
```

Если каталог с исходниками лежит не в `.pdd-source`, укажите путь через переменную
окружения: `PDD_SOURCE=/path/to/pdd_russia python3 scripts/import_pdd.py`.

### 3. Конфигурация подключения

Скопируйте шаблон и укажите свои параметры (файл `local.env` не коммитится):

```bash
cp local.env.example local.env
```

| Переменная | По умолчанию                                   | Описание                  |
|------------|------------------------------------------------|---------------------------|
| `DB_URL`   | `jdbc:postgresql://localhost:5432/pdd_bot`     | JDBC URL                  |
| `DB_USER`  | `postgres`                                     | Пользователь PostgreSQL   |
| `DB_PASS`  | *(пусто)*                                      | Пароль                    |

### 4. Запуск

```bash
./run_app.sh          # подхватывает local.env и запускает ./gradlew run
# или вручную:
DB_USER=youruser ./gradlew run
```

Первая сборка занимает несколько минут (компиляция Compose-компилятора).

## Замечания по данным

- Приложение показывает только вопросы, у которых **ровно 4 варианта ответа**
  (такие встречаются в наборе в 238 из ~1600 — это ограничение самого набора данных).
- Категории в БД нормализуются к `A,B` и `C,D`.
- Вопросы без `correct_answer` или менее чем с 2 вариантами пропускаются при загрузке.

## Структура проекта

```
src/main/kotlin/com/example/pddquiz/
├── Main.kt                    # точка входа, окно приложения
├── di/AppContainer.kt         # ручной DI-контейнер
├── db/DatabaseManager.kt      # HikariCP, подключение к PostgreSQL
├── model/Question.kt          # доменная модель вопроса
├── data/
│   ├── datasource/            # SQL-запросы к БД
│   └── repository/            # репозиторий вопросов
├── viewmodel/QuizViewModel.kt # состояние викторины
└── ui/                        # экраны, навигация, тема (Compose)
db/schema.sql                  # схема БД
scripts/import_pdd.py          # генератор SQL-дампа из pdd_russia
```

## Тесты

```bash
./gradlew test
```

## Данные

Экзаменационные вопросы ПДД — официальные материалы экзаменационных билетов РФ
(набор: [etspring/pdd_russia](https://github.com/etspring/pdd_russia)).
В репозиторий кода сами вопросы и изображения не включены — они загружаются
отдельно по инструкции выше.

## Лицензия

Код — [MIT](LICENSE). Наборы данных (вопросы, изображения) распространяются
в соответствии с лицензией/условиями соответствующих источников.
