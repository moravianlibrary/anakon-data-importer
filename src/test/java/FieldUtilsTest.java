import cz.trinera.anakon.analysis.FieldUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class FieldUtilsTest {

    private static final String chars50 = "123456789_123456789_123456789_123456789_123456789_";
    private static final String chars10 = "123456789_";

    @Test
    public void testShortenFieldOver256Null() {
        String originalField = null;
        String shortened = FieldUtils.shortenFieldOver256(originalField);
        assertNull(shortened);
    }

    @Test
    public void testShortenFieldOver256Short() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "12345";
        String shortened = FieldUtils.shortenFieldOver256(originalField);
        assertEquals(originalField, shortened);
    }

    @Test
    public void testShortenFieldOver256Exact() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456";
        String shortened = FieldUtils.shortenFieldOver256(originalField);
        assertEquals(256, shortened.length());
        assertEquals(originalField, shortened);
    }

    @Test
    public void testShortenFieldOver256OneExtra() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456" + "7";
        String shortened = FieldUtils.shortenFieldOver256(originalField);
        String expected = chars50 + chars50 + chars50 + chars50 + chars10 + chars10 + chars10 + "..." + "56789_123456789_1234567";
        assertEquals(256, shortened.length());
        assertEquals(expected, shortened);
    }

    @Test
    public void testShortenFieldOver256FiveExtra() {
        String originalField = chars50 + chars50 + chars50 + chars50 + chars50 + "123456" + "789_0";
        String shortened = FieldUtils.shortenFieldOver256(originalField);
        String expected = chars50 + chars50 + chars50 + chars50 + chars10 + chars10 + chars10 + "..." + "9_123456789_123456789_0";
        assertEquals(256, shortened.length());
        assertEquals(expected, shortened);
    }
}
