package cool.houge.lang.page;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageSortTest {
    @Test
    void defaultPageAndLargeOffset() {
        var defaults = Page.of(null, null, null, null);
        assertEquals(1, defaults.page());
        assertEquals(20, defaults.pageSize());
        assertTrue(defaults.includeTotal());
        assertTrue(defaults.sort().isUnsorted());
        assertEquals(4_611_686_011_984_936_962L, Page.of(Integer.MAX_VALUE, Integer.MAX_VALUE, true, null).offset());
        assertThrows(IllegalArgumentException.class, () -> Page.of(0, 20, true, null));
        assertEquals(defaults, Page.builder().build());
    }

    @Test
    void sortIsImmutableAndDeduplicates() {
        var sort = Sort.of(List.of(" name ", "-createdAt", "-NAME", "-", " "));
        assertEquals(2, sort.orders().size());
        assertTrue(sort.orders().get(1).isDesc());
        assertTrue(sort.orders().getFirst().equalsIgnoreCase("NAME"));
        assertTrue(Sort.of(List.of("-", " - ", " ")).isUnsorted());
        assertEquals(Sort.unsorted(), Sort.of(null));
        assertEquals(new Sort(List.of(new Sort.Order("name", Sort.Direction.DESC))),
                Sort.of(List.of("- name ", "NAME")));
        assertThrows(UnsupportedOperationException.class,
                () -> sort.orders().add(new Sort.Order("other", Sort.Direction.ASC)));
        assertThrows(IllegalArgumentException.class, () -> Sort.builder().asc(" "));
    }
}
