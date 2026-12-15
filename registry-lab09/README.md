# Лабораторная работа №9. PostgreSQL и Flyway

Редакция 2 от 21.11.2026. Откройте Word ЛР №9 из этого комплекта.

Откройте `registry-lab09` в IDEA. Сначала запустите реестр на пустой базе, затем перенесите данные из ЛР №8 в копию. Для обеих баз нужен локальный PostgreSQL. Redis и Kafka можно остановить.

## Подготовка проекта в IDEA

1. Распакуйте ZIP. Откройте каталог через **File → Open**. Корневой `pom.xml` должен быть импортирован как Maven-проект.
2. Выберите JDK 21 в **File → Project Structure → Project → SDK**. Если JDK не установлен, скачайте [Temurin JDK 21](https://adoptium.net/temurin/releases/?version=21) для своей ОС.
3. В **Settings → Build, Execution, Deployment → Build Tools → Maven** выберите **Maven Wrapper**. В **Maven → Runner → JRE** выберите **Project JDK**. Первый запуск Maven требует доступа к Maven Central.

## PostgreSQL

Используйте уже запущенный сервер из ЛР №8. Если его нет, выберите свой вариант установки.

### macOS с Homebrew

Если Homebrew уже есть, выполните следующие команды. Добавление пути действует в текущей вкладке. Для каждой новой вкладки повторите последнюю команду.

```sh
brew install postgresql@17
brew services start postgresql@17
export PATH="$(brew --prefix postgresql@17)/bin:$PATH"
```

Установку с графическим мастером можно взять на [странице PostgreSQL для macOS](https://www.postgresql.org/download/macosx/). Для EDB PostgreSQL 17 добавьте путь `export PATH="/Library/PostgreSQL/17/bin:$PATH"`, если при установке оставили стандартный каталог.

### Windows

Скачайте PostgreSQL 17 через [установщик EDB](https://www.postgresql.org/download/windows/). В мастере оставьте компоненты **PostgreSQL Server** и **Command Line Tools**. Сохраните пароль для пользователя `postgres` и выберите порт 5432. В PowerShell введите команду ниже. Если устанавливали в другой каталог или другую версию, подставьте свой путь к `bin`.

```powershell
$env:Path = 'C:\Program Files\PostgreSQL\17\bin;' + $env:Path
```

### Ubuntu и Debian

```sh
sudo apt update
sudo apt install postgresql postgresql-client
sudo systemctl start postgresql
```

### Проверка и создание двух баз

Откройте в IDEA **Terminal** в корне проекта. В новой вкладке macOS или PowerShell при необходимости повторите команду добавления каталога `bin` в PATH. Проверьте наличие клиентов и готовность сервера.

```sh
psql --version
pg_dump --version
pg_restore --version
pg_isready -h 127.0.0.1 -p 5432
```

Используйте `pg_dump` той же основной версии, что и сервер PostgreSQL, или более новой. `pg_restore` берите из того же комплекта, что и `pg_dump`.

Запустите `db/provision-lab09.sql` одной командой для своей установки. В строке Windows/EDB введите пароль администратора `postgres`. Базы из ЛР №8 и существующие пароли скрипт сохраняет.

```sh
# Homebrew, под своим пользователем macOS
psql -X -d postgres -f db/provision-lab09.sql

# Windows или macOS с EDB
psql -X -h 127.0.0.1 -U postgres -d postgres -f db/provision-lab09.sql

# Ubuntu / Debian
sudo -u postgres psql -X -d postgres < db/provision-lab09.sql
```

Новые базы `registry_lab09_fresh` и `registry_lab09_upgrade` принадлежат роли `registry_lab07`. Пароль новой роли по умолчанию `registry-lab07-local`. Если эта роль была создана в ЛР №7, введите её текущий пароль при подключении через `psql`, `pg_dump` и `pg_restore`. Если пароль отличается от пароля по умолчанию, задайте `LAB09_PG_PASSWORD` через **Run → Edit Configurations → нужная конфигурация → Environment variables** во всех трёх конфигурациях.

Если используется другой порт, задайте `PGPORT` для команд PostgreSQL и `LAB09_PG_PORT` для трёх конфигураций IDEA. Например, в macOS/Linux введите `export PGPORT=5433`, в PowerShell — `$env:PGPORT = '5433'`. В команде `pg_isready` подставьте фактический порт после `-p`. В Ubuntu/Debian при вызове `sudo -u postgres psql` укажите фактический порт явно через `-p`.

Проверьте пустоту каждой целевой базы перед её первым запуском или восстановлением. При повторном проходе используйте [таблицу возобновления](#возобновление-работы).

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_fresh -f db/check-empty.sql
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/check-empty.sql
```

### Если базы из ЛР №8 нет

Создайте отдельную учебную базу с четырьмя записями. Повторите команду администратора из предыдущего раздела, заменив имя файла на `db/provision-legacy-demo.sql`. Затем выполните от роли `registry_lab07`:

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_demo_source -f db/init-legacy-demo.sql
```

В следующих командах указывайте `registry_lab09_demo_source` вместо `registry_lab07` только как значение `-d` для базы-источника. Роль в `-U registry_lab07` и имена двух целевых баз оставьте прежними.

## Копия базы и история миграций

Остановите приложение ЛР №8. Проверьте схему исходной базы и сохраните результат запроса из `db/snapshot-students.sql`. Запишите число строк, диапазон ID, отпечаток исходных полей и состояние генератора ID.

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab07 -f db/check-legacy.sql
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab07 -f db/snapshot-students.sql
pg_dump -h 127.0.0.1 -U registry_lab07 -d registry_lab07 -Fc -f lab09-legacy.dump
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/check-empty.sql
pg_restore -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade --no-owner --no-privileges --single-transaction lab09-legacy.dump
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/check-legacy.sql
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/snapshot-students.sql
```

Сравните результаты двух снимков. Когда они совпадут, запустите конфигурацию **01 Baseline копии**. Она завершится после установки отметки версии 1. Flyway применяет изменения схемы при запуске **02 Обновление копии**.

После запусков проверяйте историю нужной базы. Сравните снимок копии сразу после V2 с исходным, до новых POST/PUT.

```sh
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_fresh -f db/check-migrations.sql
psql -X -h 127.0.0.1 -U registry_lab07 -d registry_lab09_upgrade -f db/check-migrations.sql
```

### Возобновление работы

Откройте историю Flyway через `db/check-migrations.sql`. Выберите строку таблицы для той базы, на которой остановились. Если дамп уже восстановили, а истории ещё нет, выполните `db/check-legacy.sql` на копии.

| Состояние | С чего продолжить |
|---|---|
| В `registry_lab09_fresh` уже есть `1 / SQL` | Если копия ещё пуста, сначала сделайте её и выполните baseline по §2–3 Word. Добавьте V2 и поле `email`, затем снова запустите **00 Пустая база**. |
| Дамп восстановлен в `registry_lab09_upgrade`, истории Flyway пока нет | Выполните `check-legacy.sql` на копии, сравните её снимок с исходным и запустите **01 Baseline копии**. |
| В `registry_lab09_upgrade` есть успешная запись `1 / BASELINE` | Подготовьте V2 и Java-модель с `email` по Word. Запустите **02 Обновление копии**. |
| В истории есть успешная запись `2 / SQL` | Оставьте точный применённый V2. Запустите приложение с моделью, содержащей `email`, и продолжите проверки. На копии проверьте контрольную запись для ЛР №10. |

Если в базе есть таблицы, которых вы не создавали в этой работе, покажите вывод проверки преподавателю. Для продолжения можно подготовить отдельную учебную базу. Сохраните существующие базы и историю Flyway.

### Как добавить миграцию V2

На шаге V2 возьмите готовый `db/examples/V2__add_student_email.sql`. В IDEA скопируйте сам файл в `registry/src/main/resources/db/migration/`. Можно выполнить одну из команд из корня проекта.

```sh
cp db/examples/V2__add_student_email.sql registry/src/main/resources/db/migration/
```

```powershell
Copy-Item db/examples/V2__add_student_email.sql registry/src/main/resources/db/migration/
```

Если ещё не запускали V2, возьмите файл из `db/examples`. Если запускали свой вариант, сохраните для ЛР №10 тот файл, который уже применила Flyway. При следующем запуске она сверит его контрольную сумму.

### Контрольная запись для ЛР №10

1. После проверки на пустой базе остановите **00 Пустая база**. Запустите **02 Обновление копии**. Следующие запросы должны идти в `registry_lab09_upgrade`.
2. В `requests/lab09-handoff.http` замените `REPLACE_WITH_ID` на ID, который проверили в ЛР №8. Если взяли демобазу, найдите Mira Volkova в списке. Выполните «Прочитать контрольную запись» и сверьте ID, имя и фамилию.
3. Выполните «Записать контрольный email», затем «Проверить контрольный email». PUT использует имя, фамилию, факультет и возраст из первого GET и подставляет только новый email. Убедитесь, что второй GET вернул HTTP 200, тот же ID и `registry.handoff@example.org`. Сохраните эти два значения для ЛР №10 вместе с применённым файлом V2.

Если в IDEA нет HTTP Client, выполните GET, подставив сохранённый ID вместо `ID`. В PowerShell используйте `curl.exe`. Сверьте имя и фамилию. Заполните четыре поля `requests/handoff-student-email.json` значениями из этого GET. В поле `age` поставьте число из ответа без кавычек. Затем выполните PUT и повторный GET. Оба ответа должны содержать тот же ID и контрольный email.

```sh
curl -i http://127.0.0.1:8080/api/students/ID
curl -i -X PUT -H 'Content-Type: application/json' --data-binary '@requests/handoff-student-email.json' http://127.0.0.1:8080/api/students/ID
curl -i http://127.0.0.1:8080/api/students/ID
```

## Запуск через Terminal

Запускайте реестры по очереди. Обе конфигурации занимают порт 8080. На Windows замените `sh ./mvnw` на `.\mvnw.cmd`. Проверьте JDK командой `java -version`. Если нужны переменные `LAB09_PG_PORT` и `LAB09_PG_PASSWORD`, задайте их в этой вкладке.

```sh
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres'
sh ./mvnw -pl registry flyway:baseline
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres,upgrade'
```

После добавления V2 и поля `email` запустите тесты реестра. Maven поднимет H2 в памяти.

```sh
sh ./mvnw -pl registry '-Dtest=RegistryStartupTest,StudentQueryChecksIT' test
```

## HTTP-запросы

В IDEA откройте `requests/lab09.http`. Запускайте запросы треугольником слева. Перед GET и PUT для новой записи выполните POST «Создать студента». Скрипт сбросит прежний ID и заполнит его после HTTP 201. Перед проверкой на другой базе создайте запись заново в этой базе.

Если в IDEA нет HTTP Client, запустите из корня проекта команды ниже. На Windows используйте `curl.exe`. Подставьте число из ответа POST вместо `ID` в URL.

```sh
curl -i http://127.0.0.1:8080/api/students
curl -i -H 'Content-Type: application/json' --data-binary '@requests/student-email.json' http://127.0.0.1:8080/api/students
curl -i http://127.0.0.1:8080/api/students/ID
curl -i -X PUT -H 'Content-Type: application/json' --data-binary '@requests/update-student-email.json' http://127.0.0.1:8080/api/students/ID
curl -i -H 'Content-Type: application/json' --data-binary '@requests/invalid-email.json' http://127.0.0.1:8080/api/students
```
