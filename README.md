# SOEN342_Project

## Team

- Chaoran Chen 40222628
- George Guirguis 40246749 (Team Leader)
- Harish Thandayutham 40250042

## Demo video

[Watch the demo (Google Drive)](https://drive.google.com/file/d/1UzW2EY5nMTpBQ-gHHs4AkzODGKyHnoE9/view?usp=sharing)

## How to run

**1. Go to the code folder**

```
cd iteration_3/Code
```

**2. Compile**

```
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath src src/Main.java
```

**3. Run**

Windows:

```
java -cp "out;lib/*" Main
```

macOS / Linux:

```
java -cp "out:lib/*" Main
```

A menu appears. Type the number of an option and press Enter.

**4. Load sample data (first run)**

1. Choose `1` and enter `data/availabilities.csv`
2. Choose `2` and enter `data/appointments.csv`
3. Choose `8` to see the appointments
