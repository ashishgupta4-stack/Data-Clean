package dataclean;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;

// All file work is kept in this one class:
//   CSV read / write  -> text file handling
//   backup save / load -> object serialization
public class FileHandler {

    // Reads a CSV file. First line = column names, other lines = rows.
    // (Simple version: values are separated by commas, no commas inside values.)
    public static Dataset readCsv(File file) throws DataCleanException {
        // try-with-resources closes the file automatically
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new DataCleanException("The file is empty.");
            }
            headerLine = headerLine.replace("\uFEFF", "");   // remove hidden BOM mark if present
            String[] header = headerLine.split(",", -1);      // -1 keeps empty values at the end
            for (int i = 0; i < header.length; i++) {
                header[i] = header[i].trim();
            }

            Dataset data = new Dataset(header);
            String line;
            while ((line = reader.readLine()) != null) {
                data.addRow(line.split(",", -1));
            }
            return data;
        } catch (IOException e) {
            throw new DataCleanException("Could not read the file: " + e.getMessage());
        }
    }

    // Writes the dataset to a CSV file
    public static void writeCsv(Dataset data, File file) throws DataCleanException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(String.join(",", data.getHeader()));
            for (String[] row : data.getRows()) {
                writer.println(String.join(",", row));
            }
        } catch (IOException e) {
            throw new DataCleanException("Could not write the file: " + e.getMessage());
        }
    }

    // Serialization: saves the whole Dataset object into a file
    public static void saveBackup(Dataset data, File file) throws DataCleanException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
        } catch (IOException e) {
            throw new DataCleanException("Could not save backup: " + e.getMessage());
        }
    }

    // Deserialization: rebuilds the Dataset object from a backup file
    public static Dataset loadBackup(File file) throws DataCleanException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Dataset) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new DataCleanException("Could not load backup: " + e.getMessage());
        }
    }
}
