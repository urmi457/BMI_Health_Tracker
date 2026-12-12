# BMI Health Tracker

Java Swing desktop application - CSE 222 Object Oriented Programming Lab.
Team: Suraiya Rahaman Urmi (232-115-291), Anika Anzum Mim (232-115-309), Section 63 A.

## How to run (Eclipse)
1. Eclipse -> File -> Import -> General -> Existing Projects into Workspace -> select this folder -> Finish.
2. Open `src/bmitracker/Main.java` -> Right-click -> Run As -> Java Application.

**Requires Java (JDK) 8 or newer.** No external libraries.

Data is saved automatically in the `data/` folder (`profiles.csv`, `records.csv`), created on first run.

## Features (from the proposal)

| Requirement | Where |
|---|---|
| Calculate BMI with weight in kg or lb and height in feet+inches or cm (any mix, e.g. kg + 5 ft 2 in), with category | Calculate BMI tab |
| Add, edit, delete profiles (name, age, gender) | Profiles tab |
| Every calculation saved with date to a file | `FileManager`, `data/records.csv` |
| History table with search and sort | History tab (type to search, click headers to sort) |
| Compare latest BMI with previous + health tips | Progress tab (plus a BMI chart) |

## OOP concepts

| Concept | Implementation |
|---|---|
| Classes and Objects | `Person`, `BMIRecord`, `BMICalculator`, `FileManager` |
| Encapsulation | Private fields, getters/setters with validation in `Person` |
| Inheritance | `Adult` and `Child` extend `Person` |
| Polymorphism | `getCategory()` overridden in `Adult` (WHO adult rules) and `Child` (age-based rules) |
| Abstraction | `HealthCalculator` interface (`calculate()`, `getCategory()`), abstract class `Person` |
| Exception Handling | Custom `InvalidInputException`, try-catch for input and file errors |

## Project structure

```
src/bmitracker/
  Main.java                    entry point
  exception/InvalidInputException.java
  logic/HealthCalculator.java  interface
  logic/BMICalculator.java     unit conversion, progress, tips
  logic/FileManager.java       CSV save/load
  logic/DataStore.java         links GUI and data
  model/Person.java            abstract base class
  model/Adult.java, Child.java
  model/BMIRecord.java
  ui/MainFrame.java            window with tabs
  ui/CalculatorPanel.java, ProfilePanel.java, HistoryPanel.java, ProgressPanel.java
```

## Work division
- **Suraiya Rahaman Urmi** - Logic: `model`, `logic` and `exception` packages (OOP classes, BMI calculation, file saving)
- **Anika Anzum Mim** - GUI: `ui` package and `Main.java` (Swing window, tabs, tables, chart)
- Both: testing and documentation

Note: child categories use simplified age-based cut-offs, not the full WHO percentile charts. This is a student project, not medical advice.
