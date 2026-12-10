# Лабораторная работа №8. Redis и Kafka

Редакция 2 от 21.11.2026. Используйте эту папку проекта и Word ЛР №8 из одной редакции.

Остановите реестр ЛР №7, чтобы освободить 8080. Распакуйте `registry-lab08.zip` отдельно и откройте `registry-lab08` в IDEA. Используйте JDK 21, Maven Wrapper и ту же базу `registry_lab07`. Три запроса из ЛР №7 уже написаны в этом проекте.

## HTTP-запросы к приложению

Откройте `requests/lab08.http`. Запускайте отдельные запросы треугольником в левом поле редактора. Запрос «Удалить созданного студента» предназначен для отдельной проверки. Если HTTP Client недоступен, используйте команды ниже. На Windows вместо `curl` запускайте `curl.exe`.

```sh
curl -i http://127.0.0.1:8080/api/students
curl -i http://127.0.0.1:8080/api/students/1
curl -i -X PUT -H 'Content-Type: application/json' --data-binary '@requests/update-student.json' http://127.0.0.1:8080/api/students/1
curl -i -H 'Content-Type: application/json' --data-binary '@requests/student.json' http://127.0.0.1:8080/api/students
```

При чтении и удалении новой записи замените ID в URL на число из ответа POST. Для проверки удаления используйте только запись, которую создали сейчас.

```sh
curl -i http://127.0.0.1:8080/api/students/ID
curl -i -X DELETE http://127.0.0.1:8080/api/students/ID
```

## PostgreSQL

Запустите PostgreSQL из ЛР №7 и откройте Terminal в корне проекта. Выполните команды ниже. Если `psql` не найден, повторите настройку PATH из §3 ЛР №7. На Windows проверяйте PostgreSQL из PowerShell, Redis и Kafka — из Ubuntu.

```sh
psql --version
pg_isready -h 127.0.0.1 -p 5432
```

Если учебной базы ещё нет, установите PostgreSQL по методичке ЛР №7 и выполните одну команду из корня проекта. Для Windows и EDB введите пароль администратора `postgres`.

```sh
# Windows / macOS с EDB
psql -X -h 127.0.0.1 -p 5432 -U postgres -d postgres -f db/provision-postgres.sql
# macOS с Homebrew
psql -X -U "$(id -un)" -d postgres -f db/provision-postgres.sql
# Ubuntu / Debian
sudo -u postgres psql -X -d postgres < db/provision-postgres.sql
```

Затем загрузите схему и три учебные записи. Пароль учебной роли по умолчанию `registry-lab07-local`. Если она существовала, введите её текущий пароль. Скрипт оставляет строки существующей таблицы.

```sh
psql -X -h 127.0.0.1 -p 5432 -U registry_lab07 -d registry_lab07 -f db/init-postgres.sql
```

Чтобы изменить подключение в IDEA, используйте локальные параметры `LAB07_PG_URL`, `LAB07_PG_USER`, `LAB07_PG_PASSWORD`.

Выберите `00 PostgreSQL` и нажмите Run. Дождитесь `Started` в окне Run и выполните «Список студентов» из `requests/lab08.http`.

1. Если забыли ID, найдите Mira Volkova, факультет IT, возраст 23. Запишите её ID. Если совпавших строк несколько, сверьтесь с ответом POST или отчётом ЛР №7.
2. Если записи нет, выполните «Создать контрольную запись Mira Volkova» из `requests/lab08-recovery.http`. После HTTP 201 запишите ID для ЛР №9 и №10. В «Прочитать восстановленную запись» клиент подставит ID из ответа POST.
3. Отправьте GET по записанному ID. Для отчёта сохраните HTTP 200 и ответ с ID и именем. Нажмите Stop.

Если HTTP Client недоступен, используйте команды из корня проекта. POST нужен только при отсутствии контрольной строки. В GET замените `ID` на фактическое число. На Windows используйте `curl.exe`.

```sh
curl -i -H 'Content-Type: application/json' --data-binary '@requests/handoff-student.json' http://127.0.0.1:8080/api/students
curl -i http://127.0.0.1:8080/api/students/ID
```

## Redis

Установите Redis для своей ОС. Для Windows используйте Ubuntu в WSL 2 и выполните там команды Linux из инструкции. Запустите свой локальный экземпляр в отдельной вкладке терминала. Если вы собрали Redis из исходников на macOS, используйте команду с `LC_ALL=C` из раздела «Сборка Redis на macOS». [Установка Redis](https://redis.io/docs/latest/operate/oss_and_stack/install/archive/install-redis/)

```sh
redis-server --bind 127.0.0.1 --port 6379 --save "" --appendonly no
```

Во второй вкладке проверьте сервер и ключ. После `PING` ожидается `PONG`. До первого чтения ключ может отсутствовать.

```sh
redis-cli -h 127.0.0.1 -p 6379 PING
redis-cli -h 127.0.0.1 -p 6379 TTL 'lab08:students::1'
redis-cli -h 127.0.0.1 -p 6379 GET 'lab08:students::1'
```

### Если порт Redis занят

Если 6379 занят другим приложением, запустите свой учебный экземпляр на 6380.

```sh
LC_ALL=C redis-server --bind 127.0.0.1 --port 6380 --save '' --appendonly no
```

В `Run → Edit Configurations → 01 Redis и Kafka` добавьте `LAB08_REDIS_PORT=6380` в поле `Environment variables`. Во всех командах `redis-cli` для этой работы используйте `-p 6380`, включая проверки `PING`, `DEL`, `TTL`, `GET` и `EXISTS`. На Windows проверьте из PowerShell, что `Test-NetConnection 127.0.0.1 -Port 6380` даёт `TcpTestSucceeded : True`.

```sh
redis-cli -h 127.0.0.1 -p 6380 PING
```

### Сборка Redis на macOS

Установите инструменты командной строки Xcode командой `xcode-select --install` и дождитесь завершения. Затем соберите Redis из официальных исходников.

```sh
mkdir -p "$HOME/lab08-tools"
cd "$HOME/lab08-tools"
curl -fLO https://download.redis.io/releases/redis-8.2.6.tar.gz
tar -xzf redis-8.2.6.tar.gz
cd redis-8.2.6
make -j 8 MALLOC=libc BUILD_TLS=no redis-server redis-cli
```

В этой вкладке запустите Redis, ограниченный локальным интерфейсом.

```sh
export PATH="$HOME/lab08-tools/redis-8.2.6/src:$PATH"
LC_ALL=C redis-server --bind 127.0.0.1 --port 6379 --save '' --appendonly no
```

В каждой новой вкладке перед запуском `redis-cli` повторите команду `export PATH`.

## Kafka

Скачайте [Apache Kafka 4.1.2](https://archive.apache.org/dist/kafka/4.1.2/) — бинарный архив `kafka_2.13-4.1.2.tgz`. Распакуйте его в `$HOME/lab08-tools`. В macOS/Linux используйте JDK 21 и команды ниже. Если IDEA работает в Windows, Kafka и Redis запускаются в Ubuntu WSL 2. Нужен JDK внутри WSL.

Из корня проекта скопируйте конфигурацию и перейдите в каталог Kafka. В WSL путь к проекту должен быть путём Linux, например `/mnt/c/Users/имя/Downloads/registry-lab08`. Данные Kafka будут в `lab08-kafka-data` внутри каталога Kafka.

```sh
KAFKA_DIR="$HOME/lab08-tools/kafka_2.13-4.1.2"
cp config/kafka-lab08.properties "$KAFKA_DIR/config/lab08.properties"
cd "$KAFKA_DIR"
java -version
```

Один раз выполните форматирование нового каталога данных.

```sh
KAFKA_CLUSTER_ID="$(bin/kafka-storage.sh random-uuid)"
bin/kafka-storage.sh format --standalone -t "$KAFKA_CLUSTER_ID" -c config/lab08.properties
```

Запускайте брокер этой командой из каталога Kafka.

```sh
bin/kafka-server-start.sh config/lab08.properties
```

Проверка в другой вкладке из того же каталога.

```sh
bin/kafka-topics.sh --bootstrap-server 127.0.0.1:9092 --list
```

До первого запуска приложения список может быть пустым. После запуска в нём появится `registry.student-created.v1`.

### Доступ из Windows к WSL 2

В Ubuntu проверьте `redis-cli … PING` с вашим портом и `kafka-topics.sh … --list` по командам выше. Затем из PowerShell проверьте `Test-NetConnection 127.0.0.1 -Port 6379` и `Test-NetConnection 127.0.0.1 -Port 9092`. Если Redis на 6380, подставьте 6380. Для обоих портов ожидается `TcpTestSucceeded : True`.

Если в Ubuntu оба сервиса отвечают, а PowerShell показывает `False`, проверьте `wsl -l -v` и убедитесь, что Ubuntu работает в WSL 2. В стандартном сетевом режиме NAT проверьте `%USERPROFILE%\.wslconfig`. Если в секции `[wsl2]` указано `localhostForwarding=false`, замените значение на `true`. После сохранения работы в WSL завершите запущенные в нём сервисы, выполните `wsl --shutdown` из PowerShell, затем снова запустите Ubuntu, Redis и Kafka. Повторите проверки портов. [Настройки WSL 2](https://learn.microsoft.com/en-us/windows/wsl/wsl-config)

## Правки и проверка приложения

Откройте `StudentService.java` по пути `registry/src/main/java/ru/urfu/registry/`. Сделайте четыре правки из Word и запустите `01 Redis и Kafka`. Перед POST дождитесь строки `partitions assigned: [registry.student-created.v1-0]` в Run.

В старой ЛР №4 одно приложение отправляло HTTP-запрос другому и ждало ответа. Здесь реестр после commit отправляет в Kafka событие `StudentCreated`, которое читает потребитель.

Для запуска из корня проекта используйте команды ниже. В PowerShell замените `sh ./mvnw` на `.\mvnw.cmd`.

```sh
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres'
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres,lab08'
```

Команда ниже проверяет старт базового реестра и запросы к H2. Redis и Kafka проверяются отдельными запросами и журналами.

```sh
sh ./mvnw -pl registry '-Dtest=RegistryStartupTest,StudentQueryChecksIT' test
```

### Что проверить после правок

- Два быстрых GET одной записи дают один `DB_READ`. У ключа Redis есть TTL. После истечения TTL следующий GET снова читает PostgreSQL.
- Отправьте GET, чтобы ключ появился в Redis. Измените возраст в `requests/update-student.json` на другое число от 16 до 100 и отправьте PUT. До следующего GET выполните `TTL`. Ответ `-2` означает, что старого ключа уже нет. Затем GET должен вернуть новый возраст.
- POST возвращает 201. Сопоставьте ID в HTTP-ответе с `KAFKA_SENT` и `KAFKA_RECEIVED`. Порядок двух сообщений в логе может различаться. Ошибка отправки попадает в `KAFKA_SEND_FAILED`.
- Остановите приложение, поменяйте `lab08.cache.ttl` на `10s` и снова запустите его. Удалите ключ студента 1 командой `redis-cli -h 127.0.0.1 -p 6379 DEL 'lab08:students::1'`. Если Redis на 6380, укажите этот порт. Отправьте GET, проверьте TTL и дождитесь `-2`. Следующий GET должен оставить новую строку `DB_READ`.

После PUT ключ удаляется, как только изменения сохранены в PostgreSQL. Событие также отправляется после фиксации транзакции. Если отправка завершится ошибкой, ищите `KAFKA_SEND_FAILED` в журнале. В реестре запись уже есть. Для повторной отправки после такого сбоя можно использовать transactional outbox.

## Переход к ЛР №9

Остановите реестр кнопкой Stop. В своих вкладках Redis и Kafka нажмите Ctrl+C. Оставьте базу `registry_lab07` и ID, который проверили в разделе «PostgreSQL». В ЛР №9 сделаете копию этой базы. См. [карту переходов](<Переходы ЛР 07–10.md>).
