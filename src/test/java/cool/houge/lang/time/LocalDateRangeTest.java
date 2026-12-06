package cool.houge.lang.time;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class LocalDateRangeTest {
    @Test
    void optionalBoundariesAndConsumers() {
        assertSame(LocalDateRange.EMPTY, LocalDateRange.ofNullable(null, ""));
        var range = LocalDateRange.ofNullable("2026-04-12", null);
        var dates = new ArrayList<LocalDate>();
        range.applyFromTo(dates::add, dates::add);
        assertEquals(LocalDate.of(2026, 4, 12), range.from().orElseThrow());
        assertTrue(range.to().isEmpty());
        assertEquals(1, dates.size());
        assertThrows(IllegalArgumentException.class, () -> LocalDateRange.ofNullable(" ", null));
        assertThrows(IllegalArgumentException.class, () -> LocalDateRange.ofNullable("2026-04-13", "2026-04-12"));
    }
}
