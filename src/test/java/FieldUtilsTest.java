import cz.trinera.anakon.data_importer.FieldUtils;
import org.junit.jupiter.api.Test;

import static cz.trinera.anakon.data_importer.FieldUtils.ShortenedField;
import static org.junit.jupiter.api.Assertions.*;

public class FieldUtilsTest {

    private static final String chars50 = "123456789_123456789_123456789_123456789_123456789_";
    private static final String chars10 = "123456789_";

    @Test
    public void testShortenFieldOver256Null() {
        String originalField = null;
        ShortenedField result = FieldUtils.shortenFieldOver256(originalField);
        assertNull(result);
    }

    @Test
    public void testShortenFieldOver256Short() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "12345";
        ShortenedField result = FieldUtils.shortenFieldOver256(originalField);
        assertEquals(originalField, result.getOriginal());
        assertEquals(originalField, result.getShortened());
        assertFalse(result.wasShortened());
    }

    @Test
    public void testShortenFieldOver256Exact() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456";
        ShortenedField result = FieldUtils.shortenFieldOver256(originalField);
        assertEquals(256, result.getShortened().length());
        assertEquals(originalField, result.getOriginal());
        assertEquals(originalField, result.getShortened());
        assertFalse(result.wasShortened());
    }

    @Test
    public void testShortenFieldOver256OneExtra() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456" + "7";
        ShortenedField result = FieldUtils.shortenFieldOver256(originalField);
        String expected = chars50 + chars50 + chars50 + chars50 + chars10 + chars10 + chars10 + "..." + "56789_123456789_1234567";
        assertEquals(originalField, result.getOriginal());
        assertEquals(256, result.getShortened().length());
        assertEquals(expected, result.getShortened());
        assertTrue(result.wasShortened());
    }

    @Test
    public void testShortenFieldOver256FiveExtra() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456" + "789_0";
        ShortenedField result = FieldUtils.shortenFieldOver256(originalField);
        String expected = chars50 + chars50 + chars50 + chars50 + chars10 + chars10 + chars10 + "..." + "9_123456789_123456789_0";
        assertEquals(originalField, result.getOriginal());
        assertEquals(256, result.getShortened().length());
        assertEquals(expected, result.getShortened());
        assertTrue(result.wasShortened());
    }
}
