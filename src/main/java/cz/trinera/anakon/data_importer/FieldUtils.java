package cz.trinera.anakon.data_importer;

public class FieldUtils {

    public static class ShortenedField {
        private final String original;
        private final String shortened;

        public ShortenedField(String original, String shortened) {
            this.original = original;
            this.shortened = shortened;
        }

        public String getOriginal() {
            return original;
        }

        public String getShortened() {
            return shortened;
        }

        public boolean wasShortened() {
            return !original.equals(shortened);
        }
    }

    public static ShortenedField shortenFieldOver256(String originalField) {
        if (originalField == null) {
            return null;
        }

        //simplified shortening for testing purposes
        /*if (originalField.length() < 10) {
            return new ShortenedField(originalField, originalField);
        } else {
            String shortened = originalField.substring(0, 7) + "...";
            return new ShortenedField(originalField, shortened);
        }*/

        if (originalField.length() <= 256) {
            return new ShortenedField(originalField, originalField);
        } else {
            //first 230 chars
            String prefix = originalField.substring(0, 230);
            //last 23 chars
            String suffix = originalField.substring(originalField.length() - 23);
            //result
            String shortened = prefix + "..." + suffix;
            return new ShortenedField(originalField, shortened);
        }
    }
}
