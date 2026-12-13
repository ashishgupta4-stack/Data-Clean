package dataclean;

import java.util.ArrayList;
import java.util.List;

// Abstract class: the common base for every cleaning step.
// It cannot be used directly. Each child class must write its own apply().
public abstract class CleaningStep implements Reportable {

    private String name;
    protected int changes = 0;                       // how many changes this step made
    private List<String> notes = new ArrayList<>();  // short messages for the report

    public CleaningStep(String name) {
        this.name = name;
    }

    // Abstract method: no body here, child classes must provide it
    public abstract void apply(Dataset data);

    protected void addNote(String note) {
        notes.add(note);
    }

    // From the Reportable interface. Same for all children, so written once here.
    @Override
    public String getReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(name).append("] ").append(changes).append(" change(s)\n");
        for (String note : notes) {
            sb.append("     - ").append(note).append("\n");
        }
        return sb.toString();
    }
}
