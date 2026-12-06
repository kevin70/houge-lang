package cool.houge.lang.time;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class DateRangeTest {
    @Test
    void emptyAndOpenRanges() {
        assertSame(DateRange.EMPTY, DateRange.ofNullable("", null));
        assertTrue(DateRange.ofNullable(null, "2026-04-13").from(ZoneOffset.UTC).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> DateRange.ofNullable(" ", null));
        assertThrows(IllegalArgumentException.class,
                () -> DateRange.of(LocalDate.of(2026, 4, 14), LocalDate.of(2026, 4, 13)));
    }

    @Test
    void inclusiveBoundaries() {
        var range = DateRange.ofNullable("2026-04-12", "2026-04-13");
        assertEquals(Instant.parse("2026-04-12T00:00:00Z"), range.from(ZoneOffset.UTC).orElseThrow());
        assertEquals(Instant.parse("2026-04-13T23:59:59.999999999Z"), range.to(ZoneOffset.UTC).orElseThrow());
    }

    @Test
    void daylightSavingUsesDateSpecificOffsets() {
        var range = DateRange.ofNullable("2026-03-08", "2026-03-08");
        ZoneId zone = ZoneId.of("America/New_York");
        assertEquals(Instant.parse("2026-03-08T05:00:00Z"), range.from(zone).orElseThrow());
        assertEquals(Instant.parse("2026-03-09T03:59:59.999999999Z"), range.to(zone).orElseThrow());
    }

    @Test
    void stringParsingAndConsumerOverloads() {
        var range = DateRange.of("20260412", "2026/04/13");
        var from = new AtomicReference<Instant>();
        var to = new AtomicReference<Instant>();
        range.applyFromTo(ZoneOffset.UTC, from::set, to::set);
        assertEquals(Instant.parse("2026-04-12T00:00:00Z"), from.get());
        assertEquals(Instant.parse("2026-04-13T23:59:59.999999999Z"), to.get());
        assertThrows(IllegalArgumentException.class, () -> DateRange.of("", "2026-04-13"));
    }
}
