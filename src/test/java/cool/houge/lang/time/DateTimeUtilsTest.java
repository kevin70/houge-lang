package cool.houge.lang.time;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DateTimeUtilsTest {
    @Test
    void parsesCompactSlashAndOffsetFormats() {
        assertEquals(LocalDateTime.of(2026, 4, 12, 10, 30, 45),
                DateTimeUtils.parseLocalDateTime("20260412103045", ZoneOffset.UTC));
        assertEquals(Instant.parse("2026-04-12T00:00:00Z"),
                DateTimeUtils.parseInstant("2026/04/12", ZoneOffset.UTC));
        assertEquals(Instant.parse("2026-04-12T00:00:00Z"),
                DateTimeUtils.parseInstant("2026-04-12T08:00:00+08:00", ZoneOffset.UTC));
        assertNull(DateTimeUtils.parseInstant("not-a-date", ZoneOffset.UTC));
    }

    @Test
    void dayBoundaries() {
        assertEquals(LocalDateTime.of(2026, 4, 12, 0, 0), DayStartTime.of("2026-04-12").toDateTime());
        assertEquals(999_999_999, DayEndTime.of("2026-04-12").toDateTime().getNano());
    }
}
