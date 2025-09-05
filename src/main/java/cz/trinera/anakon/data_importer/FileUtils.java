package cz.trinera.anakon.data_importer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.TreeMap;

public class FileUtils {

    public static JSONObject readJsonFromFile(File file) {
        try {
            String fileContent = new String(Files.readAllBytes(file.toPath()));
            JSONObject jsonObject = new JSONObject(fileContent);
            return jsonObject;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public static void writeJsonToFile(JSONObject jsonObject, File file, boolean sort) {
        try {
            int indentFactor = 2;
            String jsonString = sort ? sortedToString(jsonObject, indentFactor) : jsonObject.toString(indentFactor);
            if (!file.exists()) {
                file.delete();
            }
            Files.write(file.toPath(), jsonString.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Custom method to convert sorted JSONObject to string
    public static String sortedToString(JSONObject jsonObject, int indentFactor) {
        return sortedToString(jsonObject, indentFactor, 0);
    }

    // Helper method for recursion with indent management
    private static String sortedToString(JSONObject jsonObject, int indentFactor, int currentIndent) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        // Sort the keys using TreeMap
        Map<String, Object> sortedMap = new TreeMap<>();
        jsonObject.keySet().forEach(key -> sortedMap.put(key, jsonObject.get(key)));

        // Iterate through the sorted keys and construct the string
        String indent = " ".repeat(currentIndent + indentFactor);
        String delimiter = "";

        for (Map.Entry<String, Object> entry : sortedMap.entrySet()) {
            sb.append(delimiter);  // Add comma after each key-value pair
            sb.append(indent).append("\"").append(entry.getKey()).append("\": ");

            Object value = entry.getValue();
            if (value instanceof JSONObject) {
                sb.append(sortedToString((JSONObject) value, indentFactor, currentIndent + indentFactor));
            } else if (value instanceof JSONArray) {
                sb.append(sortedJSONArrayToString((JSONArray) value, indentFactor, currentIndent + indentFactor));
            } else if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);  // For other types like numbers or booleans
            }
            delimiter = ",\n";  // Add delimiter for next entry
        }
        sb.append("\n").append(" ".repeat(currentIndent)).append("}");

        return sb.toString();
    }

    // Custom method for handling sorted JSONArrays
    private static String sortedJSONArrayToString(JSONArray array, int indentFactor, int currentIndent) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        String indent = " ".repeat(currentIndent + indentFactor);
        String delimiter = "";

        for (int i = 0; i < array.length(); i++) {
            sb.append(delimiter);
            Object value = array.get(i);
            if (value instanceof JSONObject) {
                sb.append(indent).append(sortedToString((JSONObject) value, indentFactor, currentIndent + indentFactor));
            } else if (value instanceof JSONArray) {
                sb.append(indent).append(sortedJSONArrayToString((JSONArray) value, indentFactor, currentIndent + indentFactor));
            } else if (value instanceof String) {
                sb.append(indent).append("\"").append(value).append("\"");
            } else {
                sb.append(indent).append(value);
            }
            delimiter = ",\n";
        }

        sb.append("\n").append(" ".repeat(currentIndent)).append("]");
        return sb.toString();
    }

    public static void checkExistingReadableFile(File file) {
        if (!file.exists()) {
            throw new RuntimeException("File does not exist: " + file.getAbsolutePath());
        }
        if (!file.isFile()) {
            throw new RuntimeException("File is not a file: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            throw new RuntimeException("Cannot read file: " + file.getAbsolutePath());
        }
    }

    public static void checkExistingReadableDir(File dir) {
        if (!dir.exists()) {
            throw new RuntimeException("Directory does not exist: " + dir.getAbsolutePath());
        }
        if (!dir.isDirectory()) {
            throw new RuntimeException("Path is not a directory: " + dir.getAbsolutePath());
        }
        if (!dir.canRead()) {
            throw new RuntimeException("Cannot read directory: " + dir.getAbsolutePath());
        }
    }

    public static void checkExistingWritableDir(File dir) {
        if (!dir.exists()) {
            throw new RuntimeException("Directory does not exist: " + dir.getAbsolutePath());
        }
        if (!dir.isDirectory()) {
            throw new RuntimeException("Path is not a directory: " + dir.getAbsolutePath());
        }
        if (!dir.canWrite()) {
            throw new RuntimeException("Cannot write to directory: " + dir.getAbsolutePath());
        }
    }

}

