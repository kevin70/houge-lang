package cool.houge.lang;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class Base58Test {
    @Test
    void bitcoinAlphabetAndLeadingZeroes() {
        assertEquals("StV1DL6CwTryKyV", Base58.encode("hello world".getBytes(StandardCharsets.UTF_8)));
        byte[] input = {0, 0, 1, 2, 3, -1};
        assertArrayEquals(input, Base58.decode(Base58.encode(input)));
        assertEquals("11", Base58.encode(new byte[] {0, 0}));
        assertArrayEquals(new byte[] {0, 0}, Base58.decode("11"));
        assertEquals(BigInteger.valueOf(57), Base58.decodeToBigInteger("z"));
        assertEquals("", Base58.encode(new byte[0]));
    }

    @Test
    void rejectsNonAlphabetCharacters() {
        assertThrows(IllegalArgumentException.class, () -> Base58.decode("0"));
        assertThrows(IllegalArgumentException.class, () -> Base58.decode("é"));
    }
}
