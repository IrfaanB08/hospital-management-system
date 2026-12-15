package service;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Scanner;

public class FileManager {
    public static final String DELIMITER = "|";

    public static ArrayList<String> readAll(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File("data", fileName);
        Scanner reader = null;
        try {
            reader = new Scanner(file, "UTF-8");
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (!line.trim().isEmpty()) lines.add(line);
            }
            if (reader.ioException() != null) throw reader.ioException();
            return lines;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read " + file + ". Run HMS from its project folder.", error);
        } finally {
            if (reader != null) reader.close();
        }
    }

    public static boolean writeAll(String fileName, ArrayList<String> lines) {
        for (String line : lines) {
            if (line == null || line.contains("\n") || line.contains("\r")) return false;
        }
        File folder = new File("data");
        if (!folder.isDirectory() && !folder.mkdirs()) return false;
        File target = new File(folder, fileName);
        if (target.exists() && !target.isFile()) return false;
        File temporary = null;
        File backup = new File(folder, fileName + ".bak");
        PrintWriter writer = null;
        try {
            // Write the new file before replacing the old one.
            temporary = File.createTempFile("hms-", ".tmp", folder);
            writer = new PrintWriter(temporary, "UTF-8");
            for (String line : lines) writer.println(line);
            writer.flush();
            if (writer.checkError()) return false;
            writer.close();
            writer = null;

            // Keep the old file until the new file is in place.
            if (backup.exists()) return false;
            boolean hadOriginal = target.exists();
            if (hadOriginal && !target.renameTo(backup)) return false;
            if (!temporary.renameTo(target)) {
                if (hadOriginal && !backup.renameTo(target)) {
                    throw new IllegalStateException("Restore the backup file: " + backup);
                }
                return false;
            }
            if (hadOriginal && !backup.delete()) {
                System.err.println("Saved successfully, but could not remove backup: " + backup);
            }
            return true;
        } catch (IOException error) {
            System.err.println("Could not save " + fileName + ": " + error.getMessage());
            return false;
        } finally {
            if (writer != null) writer.close();
            if (temporary != null && temporary.exists() && !temporary.delete()) {
                System.err.println("Could not remove temporary file: " + temporary);
            }
        }
    }

    // This handles write failures, not two copies of the app running at once.
    public static boolean writePair(String firstFile, ArrayList<String> firstLines,
    String secondFile, ArrayList<String> secondLines) {
        ArrayList<String> original = readAll(firstFile);
        if (!writeAll(firstFile, firstLines)) return false;
        if (writeAll(secondFile, secondLines)) return true;
        if (!writeAll(firstFile, original)) {
            throw new IllegalStateException("Save and rollback failed. Restore the data backup.");
        }
        return false;
    }

    public static boolean append(String fileName, String line) {
        ArrayList<String> lines = readAll(fileName);
        lines.add(line);
        return writeAll(fileName, lines);
    }

    public static boolean update(String fileName, String id, String newLine) {
        ArrayList<String> lines = readAll(fileName);
        for (int i = 0; i < lines.size(); i++) {
            if (splitLine(lines.get(i))[0].equals(id)) {
                lines.set(i, newLine);
                return writeAll(fileName, lines);
            }
        }
        return false;
    }

    public static boolean delete(String fileName, String id) {
        ArrayList<String> lines = readAll(fileName);
        boolean found = false;
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (splitLine(lines.get(i))[0].equals(id)) {
                lines.remove(i);
                found = true;
            }
        }
        return found && writeAll(fileName, lines);
    }

    public static String[] splitLine(String line) {
        return line.split("\\|", -1);
    }

    public static String nextID(String prefix, String fileName) {
        ArrayList<String> lines = FileManager.readAll(fileName);
        int highest = 0;

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            String id = fields[0];

            if (id.startsWith(prefix)) {
                String numberPart = id.substring(prefix.length());

                if (Validator.isInteger(numberPart)) {
                    int number = Integer.parseInt(numberPart);
                    if (number > highest) {
                        highest = number;
                    }
                }
            }
        }

        return prefix + format(highest + 1);
    }

    // Add leading zeros, for example 7 becomes 007.
    private static String format(int number) {
        if (number < 10) {
            return "00" + number;
        } else if (number < 100) {
            return "0" + number;
        } else {
            return "" + number;
        }
    }
}
