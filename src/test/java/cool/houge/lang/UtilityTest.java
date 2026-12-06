package cool.houge.lang;

import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UtilityTest {
    @Test
    void uriAndMasking() {
        var parameters = new LinkedHashMap<String, String>();
        parameters.put("a b", "x&y");
        parameters.put("n", "1");
        assertEquals("/path?x=0&a+b=x%26y&n=1", UriUtils.appendQueryParameters("/path?x=0", parameters));
        assertEquals("/path?a+b=x%26y&n=1", UriUtils.appendQueryParameters("/path?", parameters));
        assertEquals("/path?x=0&a+b=x%26y&n=1", UriUtils.appendQueryParameters("/path?x=0&", parameters));
        assertEquals("/path#f", UriUtils.appendQueryParameters("/path#f", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> UriUtils.appendQueryParameters("/path#f", parameters));
        assertThrows(IllegalArgumentException.class, () -> UriUtils.appendQueryParameters("", parameters));
        assertEquals("138****5678", TextUtils.maskMobile("13812345678"));
        assertEquals("****", TextUtils.maskMobile("12345"));
        assertNull(TextUtils.maskMobile(null));
    }

    @Test
    void nameAndIdCardMasking() {
        assertEquals("张*", TextUtils.maskName("张三"));
        assertEquals("张*明", TextUtils.maskName("张小明"));
        assertEquals("欧**娜", TextUtils.maskName("欧阳娜娜"));
        assertEquals("*", TextUtils.maskName("张"));
        assertEquals("😀*明", TextUtils.maskName("😀小明"));
        assertEquals("", TextUtils.maskName(""));
        assertNull(TextUtils.maskName(null));
        assertEquals("110101********123X", TextUtils.maskIdCard("11010119900101123X"));
        assertEquals("**********", TextUtils.maskIdCard("1234567890"));
        assertEquals("", TextUtils.maskIdCard(""));
        assertNull(TextUtils.maskIdCard(null));
    }

    @Test
    void randomStringHasRequestedLengthAndAlphabet() {
        assertEquals("", TextUtils.randomString(0));
        assertTrue(TextUtils.randomString(32).matches("[0-9A-Za-z]{32}"));
        assertThrows(IllegalArgumentException.class, () -> TextUtils.randomString(-1));
    }
}
