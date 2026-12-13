package dataclean;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

// Step 1: fixes formatting and structural errors.
//   - removes empty rows
//   - removes rows that have the wrong number of columns
//   - trims spaces and removes extra spaces between words
//   - turns placeholders like N/A, null, ? into real "missing" (empty)
//   - makes text consistent (Title Case, emails in lower case)
public class FormatFixer extends CleaningStep {

    // HashSet: fast lookup of words that really mean "no value"
    private static final Set<String> PLACEHOLDERS =
            new HashSet<>(Arrays.asList("n/a", "na", "null", "none", "nan", "?", "-", "missing"));

    public FormatFixer() {
        super("Format and structure fix");
    }

    @Override
    public void apply(Dataset data) {
        List<String[]> rows = data.getRows();
        int columns = data.getColumnCount();
        int emptyRows = 0;
        int badStructure = 0;
        int cellsFixed = 0;
        int caseFixed = 0;

        // Pass 1: structure and spaces
        Iterator<String[]> it = rows.iterator();   // Iterator allows safe removal
        while (it.hasNext()) {
            String[] row = it.next();

            if (Dataset.isMissing(row)) {          // overloaded method for a whole row
                it.remove();
                emptyRows++;
                continue;
            }
            if (row.length != columns) {
                it.remove();
                badStructure++;
                continue;
            }
            for (int i = 0; i < row.length; i++) {
                String old = row[i];
                String value = old.trim().replaceAll("\\s+", " ");
                if (PLACEHOLDERS.contains(value.toLowerCase())) {
                    value = "";
                }
                if (!value.equals(old)) {
                    row[i] = value;
                    cellsFixed++;
                }
            }
        }

        // Pass 2: make text columns consistent (numeric columns are left alone)
        for (int c = 0; c < columns; c++) {
            if (data.isNumericColumn(c)) {
                continue;
            }
            for (String[] row : rows) {
                String value = row[c];
                if (!Dataset.isMissing(value)) {
                    String fixed = fixCase(value);
                    if (!fixed.equals(value)) {
                        row[c] = fixed;
                        caseFixed++;
                    }
                }
            }
        }

        changes = emptyRows + badStructure + cellsFixed + caseFixed;
        if (emptyRows > 0)    addNote(emptyRows + " empty row(s) removed");
        if (badStructure > 0) addNote(badStructure + " row(s) removed (wrong number of columns)");
        if (cellsFixed > 0)   addNote(cellsFixed + " cell(s) cleaned (extra spaces / placeholders)");
        if (caseFixed > 0)    addNote(caseFixed + " text value(s) changed to consistent case");
    }

    // "rAHUL   sharma" -> "Rahul Sharma",  "ABC@Mail.COM" -> "abc@mail.com"
    private String fixCase(String text) {
        if (text.contains("@")) {
            return text.toLowerCase();
        }
        String[] words = text.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)));
                sb.append(w.substring(1).toLowerCase());
            }
            if (i < words.length - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }
}
