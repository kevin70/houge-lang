package cool.houge.lang.helidon;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import cool.houge.lang.error.BizCodeException;
import cool.houge.lang.error.BizCodes;
import cool.houge.lang.time.DateRange;
import cool.houge.lang.time.LocalDateRange;
import io.helidon.common.parameters.Parameters;
import io.helidon.common.uri.UriInfo;
import io.helidon.common.uri.UriQuery;
import io.helidon.http.RoutedPath;
import io.helidon.webserver.http.ServerRequest;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class WebSupportTest {
    private final WebSupport web = new WebSupport() {};

    @Test
    void requestBaseUrlOmitsDefaultPortsAndRequestPath() {
        assertEquals("http://example.com", baseUrl("http", "example.com", 80, false));
        assertEquals("https://example.com", baseUrl("https", "example.com", 443, true));
        assertEquals("http://example.com:8080", baseUrl("http", "example.com", 8080, false));
        assertEquals("https://example.com:8443", baseUrl("https", "example.com", 8443, true));
    }

    @Test
    void pageAndSortUseQueryParameters() {
        var page = web.page(request("page=2&page_size=50&include_total=false&sort=-createdAt&sort=name"));
        assertEquals(2, page.page());
        assertEquals(50, page.pageSize());
        assertEquals(50L, page.offset());
        assertFalse(page.includeTotal());
        assertEquals(2, page.sortOrders().size());
        assertTrue(page.sortOrders().getFirst().isDesc());

        var defaults = web.page(request(""));
        assertEquals(1, defaults.page());
        assertEquals(20, defaults.pageSize());
        assertTrue(defaults.includeTotal());
        assertTrue(defaults.sort().isUnsorted());
        assertInvalid("page", () -> web.page(request("page=invalid")));
        assertTrue(web.page(request("include_total=YeS")).includeTotal());
        assertFalse(web.page(request("include_total=0")).includeTotal());
        assertFalse(web.page(request("include_total=maybe")).includeTotal());
        assertThrows(IllegalArgumentException.class, () -> web.page(request("page=0")));
    }

    @Test
    void dateRangesSupportOptionalBoundaries() {
        assertSame(DateRange.EMPTY, web.dateRange(request("")));
        assertSame(LocalDateRange.EMPTY, web.localDateRange(request("")));
        var dates = web.dateRange(request("start_date=2026-04-12&end_date=2026-04-13"));
        assertEquals(LocalDate.of(2026, 4, 12), dates.start());
        assertEquals(LocalDate.of(2026, 4, 13), dates.end());
        assertEquals(LocalDate.of(2026, 4, 12),
                web.localDateRange(request("from=2026-04-12"), "from", "until").start());
        assertNull(web.localDateRange(request("from=2026-04-12"), "from", "until").end());
        assertInvalid("start_date/end_date", () -> web.localDateRange(request("start_date=bad")));
    }

    @Test
    void scalarQueriesSupportDefaultsMappingAndRequiredValues() {
        var request = request("name=%20Houge%20&count=12&id=9000000000&enabled=TRUE");
        assertEquals("Houge", web.queryString(request, "name"));
        assertEquals("default", web.queryString(request, "missing", "default"));
        assertNull(web.queryString(request("name=%20%20"), "name"));
        assertEquals(12, web.queryInt(request, "count"));
        assertEquals(9_000_000_000L, web.queryLong(request, "id"));
        assertTrue(web.queryBoolean(request, "enabled"));
        assertEquals(8, web.queryInt(request, "missing", 8));
        assertEquals(7L, web.queryLong(request, "missing", 7L));
        assertFalse(web.queryBoolean(request, "missing", false));
        assertEquals("12!", web.queryInt(request, "count", value -> value + "!"));
        assertEquals("9000000000!", web.queryLong(request, "id", value -> value + "!"));
        assertEquals("yes", web.queryBoolean(request, "enabled", value -> value ? "yes" : "no"));
        assertEquals("HOUGE", web.queryString(request, "name", String::toUpperCase));
        assertEquals("Houge", web.requireQueryString(request, "name"));
        assertEquals(12, web.requireQueryInt(request, "count"));
        assertEquals(9_000_000_000L, web.requireQueryLong(request, "id"));
        assertTrue(web.requireQueryBoolean(request, "enabled"));
        assertEquals("12", web.requireQueryInt(request, "count", String::valueOf));
        assertEquals("9000000000", web.requireQueryLong(request, "id", String::valueOf));
        assertEquals("true", web.requireQueryBoolean(request, "enabled", String::valueOf));
        assertEquals("Houge!", web.requireQueryString(request, "name", value -> value + "!"));
        assertInvalid("count", () -> web.queryInt(request("count=no"), "count"));
        assertInvalid("id", () -> web.queryLong(request("id=no"), "id"));
        assertFalse(web.queryBoolean(request("enabled=maybe"), "enabled"));
        assertInvalid("name", () -> web.requireQueryString(request("name=%20"), "name"));
        assertInvalid("count", () -> web.requireQueryInt(request(""), "count"));
        assertInvalid("id", () -> web.requireQueryLong(request(""), "id"));
        assertInvalid("enabled", () -> web.requireQueryBoolean(request(""), "enabled"));
    }

    @Test
    void booleanQueriesAcceptCommonAliasesWithoutCaseSensitivity() {
        for (String value : List.of("true", "TRUE", "YeS", "y", "Y", "1")) {
            assertTrue(web.queryBoolean(request("enabled=" + value), "enabled"), value);
        }
        for (String value : List.of("false", "FALSE", "nO", "n", "N", "0", "on", "maybe")) {
            assertFalse(web.queryBoolean(request("enabled=" + value), "enabled"), value);
        }
        assertNull(web.queryBoolean(request(""), "enabled"));
        assertTrue(web.queryBoolean(request("enabled=%20%20"), "enabled", true));
        assertTrue(web.requireQueryBoolean(request("enabled=YES"), "enabled"));
        assertEquals("disabled", web.queryBoolean(request("enabled=N"), "enabled",
                enabled -> enabled ? "enabled" : "disabled"));
    }

    @Test
    void repeatedQueriesAreTrimmedAndValidated() {
        var request = request("number=1&number=%20%20&number=%202%20&status=OPEN&status=CLOSED");
        assertEquals(List.of("1", "2"), web.queryStringList(request, "number"));
        assertEquals(List.of(1, 2), web.queryIntList(request, "number"));
        assertEquals(List.of(1L, 2L), web.queryLongList(request, "number"));
        assertEquals(List.of(Status.OPEN, Status.CLOSED), web.queryEnumList(request, "status", Status.class));
        assertNull(web.queryStringList(request, "missing"));
        assertNull(web.queryIntList(request, "missing"));
        assertNull(web.queryLongList(request, "missing"));
        assertNull(web.queryEnumList(request, "missing", Status.class));
        assertEquals(List.of("fallback"), web.queryStringList(request, "missing", List.of("fallback")));
        assertEquals(List.of(), web.queryStringList(request("number=%20%20"), "number"));
        assertInvalid("number", () -> web.queryIntList(request("number=1&number=bad"), "number"));
        assertInvalid("number", () -> web.queryLongList(request("number=bad"), "number"));
        assertInvalid("status", () -> web.queryEnumList(request("status=UNKNOWN"), "status", Status.class));
    }

    @Test
    void pathParametersUseHelidonConversions() {
        var request = request("");
        RoutedPath path = mock(RoutedPath.class);
        when(request.path()).thenReturn(path);
        when(path.pathParameters()).thenReturn(
                Parameters.createSingleValueMap("path", java.util.Map.of(
                        "id", "42", "enabled", "true", "name", "item")));
        assertEquals(42, web.pathInt(request, "id"));
        assertEquals(42L, web.pathLong(request, "id"));
        assertTrue(web.pathBoolean(request, "enabled"));
        assertEquals("item", web.pathString(request, "name"));
        assertEquals("42", web.pathArg(request, "id").get());

        when(path.pathParameters()).thenReturn(Parameters.createSingleValueMap("path", java.util.Map.of("id", "bad")));
        assertInvalid("id", () -> web.pathInt(request, "id"));
    }

    private static ServerRequest request(String query) {
        ServerRequest request = mock(ServerRequest.class);
        when(request.query()).thenReturn(UriQuery.create(query));
        return request;
    }

    private String baseUrl(String scheme, String host, int port, boolean secure) {
        ServerRequest request = mock(ServerRequest.class);
        UriInfo uri = mock(UriInfo.class);
        when(request.requestedUri()).thenReturn(uri);
        when(request.isSecure()).thenReturn(secure);
        when(uri.scheme()).thenReturn(scheme);
        when(uri.host()).thenReturn(host);
        when(uri.port()).thenReturn(port);
        return web.requestBaseUrl(request);
    }

    private static void assertInvalid(String name, Runnable action) {
        BizCodeException error = assertThrows(BizCodeException.class, action::run);
        assertEquals(BizCodes.INVALID_ARGUMENT, error.getCode());
        assertTrue(error.getRawMessage().contains(name));
    }

    private enum Status {
        OPEN, CLOSED
    }
}
