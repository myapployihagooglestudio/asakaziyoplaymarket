package uz.asakaziyo.app;

import java.net.URI;
import java.util.Locale;

/**
 * Pure-Java URL validation policy for ASAKA ZIYO Trusted Web Activity (TWA).
 * Ensures only verified HTTPS origins belonging to ASAKA ZIYO can be launched
 * inside the TWA surface, falling back safely to the canonical launch URL.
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
            if (isTrustedHost(host, primaryHost, secondaryHost)) {
                return uri.toString();
            }
        } catch (IllegalArgumentException ignored) {
            return defaultLaunchUrl;
        }
        return defaultLaunchUrl;
    }

    public static boolean isTrustedHost(String host, String primaryHost, String secondaryHost) {
        if (host == null || host.trim().isEmpty()) {
            return false;
        }
        String normalized = host.trim().toLowerCase(Locale.US);
        String primary = normalizeHost(primaryHost);
        String secondary = normalizeHost(secondaryHost);

        if (!primary.isEmpty() && normalized.equals(primary)) {
            return true;
        }
        if (!secondary.isEmpty()) {
            if (normalized.equals(secondary) || normalized.equals("www." + secondary)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeHost(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.US);
    }
}
