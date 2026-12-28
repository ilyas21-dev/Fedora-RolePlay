package com.sampmobile.launcher.fedora.download;

import android.content.Context;

import com.sampmobile.launcher.fedora.api.ResourceManifest;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads one manifest-listed resource into app-private storage and publishes it only after
 * exact-size and SHA-256 verification. Call from a worker thread; archives are never extracted.
 */
public final class ResourceDownloadManager {
    public interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    private static final int BUFFER_SIZE = 32 * 1024;
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build();

    private final File resourceDirectory;

    public ResourceDownloadManager(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        this.resourceDirectory = new File(context.getApplicationContext().getFilesDir(), "fedora/resources");
    }

    public synchronized File download(ResourceManifest.Resource resource, ProgressListener listener)
            throws IOException {
        if (resource == null) throw new IllegalArgumentException("resource is required");
        if (!resourceDirectory.isDirectory() && !resourceDirectory.mkdirs()) {
            throw new IOException("Unable to create private resource directory");
        }

        File canonicalRoot = resourceDirectory.getCanonicalFile();
        File target = new File(canonicalRoot, resource.id + "-" + resource.sha256.substring(0, 16) + ".bin");
        requireDirectChild(canonicalRoot, target);
        if (isVerified(target, resource)) return target;
        if (target.exists() && !target.delete()) throw new IOException("Unable to remove invalid cached resource");
        if (resource.sizeBytes > canonicalRoot.getUsableSpace()) {
            throw new IOException("Insufficient free space for resource download");
        }

        File temporary = new File(canonicalRoot, target.getName() + ".part");
        requireDirectChild(canonicalRoot, temporary);
        if (temporary.exists() && !temporary.delete()) throw new IOException("Unable to clear partial resource");

        Request request = new Request.Builder().url(resource.url).get().build();
        try (Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Resource server returned HTTP " + response.code());
            }
            ResponseBody body = response.body();
            if (body == null) throw new IOException("Resource response had no body");
            long contentLength = body.contentLength();
            if (contentLength >= 0 && contentLength != resource.sizeBytes) {
                throw new IOException("Resource response size does not match manifest");
            }

            MessageDigest digest = sha256Digest();
            long written = 0;
            byte[] buffer = new byte[BUFFER_SIZE];
            try (InputStream input = new BufferedInputStream(body.byteStream());
                 FileOutputStream output = new FileOutputStream(temporary, false)) {
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (written > resource.sizeBytes - count) {
                        throw new IOException("Resource exceeds manifest size");
                    }
                    digest.update(buffer, 0, count);
                    output.write(buffer, 0, count);
                    written += count;
                    if (listener != null) listener.onProgress(written, resource.sizeBytes);
                }
                output.getFD().sync();
            } catch (IOException | RuntimeException e) {
                deletePartial(temporary, e);
                throw e;
            }

            if (written != resource.sizeBytes) {
                IOException error = new IOException("Downloaded resource size does not match manifest");
                deletePartial(temporary, error);
                throw error;
            }
            byte[] actualHash = digest.digest();
            byte[] expectedHash = hexToBytes(resource.sha256);
            if (!MessageDigest.isEqual(actualHash, expectedHash)) {
                IOException error = new IOException("Downloaded resource SHA-256 verification failed");
                deletePartial(temporary, error);
                throw error;
            }
        } catch (IOException | RuntimeException e) {
            if (temporary.exists()) deletePartial(temporary, e);
            throw e;
        }

        if (!temporary.renameTo(target)) {
            IOException error = new IOException("Unable to publish verified resource");
            deletePartial(temporary, error);
            throw error;
        }
        return target;
    }

    private static boolean isVerified(File file, ResourceManifest.Resource resource) throws IOException {
        if (!file.isFile() || file.length() != resource.sizeBytes) return false;
        MessageDigest digest = sha256Digest();
        byte[] buffer = new byte[BUFFER_SIZE];
        long length = 0;
        try (InputStream input = new BufferedInputStream(new java.io.FileInputStream(file))) {
            int count;
            while ((count = input.read(buffer)) != -1) {
                digest.update(buffer, 0, count);
                length += count;
            }
        }
        return length == resource.sizeBytes
                && MessageDigest.isEqual(digest.digest(), hexToBytes(resource.sha256));
    }

    private static void requireDirectChild(File root, File child) throws IOException {
        File canonicalRoot = root.getCanonicalFile();
        File canonicalChild = child.getCanonicalFile();
        if (!canonicalRoot.equals(canonicalChild.getParentFile())) {
            throw new IOException("Resource path escapes private storage");
        }
    }

    private static void deletePartial(File file, Exception original) {
        if (file.exists() && !file.delete()) {
            original.addSuppressed(new IOException("Unable to remove partial resource file"));
        }
    }

    private static MessageDigest sha256Digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    private static byte[] hexToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            bytes[i] = (byte) ((high << 4) | low);
        }
        return bytes;
    }
}
