#!/bin/bash
# Запускает приложение через Gradle (Compose Desktop)

set -e
cd "$(dirname "$0")"

# Локальная конфигурация подключения к БД (DB_URL, DB_USER, DB_PASS).
# Шаблон — в local.env.example; сам файл не коммитится.
if [ -f local.env ]; then
    set -a
    # shellcheck disable=SC1091
    source local.env
    set +a
fi

# Если JAVA_HOME не задан — попробуем подставить JDK 17 (toolchain проекта)
if [ -z "$JAVA_HOME" ] && [ -x /usr/libexec/java_home ]; then
    JAVA_17=$(/usr/libexec/java_home -v 17 2>/dev/null || true)
    if [ -n "$JAVA_17" ]; then
        export JAVA_HOME="$JAVA_17"
    fi
fi

exec ./gradlew run
