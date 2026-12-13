package dataclean;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

// Step 4: handles missing values.
//   - a row with more than half of its values missing is dropped (too little information)
//   - numeric column -> missing values filled with the column mean (average)
//   - text column    -> missing values filled with "Unknown"
public class MissingValueHandler extends CleaningStep {

    private static final double MAX_MISSING_RATIO = 0.5;

    public MissingValueHandler() {
        super("Missing value handling");
    }

    @Override
    public void apply(Dataset data) {
        List<String[]> rows = data.getRows();
        int columns = data.getColumnCount();

        // 1) drop rows that are mostly empty
        int dropped = 0;
        Iterator<String[]> it = rows.iterator();
        while (it.hasNext()) {
            String[] row = it.next();
            int missing = 0;
            for (String value : row) {
                if (Dataset.isMissing(value)) {
                    missing++;
                }
            }
            if ((double) missing / columns > MAX_MISSING_RATIO) {
                it.remove();
                dropped++;
            }
        }
        if (dropped > 0) {
            changes += dropped;
            addNote(dropped + " row(s) removed (more than 50% values missing)");
        }

        // 2) count missing values per column (HashMap: column name -> count)
        Map<String, Integer> missingPerColumn = new HashMap<>();
        for (int c = 0; c < columns; c++) {
            int count = 0;
            for (String[] row : rows) {
                if (Dataset.isMissing(row[c])) {
                    count++;
                }
            }
            missingPerColumn.put(data.getHeader()[c], count);
        }

        // 3) fill the missing values column by column
        for (int c = 0; c < columns; c++) {
            String name = data.getHeader()[c];
            if (missingPerColumn.get(name) == 0) {
                continue;                          // nothing to fill here
            }

            String fillValue;
            if (data.isNumericColumn(c)) {
                double sum = 0;
                int count = 0;
                for (String[] row : rows) {
                    if (!Dataset.isMissing(row[c])) {
                        sum += Double.parseDouble(row[c]);
                        count++;
                    }
                }
                fillValue = String.format("%.2f", sum / count);
            } else {
                fillValue = "Unknown";
            }

            for (String[] row : rows) {
                if (Dataset.isMissing(row[c])) {
                    row[c] = fillValue;
                    changes++;
                }
            }
            addNote(name + ": " + missingPerColumn.get(name) + " missing value(s) filled with " + fillValue);
        }
    }
}
