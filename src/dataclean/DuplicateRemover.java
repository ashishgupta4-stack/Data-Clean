package dataclean;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

// Step 2: removes duplicate rows (keeps the first one).
public class DuplicateRemover extends CleaningStep {

    public DuplicateRemover() {
        super("Duplicate removal");
    }

    @Override
    public void apply(Dataset data) {
        // A HashSet never stores the same value twice.
        // add() returns false if the value was already present.
        Set<String> seen = new HashSet<>();
        Iterator<String[]> it = data.getRows().iterator();

        while (it.hasNext()) {
            String[] row = it.next();
            String key = String.join(",", row);   // whole row as one text
            if (!seen.add(key)) {                 // already seen -> duplicate
                it.remove();
                changes++;
            }
        }
        if (changes > 0) {
            addNote(changes + " duplicate row(s) removed");
        }
    }
}
