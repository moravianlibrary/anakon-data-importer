package cz.trinera.anakon.analysis;

public class FieldUtils {

    public static String shortenFieldOver256(String originalField) {
        if (originalField == null) {
            return null;
        }
        if (originalField.length() <= 256) {
            return originalField;
        } else {
            //first 230 chars
            String prefix = originalField.substring(0, 230);
            //last 23 chars
            String suffix = originalField.substring(originalField.length() - 23);
            return prefix + "..." + suffix;
        }
    }
}
