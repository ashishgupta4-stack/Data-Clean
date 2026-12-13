package dataclean;

import java.util.ArrayList;
import java.util.List;

// The cleaning job. It implements Runnable so it can run in a separate Thread.
// Why a thread? If cleaning ran on the GUI thread, the window would freeze
// on big files. A background thread keeps the window responsive.
public class CleanTask implements Runnable {

    private Dataset data;
    private MainWindow window;

    public CleanTask(Dataset data, MainWindow window) {
        this.data = data;
        this.window = window;
    }

    @Override
    public void run() {
        // The list holds the parent type, but the objects are the child classes
        // (polymorphism). The order of steps matters.
        List<CleaningStep> steps = new ArrayList<>();
        steps.add(new FormatFixer());
        steps.add(new DuplicateRemover());
        steps.add(new OutlierDetector());
        steps.add(new MissingValueHandler());

        int rowsBefore = data.getRowCount();
        window.log("Cleaning started...\n");
        try {
            for (CleaningStep step : steps) {
                step.apply(data);                 // each child does its own work
                window.log(step.getReport());     // shows the report from Reportable
            }
        } catch (RuntimeException e) {
            window.log("Cleaning stopped because of an error: " + e);
        } finally {
            window.cleaningFinished(rowsBefore);  // always re-enable the buttons
        }
    }
}
