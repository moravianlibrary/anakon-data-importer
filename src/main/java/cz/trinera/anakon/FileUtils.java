package cz.trinera.anakon;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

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

    public static void writeJsonToFile(JSONObject jsonObject, File file) {
        try {
            String jsonString = jsonObject.toString(4);  // 4 is the number of spaces for indentation
            Files.write(file.toPath(), jsonString.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
