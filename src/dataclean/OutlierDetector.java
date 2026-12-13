package dataclean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

// Step 3: catches bad values and outliers in numeric columns.
//   - Bad value : text inside a numeric column (e.g. "abc" in Age) -> made empty
//                 (the next step fills it)
//   - Outlier   : number far away from the others -> whole row removed
// Outlier rule (IQR method):
//   Q1 = 25th percentile, Q3 = 75th percentile, IQR = Q3 - Q1
//   value is an outlier if it is below Q1 - 1.5*IQR or above Q3 + 1.5*IQR
public class OutlierDetector extends CleaningStep {

    private static final double FACTOR = 1.5;

    public OutlierDetector() {
        super("Bad values and outliers");
    }

    @Override
    public void apply(Dataset data) {
        List<String[]> rows = data.getRows();

        for (int c = 0; c < data.getColumnCount(); c++) {
            if (!data.isNumericColumn(c)) {
                continue;
            }
            String columnName = data.getHeader()[c];

            // 1) collect valid numbers, blank out bad values
            List<Double> values = new ArrayList<>();   // Double = wrapper class
            int bad = 0;
            for (String[] row : rows) {
                String v = row[c];
                if (Dataset.isMissing(v)) {
                    continue;
                }
                if (Dataset.isNumber(v)) {
                    values.add(Double.valueOf(v));     // String -> Double object
                } else {
                    row[c] = "";
                    bad++;
                }
            }
            if (bad > 0) {
                changes += bad;
                addNote(columnName + ": " + bad + " non-numeric value(s) treated as missing");
            }

            // 2) need at least 4 numbers to find quartiles
            if (values.size() < 4) {
                continue;
            }
            Collections.sort(values);
            double q1 = percentile(values, 0.25);
            double q3 = percentile(values, 0.75);
            double iqr = q3 - q1;
            double low = q1 - FACTOR * iqr;
            double high = q3 + FACTOR * iqr;

            // 3) remove rows whose value is outside the allowed range
            int removed = 0;
            Iterator<String[]> it = rows.iterator();
            while (it.hasNext()) {
                String[] row = it.next();
                if (Dataset.isMissing(row[c])) {
                    continue;
                }
                double number = Double.parseDouble(row[c]);
                if (number < low || number > high) {
                    it.remove();
                    removed++;
                }
            }
            if (removed > 0) {
                changes += removed;
                addNote(String.format("%s: %d row(s) removed (allowed range %.2f to %.2f)",
                        columnName, removed, low, high));
            }
        }
    }

    // percentile of an already sorted list (p = 0.25 means 25th percentile)
    private double percentile(List<Double> sorted, double p) {
        double position = p * (sorted.size() - 1);
        int lower = (int) Math.floor(position);
        int upper = (int) Math.ceil(position);
        double fraction = position - lower;
        return sorted.get(lower) + fraction * (sorted.get(upper) - sorted.get(lower));
    }
}
