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
| `ical4j-4.3.0.jar` | iCalendar (.ics) library, used by `CalendarExportGateway` |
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

New in Iteration III (menu 11-17):

- **11 Cancel appointment** – frees the slot and lists the waitlisted patients who match it (highest priority first); the slot can be offered right away.
- **12 Close appointment** – marks it COMPLETED and records free-text *additional notes* (fees, prescriptions, follow-up – payments and RAMQ transfer are out of scope).
- **13-17 Waitlist** – request, view, change priority (1 = highest), remove, and offer a slot to a waitlisted patient (the offer is made by phone; if the patient declines, staff can remove them).
- Booking now enforces the business rules from `OCL Constraints.md`: start before end, within the professional's availability, no double booking of professionals or resources ((9:00-9:30) and (9:30-10:00) do not overlap).
- **9 Export to iCalendar** – by professional, patient or referral specialty, from today unless a start date is given. Cancelled appointments are left out. Each event only has the time, "Medical appointment" and the clinic location: no patient name, RAMQ number, insurance, diagnosis or notes.
- A `clinic.db` from an older version is upgraded automatically (new columns `appointment.notes`, `referral.referring_professional`, new table `waitlist_entry`).

## Layers

- `presentation` – `ConsoleUI` (menu); talks only to the controllers
- `domain` – controllers (`BookingController`, `AvailabilityController`, `ResourceController`, `CalendarExportController`, `DateController`), catalogs and domain classes
- `datasource` – `Database` (gateway to SQLite), one data mapper per persisted class, `CsvGateway` (CSV import/export) and `CalendarExportGateway` (Gateway pattern: the only class that uses iCal4j; builds a `Calendar` with one `VEvent` per appointment and writes it with `CalendarOutputter`)
