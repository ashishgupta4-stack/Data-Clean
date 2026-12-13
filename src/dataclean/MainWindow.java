package dataclean;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

// The only window of the project: a row of buttons and one text area.
public class MainWindow extends JFrame {

    private Dataset data;                       // the dataset currently loaded (null at start)
    private JTextArea logArea = new JTextArea();
    private JFileChooser chooser = new JFileChooser();

    private JButton loadButton = new JButton("Load CSV");
    private JButton cleanButton = new JButton("Clean Data");
    private JButton saveButton = new JButton("Save Cleaned CSV");
    private JButton backupButton = new JButton("Save Backup");
    private JButton restoreButton = new JButton("Load Backup");

    public MainWindow() {
        setTitle("DataClean");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);               // centre on screen

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loadButton);
        buttonPanel.add(cleanButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(backupButton);
        buttonPanel.add(restoreButton);

        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        // Event handling: what happens when each button is clicked
        loadButton.addActionListener(e -> loadCsv());
        cleanButton.addActionListener(e -> cleanData());
        saveButton.addActionListener(e -> saveCsv());
        backupButton.addActionListener(e -> saveBackup());
        restoreButton.addActionListener(e -> loadBackup());

        log("Welcome to DataClean. Click 'Load CSV' to begin.\n");
    }

    // ---------- button actions ----------

    private void loadCsv() {
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                data = FileHandler.readCsv(chooser.getSelectedFile());
                log("Loaded " + chooser.getSelectedFile().getName());
                showPreview();
            } catch (DataCleanException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void cleanData() {
        if (data == null) {
            showError("Load a dataset first.");
            return;
        }
        setButtonsEnabled(false);
        Thread worker = new Thread(new CleanTask(data, this));
        worker.start();                            // run() of CleanTask now runs in the background
    }

    private void saveCsv() {
        if (data == null) {
            showError("Nothing to save. Load a dataset first.");
            return;
        }
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                FileHandler.writeCsv(data, chooser.getSelectedFile());
                log("Saved to " + chooser.getSelectedFile().getName() + "\n");
            } catch (DataCleanException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void saveBackup() {
        if (data == null) {
            showError("Nothing to back up. Load a dataset first.");
            return;
        }
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                FileHandler.saveBackup(data, chooser.getSelectedFile());
                log("Backup saved to " + chooser.getSelectedFile().getName() + "\n");
            } catch (DataCleanException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void loadBackup() {
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                data = FileHandler.loadBackup(chooser.getSelectedFile());
                log("Backup loaded from " + chooser.getSelectedFile().getName());
                showPreview();
            } catch (DataCleanException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ---------- helper methods ----------

    // Can be called from any thread. invokeLater makes the change happen
    // on the GUI thread, because Swing components must only be changed there.
    public void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    // Called by CleanTask when all steps are done
    public void cleaningFinished(int rowsBefore) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("Cleaning finished. Rows: " + rowsBefore + " -> " + data.getRowCount() + "\n");
            showPreview();
            setButtonsEnabled(true);
        });
    }

    // Shows the column names and the first 10 rows
    private void showPreview() {
        logArea.append("Preview (" + data.getRowCount() + " rows, "
                + data.getColumnCount() + " columns):\n");
        logArea.append("  " + String.join(" | ", data.getHeader()) + "\n");
        List<String[]> rows = data.getRows();
        int limit = Math.min(10, rows.size());
        for (int i = 0; i < limit; i++) {
            logArea.append("  " + String.join(" | ", rows.get(i)) + "\n");
        }
        logArea.append("\n");
    }

    private void setButtonsEnabled(boolean enabled) {
        loadButton.setEnabled(enabled);
        cleanButton.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        backupButton.setEnabled(enabled);
        restoreButton.setEnabled(enabled);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "DataClean", JOptionPane.ERROR_MESSAGE);
    }

    // Program starts here
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
