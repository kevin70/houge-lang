package cool.houge.lang.page;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SortFieldsTest {
    @Test
    void mapsApprovedNamesOnly() {
        var fields = SortFields.builder().item("createdAt").item("userName", "owner").build();
        assertEquals("createdAt", fields.propertyFor("created_at"));
        assertEquals("userName", fields.propertyFor("owner"));
        assertFalse(fields.contains("password"));
        assertNull(fields.propertyFor("password"));
        assertThrows(IllegalArgumentException.class, () -> SortFields.builder().item(" ", "bad"));
        assertThrows(IllegalArgumentException.class, () -> SortFields.builder().item("name", " "));
    }
}
