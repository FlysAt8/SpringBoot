# Лабораторная работа №7. Доступ к данным в Spring Boot

Редакция 2 от 21.11.2026. Используйте эту папку проекта и Word ЛР №7 из одной редакции.

Перед запуском остановите прежние приложения Spring Boot в IDEA. Если после ЛР по чистому Spring MVC работает внешний Tomcat, нажмите Ctrl+C в терминале, где запущена команда `catalina run`. Реестру нужен порт 8080, веб-модулю MongoDB — 8081.

Распакуйте `registry-lab-idea.zip` и откройте `registry-lab` в IDEA. Дождитесь импорта Maven. Для проекта и Maven Runner подойдёт JDK 21 из работы по чистому Spring. Контроллер, DTO и сервис устроены так же, как в ЛР №2–3. После запуска Tomcat отправьте запрос на `http://127.0.0.1:8080/api/students`.

| Конфигурация | Модуль | Требования |
|---|---|---|
| `01 H2` | `registry`, порт 8080 | H2 в памяти запускается вместе с приложением |
| `02 PostgreSQL` | `registry`, порт 8080 | Запущенный PostgreSQL на `127.0.0.1:5432` и подготовленная база |
| `03 MongoDB` | `mongo-demo`, порт 8081 | Запущенная MongoDB на `127.0.0.1:27017` |

Остановите предыдущую конфигурацию кнопкой Stop, затем выберите следующую рядом с кнопкой Run. Дождитесь строки `Started` в окне Run.

## H2

Запустите `01 H2`. Откройте `requests/registry.http` и нажмите треугольник слева от запроса «Список студентов». Проверьте, что вернулись три записи. Доработайте `StudentSqlQueries.java` и `StudentRepository.java` по Word и перезапустите реестр. В ответ на «Сравнение IT» каждый из трёх списков должен содержать ID 1 и 2. В старой ЛР №5 JUnit проверял расчёт. Здесь тест запускает Spring и выполняет запросы на H2.

## PostgreSQL

Откройте Terminal IDEA в корне проекта. Выполните `psql --version` и `pg_isready -h 127.0.0.1 -p 5432`. Если команда не найдена, добавьте `bin` PostgreSQL в PATH текущей вкладки по §3 методички. В новой вкладке при необходимости повторите настройку. Ниже выберите команду для своей установки.

**Windows и macOS с установщиком EDB**

```powershell
psql -X -h 127.0.0.1 -p 5432 -U postgres -d postgres -f db/provision-postgres.sql
```

Введите пароль пользователя `postgres`, выбранный при установке.

**macOS с Homebrew**

```sh
psql -X -U "$(id -un)" -d postgres -f db/provision-postgres.sql
```

**Ubuntu/Debian с системной установкой**

```sh
sudo -u postgres psql -X -d postgres < db/provision-postgres.sql
```

Во всех ОС выполните следующую команду. Если psql запросит пароль, введите `registry-lab07-local`.

```sh
psql -X -h 127.0.0.1 -p 5432 -U registry_lab07 -d registry_lab07 -f db/init-postgres.sql
```

Скрипт загрузит общие `schema.sql` и `data.sql` при первом создании таблицы. При повторном запуске строки сохранятся. Если роль `registry_lab07` уже существует, используйте её текущий пароль и укажите его через `LAB07_PG_PASSWORD` в конфигурации запуска.

Запустите `02 PostgreSQL`. В `requests/registry.http` сначала выполните «Сравнение IT», затем «Добавить студента». После HTTP 201 запишите ID Mira Volkova. Перезапустите приложение, выполните «Прочитать созданного студента» и сверьте ID. Эта запись из `registry_lab07` понадобится в следующих работах.

```sh
psql -X -h 127.0.0.1 -p 5432 -U registry_lab07 -d registry_lab07 -c 'SELECT * FROM students ORDER BY id'
```

## MongoDB

Проверьте локальный сервер из Terminal:

```sh
mongosh 'mongodb://127.0.0.1:27017/registry_lab07' --quiet --eval 'db.runCommand({ping: 1})'
```

Выполните задание в `StudentProfile.java` и `StudentProfileController.java` по методичке. Запустите `03 MongoDB`. В `requests/mongo.http` выполните «Сохранить профиль» и «Прочитать профиль», затем посмотрите документ в базе:

```sh
mongosh 'mongodb://127.0.0.1:27017/registry_lab07' --quiet --eval 'db.student_profiles.findOne({_id: 1})'
```

Модуль MongoDB работает на порту 8081. В ЛР №8 снова откроете реестр с PostgreSQL и проверите сохранённый ID.

## Команды для Terminal

Если конфигурации запуска не отображаются, перезагрузите проект в окне Maven. Можно запустить модули вручную. В PowerShell используйте `.\mvnw.cmd` вместо `sh ./mvnw` и `curl.exe` вместо `curl`.

```sh
sh ./mvnw -pl registry spring-boot:run
sh ./mvnw -pl registry spring-boot:run '-Dspring-boot.run.profiles=postgres'
sh ./mvnw -pl mongo-demo spring-boot:run
```

Если в редакторе нет кнопок HTTP Client, отправляйте запросы в отдельной вкладке Terminal из корня проекта:

```sh
curl -i http://127.0.0.1:8080/api/students
curl -i 'http://127.0.0.1:8080/api/lab07/compare?faculty=IT'
curl -i -H 'Content-Type: application/json' --data-binary '@requests/student.json' http://127.0.0.1:8080/api/students
curl -i http://127.0.0.1:8080/api/students/4
curl -i -X PUT -H 'Content-Type: application/json' --data-binary '@requests/profile.json' http://127.0.0.1:8081/api/profiles/1
curl -i http://127.0.0.1:8081/api/profiles/1
```

В GET студента замените 4 на ID из ответа POST.

Проверьте самостоятельное задание после правок:

```sh
sh ./mvnw -pl registry '-Dtest=StudentQueryChecksIT' test
```

Приложения слушают только локальные интерфейсы. Используйте тестовые данные. Свои параметры подключения можно задать через `LAB07_PG_URL`, `LAB07_PG_USER`, `LAB07_PG_PASSWORD` и `LAB07_MONGO_URI`.

## Переход к ЛР №8

Остановите приложения ЛР №7 кнопкой Stop. Оставьте базу `registry_lab07` и запись Mira Volkova. ZIP ЛР №8 распакуйте отдельно. См. [карту переходов](<Переходы ЛР 07–10.md>).
