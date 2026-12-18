# Лабораторная работа №10. Thymeleaf и Spring Security

Редакция 2 от 21.11.2026. Откройте Word ЛР №10 из этого комплекта.

Откройте `registry-lab10` в IDEA. В проекте уже есть обе миграции, поле email и REST API. По Word добавьте список, форму и правила для двух ролей. Для запуска нужны JDK 21 и локальный PostgreSQL.

## IDEA

1. Откройте распакованный каталог через **File → Open**. Если Maven не импортировался, выберите **Add as Maven Project** для корневого `pom.xml`.
2. Выберите JDK 21 в **File → Project Structure → Project → SDK**. При необходимости установите [Temurin JDK 21](https://adoptium.net/temurin/releases/?version=21).
3. В **Settings → Build, Execution, Deployment → Build Tools → Maven** выберите **Maven Wrapper**. В **Maven → Runner → JRE** выберите **Project JDK**. При первом запуске Maven скачает зависимости.
4. Выберите **00 Реестр** для упрощённого прохода на новой базе или **01 Реестр с данными** для запуска на копии из ЛР №9. Обе конфигурации используют `http://127.0.0.1:8080`, поэтому запускайте их по одной.

## PostgreSQL

Запустите сервер из ЛР №9. Если PostgreSQL ещё нет, установите один из следующих вариантов.

- macOS с Homebrew: `brew install postgresql@17`, затем `brew services start postgresql@17`. В каждой отдельной вкладке для команд PostgreSQL выполните `export PATH="$(brew --prefix postgresql@17)/bin:$PATH"`. Для [установщика EDB](https://www.postgresql.org/download/macosx/) подставьте каталог его утилит, например `export PATH="/Library/PostgreSQL/17/bin:$PATH"`.
- [Windows с EDB](https://www.postgresql.org/download/windows/): установите сервер и **Command Line Tools**, сохраните пароль пользователя `postgres` и порт. В PowerShell добавьте каталог клиента, например `$env:Path = 'C:\Program Files\PostgreSQL\17\bin;' + $env:Path`.
- Ubuntu/Debian: `sudo apt update`, затем `sudo apt install postgresql postgresql-client` и `sudo systemctl start postgresql`.

Из Terminal IDEA в корне проекта проверьте `pg_isready -h 127.0.0.1`, `psql --version`, `pg_dump --version` и `pg_restore --version`. В новой вкладке macOS или PowerShell при необходимости повторите команду добавления каталога `bin` в PATH. Для `pg_dump` и `pg_restore` возьмите утилиты той же основной версии PostgreSQL, что и сервер.

Запустите одну команду подготовки двух баз. Для Windows и EDB потребуется пароль администратора `postgres`.

```sh
# Windows или macOS с EDB
psql -X -h 127.0.0.1 -U postgres -d postgres -f db/provision-lab10.sql
# macOS с Homebrew
psql -X -U "$(id -un)" -d postgres -f db/provision-lab10.sql
# Ubuntu / Debian
sudo -u postgres psql -X -d postgres < db/provision-lab10.sql
```

Если учётной записи PostgreSQL `registry_lab07` не было, скрипт создаст её с паролем `registry-lab07-local`. Параметры `LAB10_PG_PASSWORD` и `LAB10_PG_PORT` можно задать в **Run → Edit Configurations → Environment variables**. В Terminal для команд PostgreSQL на нестандартном порте задайте `PGPORT`, например `export PGPORT=5433` в macOS/Linux или `$env:PGPORT = '5433'` в PowerShell. В варианте `sudo -u postgres` передайте нестандартный порт в `psql` через `-p`.

### Отдельный запуск на пустой базе

Проверьте `registry_lab10_fresh` перед первым стартом и выберите **00 Реестр**. Flyway применит V1 и V2. Следующие запуски используют таблицы и записи этой базы. Затем переходите к проверке страниц и REST API.

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab10_fresh -f db/check-empty.sql
```

### Продолжение с контрольной записью из ЛР №9

Остановите реестр ЛР №9. Источник для переноса — `registry_lab09_upgrade`. Перед копированием у вас должен быть ответ GET с нужным ID и адресом `registry.handoff@example.org` из **02 Обновление копии**. Восстановите дамп в пустую `registry_lab10_upgrade`. Выполняйте команды по одной.

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/check-registry.sql
pg_dump -h 127.0.0.1 -U registry_lab07 -Fc -f lab10-registry.dump registry_lab09_upgrade
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab10_upgrade -f db/check-empty.sql
pg_restore -h 127.0.0.1 -U registry_lab07 -d registry_lab10_upgrade -O -x -1 lab10-registry.dump
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab10_upgrade -f db/check-registry.sql
```

Флаги `-O` и `-x` пропускают команды назначения владельцев и прав. `-1` восстанавливает архив в одной транзакции. Сверьте снимки исходной базы и копии перед новыми записями. Архив включает историю Flyway, поэтому при старте Spring Boot проверит её. В случае непустой копии продолжайте с уже подготовленной базой, если она ваша и прошла `check-registry.sql`. Храните файл `lab10-registry.dump` локально.

### Сверка версии V2

Для обычного перехода подходит V2 из архива. Если в ЛР №9 уже применили V2 с тем же SQL, но с оформлением, которое меняет контрольную сумму, Flyway при запуске ЛР №10 покажет `Migration checksum mismatch for migration version 2`. Скопируйте точный ранее применённый файл из проекта ЛР №9 в `registry/src/main/resources/db/migration/V2__add_student_email.sql` проекта ЛР №10 и повторите запуск **01 Реестр с данными**. Историю Flyway и исходную базу сохраните. Если изменена сама схема или применённый файл потерян, сначала выясните причину расхождения.

### Сверка ID и email до новых записей

Запустите **01 Реестр с данными**. В `requests/lab10-handoff.http` замените `REPLACE_WITH_ID` на ID из последнего GET ЛР №9. Выполните «Сверить ID и email на копии». До новых POST проверьте HTTP 200, тот же ID и `registry.handoff@example.org`. Если значения отличаются, сверьте имя исходной базы и последний GET ЛР №9. При запуске **00 Реестр** на пустой базе пропустите эту проверку.

Если в IDEA нет HTTP Client, используйте команду ниже. На Windows замените `curl` на `curl.exe`. Подставьте сохранённый ID вместо `ID`.

```sh
curl -i -u viewer:viewer-lab10 http://127.0.0.1:8080/api/students/ID
```

## Запуск через Terminal

Из корня проекта выполните одну команду. В PowerShell замените `sh ./mvnw` на `.\mvnw.cmd`. Переменные подключения для такого запуска задайте в текущей вкладке.

```sh
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres'
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres,upgrade'
```

Унаследованные тесты реестра выполняются на H2 в памяти.

```sh
sh ./mvnw -pl registry '-Dtest=RegistryStartupTest,StudentQueryChecksIT' test
```

## Страницы и REST API

Откройте [список студентов](http://127.0.0.1:8080/students) в браузере. Контроллер страниц с `@Controller` возвращает имя Thymeleaf-шаблона. REST-контроллер возвращает JSON.

| Логин | Пароль | Роль |
|---|---|---|
| `viewer` | `viewer-lab10` | VIEWER, чтение |
| `admin` | `admin-lab10` | ADMIN, чтение и запись |

По Word откройте форму и запись для ADMIN. Войдите как admin и откройте форму. Затем выйдите и войдите как viewer. По прямому адресу формы сервер должен вернуть 403.

Под admin добавьте Marina Sokolova, IT, 23 года, `marina.sokolova@example.org`. Запишите ID новой строки и посчитайте строки. После обновления страницы число строк и ID должны остаться прежними. Для REST возьмите отдельный пример из `requests/registry-student.json`.

В IDEA выполните девять запросов из `requests/lab10.http` по порядку. Для защищённых запросов HTTP Basic передаёт логин и пароль. В запросах 4 и 8 файл подставит токен и cookie `JSESSIONID` из одного ответа. В 6 и 7 отсутствует одна из частей. Пометка `@no-cookie-jar` отключает автоматическую подстановку cookie. После перезапуска приложения получите токены заново.

### Те же проверки через curl

В PowerShell используйте `curl.exe`. Выполняйте команды из корня проекта. Ожидаемые статусы первых двух запросов — 401 и 200.

```sh
curl -i http://127.0.0.1:8080/api/students
curl -i -u viewer:viewer-lab10 http://127.0.0.1:8080/api/students
```

Получите токен VIEWER и сохраните cookie в файл. Подставьте значение поля `token` из JSON вместо `VIEWER_TOKEN`, оставив одинарные кавычки. POST с правильной парой вернёт 403 по правилу доступа для роли.

```sh
curl -i -u viewer:viewer-lab10 -c lab10-viewer.cookies http://127.0.0.1:8080/api/csrf
curl -i -u viewer:viewer-lab10 -b lab10-viewer.cookies -H 'X-CSRF-TOKEN: VIEWER_TOKEN' -H 'Content-Type: application/json' --data-binary '@requests/registry-student.json' http://127.0.0.1:8080/api/students
```

Получите новую пару для ADMIN. Вставьте его токен вместо `ADMIN_TOKEN`. При отправке только cookie или только токена получите 403. После запроса с обеими частями ожидается HTTP 201 и поле `id`. Подставьте этот ID в последнюю команду, где VIEWER читает запись.

```sh
curl -i -u admin:admin-lab10 -c lab10-admin.cookies http://127.0.0.1:8080/api/csrf
curl -i -u admin:admin-lab10 -b lab10-admin.cookies -H 'Content-Type: application/json' --data-binary '@requests/registry-student.json' http://127.0.0.1:8080/api/students
curl -i -u admin:admin-lab10 -H 'X-CSRF-TOKEN: ADMIN_TOKEN' -H 'Content-Type: application/json' --data-binary '@requests/registry-student.json' http://127.0.0.1:8080/api/students
curl -i -u admin:admin-lab10 -b lab10-admin.cookies -H 'X-CSRF-TOKEN: ADMIN_TOKEN' -H 'Content-Type: application/json' --data-binary '@requests/registry-student.json' http://127.0.0.1:8080/api/students
curl -i -u viewer:viewer-lab10 http://127.0.0.1:8080/api/students/ID
```

Для отчёта сохраняйте HTTP-статусы и результаты без значений токенов и cookie. После проверки удалите `lab10-viewer.cookies` и `lab10-admin.cookies`, если использовали Terminal.
