package dataclean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Holds the whole dataset in memory:
//   header -> column names (String array)
//   rows   -> every data row, each row is a String array
// "implements Serializable" lets us save this object to a file as it is.
public class Dataset implements Serializable {

    private static final long serialVersionUID = 1L;

    private String[] header;
    private List<String[]> rows;

    // Constructor 1: empty dataset
    public Dataset() {
        this.header = new String[0];
        this.rows = new ArrayList<>();
    }

    // Constructor 2 (constructor overloading): dataset with column names
    public Dataset(String[] header) {
        this.header = header;
        this.rows = new ArrayList<>();
    }

    public String[] getHeader() {
        return header;
    }

    public List<String[]> getRows() {
        return rows;
    }

    public int getColumnCount() {
        return header.length;
    }

    public int getRowCount() {
        return rows.size();
    }

    public void addRow(String[] row) {
        rows.add(row);
    }

    // Returns all values of one column as a list
    public List<String> getColumn(int index) {
        List<String> column = new ArrayList<>();
        for (String[] row : rows) {
            column.add(row[index]);
        }
        return column;
    }

    // ---------- Method overloading: two methods named isMissing ----------

    // Is a single value missing? (null, empty or only spaces)
    public static boolean isMissing(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Is a whole row empty? (every value in it is missing)
    public static boolean isMissing(String[] row) {
        for (String value : row) {
            if (!isMissing(value)) {
                return false;
            }
        }
        return true;
    }

    // Can this text be converted to a number?
    // Uses the wrapper class Double (Double.parseDouble).
    public static boolean isNumber(String value) {
        try {
            double d = Double.parseDouble(value);
            return !Double.isNaN(d) && !Double.isInfinite(d);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // A column is "numeric" if more than half of its filled values are numbers
    public boolean isNumericColumn(int index) {
        int filled = 0;
        int numbers = 0;
        for (String value : getColumn(index)) {
            if (!isMissing(value)) {
                filled++;
                if (isNumber(value)) {
                    numbers++;
                }
            }
        }
        return numbers > 0 && numbers * 2 > filled;
    }
}
