# Appointment Tracking System – Iteration 3

Command-line application for booking appointments, managing availability, assigning resources and exporting calendars. Data is saved in an SQLite database.

## Requirements

- JDK 11 or later
- The jars in `lib/` (listed below)

Run every command from this `Code` folder.

## Libraries (`lib/`)

| Jar | Used for |
|---|---|
| `sqlite-jdbc-3.53.1.0.jar` | SQLite database driver |
| `ical4j-4.3.0.jar` | iCalendar (.ics) library |
| `slf4j-api-2.0.12.jar`, `commons-codec-1.17.0.jar`, `commons-lang3-3.18.0.jar`, `threeten-extra-1.8.0.jar` | Libraries iCal4j needs |
| `slf4j-nop-2.0.12.jar` | Turns off library log messages |

If `lib/` is empty, download the jars from Maven Central.

Windows (PowerShell or Command Prompt):

```
mkdir lib
curl.exe -L -o lib/sqlite-jdbc-3.53.1.0.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.53.1.0/sqlite-jdbc-3.53.1.0.jar
curl.exe -L -o lib/ical4j-4.3.0.jar https://repo1.maven.org/maven2/org/mnode/ical4j/ical4j/4.3.0/ical4j-4.3.0.jar
curl.exe -L -o lib/slf4j-api-2.0.12.jar https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.12/slf4j-api-2.0.12.jar
curl.exe -L -o lib/slf4j-nop-2.0.12.jar https://repo1.maven.org/maven2/org/slf4j/slf4j-nop/2.0.12/slf4j-nop-2.0.12.jar
curl.exe -L -o lib/commons-codec-1.17.0.jar https://repo1.maven.org/maven2/commons-codec/commons-codec/1.17.0/commons-codec-1.17.0.jar
curl.exe -L -o lib/commons-lang3-3.18.0.jar https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.18.0/commons-lang3-3.18.0.jar
curl.exe -L -o lib/threeten-extra-1.8.0.jar https://repo1.maven.org/maven2/org/threeten/threeten-extra/1.8.0/threeten-extra-1.8.0.jar
```

macOS / Linux: the same commands with `curl` instead of `curl.exe` (use `mkdir -p lib`).

## Compile and run

Windows:

```
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src src/Main.java
java -cp "out;lib/*" Main
```

macOS / Linux:

```
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src src/Main.java
java -cp "out:lib/*" Main
```

## Database

- The schema is in `db/schema.sql`. On start, the program creates `db/clinic.db` if it does not exist and loads everything from it.
- The database starts with one clinic location, three services and seven resources (rooms, equipment and human roles).
- Every change (patients, referrals, availability, appointments, resource assignments) is saved immediately.
- To start over with an empty system, close the program and delete `db/clinic.db`.

## Quick start

1. Choose **1** and enter `data/availabilities.csv` to load the professionals and their slots.
2. Choose **2** and enter `data/appointments.csv` to load the booked appointments (after step 1).
3. Use the other options. Close and restart the program: the data is still there.

## Layers

- `presentation` – `ConsoleUI` (menu); talks only to the controllers
- `domain` – controllers (`BookingController`, `AvailabilityController`, `ResourceController`, `CalendarExportController`, `DateController`), catalogs and domain classes
- `datasource` – `Database` (gateway to SQLite), one data mapper per persisted class, `CsvGateway` (CSV import/export) and `CalendarExportGateway` (.ics export)
