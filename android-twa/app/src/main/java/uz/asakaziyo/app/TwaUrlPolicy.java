package uz.asakaziyo.app;

import java.net.URI;
import java.util.Locale;

/**
 * Pure-Java URL validation policy for ASAKA ZIYO Trusted Web Activity (TWA).
 * Ensures only verified canonical HTTPS origins belonging to ASAKA ZIYO can be launched
 * inside the TWA surface, rejecting cleartext, untrusted, and temporary preview/dev hosts
 * in production builds and falling back safely to the canonical launch URL.
 */
public final class TwaUrlPolicy {
    private TwaUrlPolicy() {
    }

    public static String resolveLaunchingUrl(
            String candidateUrl,
            String defaultLaunchUrl,
            String primaryHost,
            String secondaryHost
    ) {
        return resolveLaunchingUrl(candidateUrl, defaultLaunchUrl, primaryHost, secondaryHost, false);
    }

    public static String resolveLaunchingUrl(
            String candidateUrl,
            String defaultLaunchUrl,
            String primaryHost,
            String secondaryHost,
            boolean allowTemporaryHosts
    ) {
        if (candidateUrl == null || candidateUrl.trim().isEmpty()) {
            return defaultLaunchUrl;
        }
        try {
            URI uri = URI.create(candidateUrl.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || !"https".equalsIgnoreCase(scheme) || host == null || host.isEmpty()) {
                return defaultLaunchUrl;
            }
            if (isTrustedHost(host, primaryHost, secondaryHost, allowTemporaryHosts)) {
                return uri.toString();
            }
        } catch (IllegalArgumentException ignored) {
            return defaultLaunchUrl;
        }
        return defaultLaunchUrl;
    }

    public static boolean isTrustedHost(String host, String primaryHost, String secondaryHost) {
        return isTrustedHost(host, primaryHost, secondaryHost, false);
    }

    public static boolean isTrustedHost(
            String host,
            String primaryHost,
            String secondaryHost,
            boolean allowTemporaryHosts
    ) {
        if (host == null || host.trim().isEmpty()) {
            return false;
        }
        String normalized = normalizeHost(host);
        if (!allowTemporaryHosts && isTemporaryPreviewHost(normalized)) {
            return false;
        }
        String primary = normalizeHost(primaryHost);
        String secondary = normalizeHost(secondaryHost);

        if (!primary.isEmpty() && (normalized.equals(primary) || normalized.equals("www." + primary))) {
            return true;
        }
        if (!secondary.isEmpty()) {
            if (normalized.equals(secondary) || normalized.equals("www." + secondary)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isTemporaryPreviewHost(String host) {
        String normalized = normalizeHost(host);
        if (normalized.isEmpty()) {
            return true;
        }
        if (normalized.startsWith("ais-pre-") || normalized.startsWith("ais-dev-")) {
            return true;
        }
        if (normalized.endsWith(".aistudio.google.com") || normalized.contains("ai.studio")) {
            return true;
        }
        if (normalized.equals("localhost")
                || normalized.endsWith(".localhost")
                || normalized.endsWith(".local")
                || normalized.endsWith(".internal")) {
            return true;
        }
        return normalized.matches("^\\d{1,3}(\\.\\d{1,3}){3}$");
    }

    private static String normalizeHost(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.US);
    }
}
