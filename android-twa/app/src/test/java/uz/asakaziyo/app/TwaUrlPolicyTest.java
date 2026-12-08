package uz.asakaziyo.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TwaUrlPolicyTest {
    private static final String PRIMARY_HOST = "asakaziyo.uz";
    private static final String SECONDARY_HOST = "asakaziyo.uz";
    private static final String DEFAULT_URL = "https://" + PRIMARY_HOST + "/";
    private static final String TEMP_PREVIEW_HOST =
            "ais-pre-example1234567890-481023568002.asia-southeast1.run.app";

    @Test
    public void allowsPrimaryOriginAndWwwDeepLinks() {
        String quranUrl = "https://asakaziyo.uz/quran?surah=36";
        String wwwPrayerUrl = "https://www.asakaziyo.uz/prayer-times";

        assertEquals(
                quranUrl,
                TwaUrlPolicy.resolveLaunchingUrl(quranUrl, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
        assertEquals(
                wwwPrayerUrl,
                TwaUrlPolicy.resolveLaunchingUrl(wwwPrayerUrl, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
    }

    @Test
    public void allowsDistinctSecondaryCanonicalDomain() {
        String secondaryOriginUrl = "https://portal.asakaziyo.uz/media/articles/juma-xutbasi";
        assertEquals(
                secondaryOriginUrl,
                TwaUrlPolicy.resolveLaunchingUrl(
                        secondaryOriginUrl,
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        "portal.asakaziyo.uz"
                )
        );
    }

    @Test
    public void rejectsTemporaryPreviewHostsInReleaseMode() {
        String previewDeepLink = "https://" + TEMP_PREVIEW_HOST + "/quran";

        assertTrue(TwaUrlPolicy.isTemporaryPreviewHost(TEMP_PREVIEW_HOST));
        assertTrue(TwaUrlPolicy.isTemporaryPreviewHost("ais-dev-abc123.us-west2.run.app"));
        assertTrue(TwaUrlPolicy.isTemporaryPreviewHost("localhost"));
        assertTrue(TwaUrlPolicy.isTemporaryPreviewHost("127.0.0.1"));
        assertFalse(TwaUrlPolicy.isTemporaryPreviewHost("asakaziyo.uz"));

        // Release mode (allowTemporaryHosts = false) rejects temporary hosts even if passed as primaryHost
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        previewDeepLink,
                        DEFAULT_URL,
                        TEMP_PREVIEW_HOST,
                        SECONDARY_HOST,
                        false
                )
        );

        // Debug mode (allowTemporaryHosts = true) permits explicit preview host for testing
        assertEquals(
                previewDeepLink,
                TwaUrlPolicy.resolveLaunchingUrl(
                        previewDeepLink,
                        DEFAULT_URL,
                        TEMP_PREVIEW_HOST,
                        SECONDARY_HOST,
                        true
                )
        );
    }

    @Test
    public void rejectsCleartextHttpAndDangerousSchemes() {
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "http://" + PRIMARY_HOST + "/quran",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "javascript:alert(1)",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "file:///etc/hosts",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
    }

    @Test
    public void rejectsUntrustedAndSpoofedHosts() {
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "https://evil.example.com/phishing",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "https://asakaziyo.uz.evil.com/quran",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
        assertFalse(TwaUrlPolicy.isTrustedHost("fakeasakaziyo.uz", PRIMARY_HOST, SECONDARY_HOST));
        assertTrue(TwaUrlPolicy.isTrustedHost("ASAKAZIYO.UZ", PRIMARY_HOST, SECONDARY_HOST));
    }

    @Test
    public void fallsBackSafelyOnNullEmptyOrMalformedUrl() {
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(null, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl("   ", DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
        assertEquals(
                DEFAULT_URL,
                TwaUrlPolicy.resolveLaunchingUrl(
                        "https://bad url with spaces",
                        DEFAULT_URL,
                        PRIMARY_HOST,
                        SECONDARY_HOST
                )
        );
    }
}
