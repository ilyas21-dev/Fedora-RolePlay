package com.sampmobile.launcher.fedora.api;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Validated metadata used to display and download Fedora City resources. */
public final class ResourceManifest {
    public static final int SUPPORTED_SCHEMA = 1;
    private static final int MAX_MANIFEST_CHARACTERS = 2 * 1024 * 1024;
    private static final int MAX_RESOURCE_ITEMS = 5000;
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,79}");
    private static final Pattern SHA256 = Pattern.compile("[0-9a-fA-F]{64}");

    public static final class Resource {
        public final String id;
        public final String name;
        public final String url;
        public final long sizeBytes;
        public final String sha256;

        public Resource(String id, String name, String url, long sizeBytes, String sha256) {
            if (id == null || !SAFE_ID.matcher(id).matches() || id.equals(".") || id.equals("..")) {
                throw new IllegalArgumentException("Invalid resource id");
            }
            if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Resource name is required");
            if (!isSafeHttpsUrl(url)) throw new IllegalArgumentException("Resource URL must be an absolute HTTPS URL");
            if (sizeBytes <= 0) throw new IllegalArgumentException("Resource size must be positive");
            if (sha256 == null || !SHA256.matcher(sha256).matches()) {
                throw new IllegalArgumentException("Resource SHA-256 must contain 64 hexadecimal characters");
            }
            this.id = id;
            this.name = name;
            this.url = url;
            this.sizeBytes = sizeBytes;
            this.sha256 = sha256.toLowerCase(Locale.US);
        }
    }

    public final int schema;
    public final String version;
    public final List<Resource> resources;

    public ResourceManifest(int schema, String version, List<Resource> resources) {
        if (schema != SUPPORTED_SCHEMA) throw new IllegalArgumentException("Unsupported resource manifest schema");
        if (version == null || version.trim().isEmpty()) throw new IllegalArgumentException("Manifest version is required");
        if (resources == null) throw new IllegalArgumentException("Resource list is required");
        Set<String> ids = new HashSet<>();
        List<Resource> copy = new ArrayList<>(resources.size());
        for (Resource resource : resources) {
            if (resource == null) throw new IllegalArgumentException("Manifest contains a missing resource");
            if (!ids.add(resource.id)) throw new IllegalArgumentException("Duplicate resource id: " + resource.id);
            copy.add(resource);
        }
        this.schema = schema;
        this.version = version;
        this.resources = Collections.unmodifiableList(copy);
    }

    public static ResourceManifest parse(String json) throws ManifestException {
        if (json == null || json.trim().isEmpty()) throw new ManifestException("Empty resource manifest");
        if (json.length() > MAX_MANIFEST_CHARACTERS) throw new ManifestException("Resource manifest is too large");
        try {
            JSONObject root = new JSONObject(json);
            int schema = requiredInt(root, "schema");
            String version = requiredString(root, "version");
            JSONArray entries = root.getJSONArray("resources");
            if (entries.length() > MAX_RESOURCE_ITEMS) throw new ManifestException("Too many resource entries");

            List<Resource> resources = new ArrayList<>(entries.length());
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.optJSONObject(i);
                if (entry == null) throw new ManifestException("Resource entry " + i + " is not an object");
                try {
                    resources.add(new Resource(
                            requiredString(entry, "id"),
                            requiredString(entry, "name"),
                            requiredString(entry, "url"),
                            requiredLong(entry, "sizeBytes"),
                            requiredString(entry, "sha256")));
                } catch (IllegalArgumentException e) {
                    throw new ManifestException("Invalid resource entry " + i + ": " + e.getMessage());
                }
            }
            try {
                return new ResourceManifest(schema, version, resources);
            } catch (IllegalArgumentException e) {
                throw new ManifestException(e.getMessage());
            }
        } catch (JSONException e) {
            throw new ManifestException("Malformed resource manifest: " + e.getMessage());
        }
    }

    private static String requiredString(JSONObject object, String key)
            throws JSONException, ManifestException {
        Object value = object.get(key);
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw new ManifestException("Missing or invalid " + key);
        }
        return (String) value;
    }

    private static int requiredInt(JSONObject object, String key)
            throws JSONException, ManifestException {
        long value = requiredLong(object, key);
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new ManifestException("Invalid " + key);
        }
        return (int) value;
    }

    private static long requiredLong(JSONObject object, String key)
            throws JSONException, ManifestException {
        Object value = object.get(key);
        if (!(value instanceof Number)) throw new ManifestException("Missing or invalid " + key);
        double asDouble = ((Number) value).doubleValue();
        long asLong = ((Number) value).longValue();
        if (Double.isNaN(asDouble) || Double.isInfinite(asDouble) || asDouble != asLong) {
            throw new ManifestException("Invalid " + key);
        }
        return asLong;
    }

    private static boolean isSafeHttpsUrl(String value) {
        if (value == null || value.trim().isEmpty()) return false;
        try {
            URI uri = new URI(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null
                    && uri.getFragment() == null;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    public static final class ManifestException extends Exception {
        public ManifestException(String message) {
            super(message);
        }
    }
}
