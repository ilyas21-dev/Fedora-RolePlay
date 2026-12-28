package com.sampmobile.launcher.fedora.api;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ResourceManifestTest {
    private static final String HASH = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    public void acceptsHttpsResourceAndNormalizesHash() {
        ResourceManifest.Resource resource = new ResourceManifest.Resource(
                "city-map.v1", "City map", "https://cdn.example.org/city.zip", 123, HASH.toUpperCase());
        ResourceManifest manifest = new ResourceManifest(1, "2026-01", Collections.singletonList(resource));

        assertEquals(HASH, manifest.resources.get(0).sha256);
        assertEquals("2026-01", manifest.version);
        try {
            manifest.resources.clear();
            fail("Manifest resources must be immutable");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void rejectsUnsafeResourceMetadata() {
        assertInvalid("http://cdn.example.org/file.zip", "safe-id", HASH);
        assertInvalid("https://user:password@cdn.example.org/file.zip", "safe-id", HASH);
        assertInvalid("https://cdn.example.org/file.zip#fragment", "safe-id", HASH);
        assertInvalid("https://cdn.example.org/file.zip", "../escape", HASH);
        assertInvalid("https://cdn.example.org/file.zip", "safe-id", "bad-hash");

        ResourceManifest.Resource item = new ResourceManifest.Resource(
                "duplicate", "one", "https://cdn.example.org/one.zip", 1, HASH);
        try {
            new ResourceManifest(1, "v1", java.util.Arrays.asList(item, item));
            fail("Duplicate resource IDs must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Duplicate"));
        }
    }

    @Test
    public void rejectsUnsupportedSchemaAndEmptyVersion() {
        try {
            new ResourceManifest(2, "v1", new ArrayList<>());
            fail("Unsupported schema must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("schema"));
        }
        try {
            new ResourceManifest(1, " ", new ArrayList<>());
            fail("Empty version must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("version"));
        }
    }

    @Test
    public void adminSessionIsRedactedAndRevocable() {
        AdminSession session = new AdminSession("test-value".toCharArray());
        assertEquals("AdminSession{redacted}", session.toString());
        assertFalse(session.toString().contains("test-value"));
        session.close();
        try {
            session.copyAccessToken();
            fail("Closed sessions must no longer expose a token");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("closed"));
        }
    }

    private static void assertInvalid(String url, String id, String hash) {
        try {
            new ResourceManifest.Resource(id, "resource", url, 1, hash);
            fail("Unsafe resource metadata must be rejected");
        } catch (IllegalArgumentException expected) {
            assertFalse(expected.getMessage().isEmpty());
        }
    }
}
