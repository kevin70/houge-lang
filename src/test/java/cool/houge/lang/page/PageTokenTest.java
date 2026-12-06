package cool.houge.lang.page;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageTokenTest {
    @Test
    void officialSqidsVectorAndRoundTrip() {
        var token = new PageToken(List.of(1L, 2L, 3L));
        assertEquals("86Rf07", token.token());
        assertEquals(token, PageToken.fromToken(token.token()));
        assertEquals(token, PageToken.builder().values(List.of(1L, 2L, 3L)).build());
        assertEquals(123L, PageToken.fromToken(PageToken.of(123, 456).token()).first());
        assertEquals(456L, PageToken.fromToken(PageToken.of(123, 456).token()).second());
    }

    @Test
    void emptyInvalidAndNegative() {
        assertSame(PageToken.empty(), PageToken.fromToken(null));
        assertSame(PageToken.empty(), PageToken.fromToken("!"));
        assertNull(PageToken.empty().token());
        assertThrows(IllegalArgumentException.class, () -> PageToken.of(-1));
        assertThrows(IllegalArgumentException.class, () -> PageToken.of(1, -2));
        assertThrows(IndexOutOfBoundsException.class, () -> PageToken.empty().first());
    }
}
