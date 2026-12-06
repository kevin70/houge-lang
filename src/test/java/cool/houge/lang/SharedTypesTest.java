package cool.houge.lang;

import static org.junit.jupiter.api.Assertions.*;

import cool.houge.lang.error.BizCodeException;
import cool.houge.lang.error.BizCodes;
import cool.houge.lang.error.CustomBizCode;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class SharedTypesTest {
    @Test
    void errorCodesAndException() {
        assertEquals(140003, BizCodes.INVALID_ARGUMENT.code());
        assertEquals(140423, BizCodes.ACCOUNT_LOCKED.code());
        assertEquals("上游服务不可用", BizCodes.BAD_GATEWAY.message());
        var error = new BizCodeException(BizCodes.NOT_FOUND, "missing %s", "account");
        assertEquals("missing account", error.getRawMessage());
        assertEquals("140405: missing account", error.getMessage());
        assertEquals(BizCodes.NOT_FOUND, error.getCode());
        assertEquals(200001, new CustomBizCode(200001, "custom").code());
    }

    @Test
    void permissionsAndDisplayMetadata() {
        assertEquals("REPORT:R", PermissionAction.READ.permissionCode("REPORT"));
        assertEquals("D", PermissionAction.DELETE.code());
        assertEquals("success", SemanticColors.SUCCESS);
        DisplayEnum display = new DisplayEnum() {
            public String getLabel() { return "正常"; }
            public String getColor() { return SemanticColors.SUCCESS; }
        };
        assertEquals("正常", display.getLabel());
    }

    @Test
    void environmentNames() {
        assertEquals(Env.PROD, Env.of(" PROD "));
        assertEquals(Env.DEV, Env.of("Dev"));
        assertEquals("prod", Env.PROD.getShortName());
        assertEquals("Production Environment", Env.PROD.getFullName());
        assertTrue(Env.STG.isProd());
        assertTrue(Env.DEV.isTest());
        assertTrue(Env.SIT.isTest());
        assertTrue(Env.UAT.isTest());
        assertFalse(Env.STG.isTest());
        assertFalse(Env.PROD.isTest());
        assertThrows(IllegalArgumentException.class, () -> Env.of("unknown"));
        assertThrows(IllegalArgumentException.class, () -> Env.of("Production Environment"));
    }

    @Test
    void metadataDefaultsCanBeOverriddenByApplications() {
        Metadata metadata = new Metadata() {
            public String clientAddr() { return "127.0.0.1"; }
            public String userAgent() { return "test-agent"; }
            public String traceId() { return "trace-123"; }
        };
        assertEquals("127.0.0.1", metadata.clientAddr());
        assertEquals("test-agent", metadata.userAgent());
        assertEquals("trace-123", metadata.traceId());
        assertNull(metadata.appPackage());
        assertNull(metadata.appVersion());
        assertEquals(1, metadata.apiVersion());
    }

    @Test
    void environmentSourcesUseFirstNonBlankValue() {
        assertEquals(Env.DEV, Env.resolveCurrent(null, " "));
        assertEquals(Env.SIT, Env.resolveCurrent(" ", " SiT "));
        assertEquals(Env.UAT, Env.resolveCurrent(null, "UAT"));
        assertEquals(Env.PROD, Env.resolveCurrent("prod", "dev"));
        assertThrows(IllegalArgumentException.class, () -> Env.resolveCurrent("unknown", "dev"));
    }

    @Test
    void currentEnvironmentIsCachedOnFirstCall() {
        String configured = System.getenv(Env.ENV_VARIABLE);
        Assumptions.assumeTrue(configured == null || configured.isBlank());
        String original = System.getProperty(Env.ENV_PROPERTY);
        try {
            System.setProperty(Env.ENV_PROPERTY, "sit");
            assertEquals(Env.SIT, Env.current());
            System.setProperty(Env.ENV_PROPERTY, "prod");
            assertEquals(Env.SIT, Env.current());
        } finally {
            restoreProperty(Env.ENV_PROPERTY, original);
        }
    }

    private static void restoreProperty(String name, String value) {
        if (value == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, value);
        }
    }

    @Test
    void ossReferenceFormats() {
        assertNull(OssRef.of(" "));
        assertNull(OssRef.parse(null));
        assertEquals("bucket|path/file", OssRef.parse("bucket|path/file").format());
        assertEquals("path/file", OssRef.parse("path/file").format());
        assertTrue(OssRef.parse("https://example.com/a").isAbsolute());
        assertEquals("//example.com/a", OssRef.parse("//example.com/a").format());
    }
}
