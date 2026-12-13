# DataClean

A simple dataset cleaning tool built with **Java** and **Swing**. Load a CSV file, click one button, and get a clean copy back.

Developed as an MCA Semester 1 Java mini project.

## What it does

| Problem in the data | How DataClean handles it |
|---|---|
| Duplicate rows | Removes repeats and keeps the first copy |
| Irrelevant rows | Removes empty rows, rows with the wrong number of columns, and rows that are more than 50% empty |
| Missing values | Fills numeric columns with the column mean and text columns with `Unknown` |
| Formatting errors | Trims extra spaces, turns `N/A`, `null` and `?` into real missing values, and makes text case consistent |
| Outliers and bad values | Treats text inside a numeric column as missing and removes outliers using the IQR rule |

## Cleaning order

1. `FormatFixer`
2. `DuplicateRemover`
3. `OutlierDetector`
4. `MissingValueHandler`

The order matters. For example, case is fixed before duplicates are checked, and outliers are removed before the mean is calculated.

## Example (from `sample_data.csv`)

- Rows: 19 → 12
- 2 duplicate rows removed
- 2 outlier rows removed (Age `250`, Salary `9999999`)
- 5 missing values filled
- `"  PRIYA   patel "` → `Priya Patel`
- `abc` in the Age column → `24.33` (the column mean)

## Java concepts used

| Concept | Where |
|---|---|
| Classes, constructors, method overloading | `Dataset` (2 constructors, 2 `isMissing()` methods) |
| Abstraction, interfaces, inheritance | `CleaningStep`, `Reportable` and the 4 step classes |
| Arrays, strings, wrapper classes | `String[]` rows, `split`, `trim`, `Double.parseDouble` |
| Packages, exception handling | package `dataclean`, `DataCleanException` |
| Multithreading | `CleanTask` runs cleaning in a background `Thread` |
| File handling, object serialization | `FileHandler` (CSV read/write, backup file) |
| GUI programming | `MainWindow` (Swing) |
| Collection framework | `ArrayList`, `HashSet`, `HashMap`, `Iterator` |

## Project structure

```
DataClean/
├── sample_data.csv
└── src/dataclean/
    ├── MainWindow.java          GUI and main() method
    ├── CleanTask.java           background job that runs the steps
    ├── Dataset.java             holds the table in memory
    ├── FileHandler.java         CSV and backup file reading/writing
    ├── CleaningStep.java        abstract parent of all steps
    ├── Reportable.java          interface for step reports
    ├── FormatFixer.java
    ├── DuplicateRemover.java
    ├── OutlierDetector.java
    ├── MissingValueHandler.java
    └── DataCleanException.java  custom exception
```

## How to run

Requires JDK 11 or later.

```bash
mkdir out
javac -d out src/dataclean/*.java
java -cp out dataclean.MainWindow
```

1. Click **Load CSV** and choose a file (try `sample_data.csv`).
2. Click **Clean Data** and read the report in the window.
3. Click **Save Cleaned CSV** to save the result.

**Save Backup** and **Load Backup** store and restore the dataset as a serialized object file.

## Limitations

- CSV values cannot contain commas (lines are split on commas only).
- A column of IDs is treated as numeric, so a missing ID would be filled with the mean.
- Title Case changes names like `McDonald` to `Mcdonald`.
- Outlier detection is statistical, so it will not catch a value that is impossible but within range.

## Future scope

- Let the user choose which cleaning steps to run
- Show the data in a table (`JTable`)
- Support Excel files

## Author

Your Name, MCA Semester 1
