package uz.asakaziyo.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TwaUrlPolicyTest {
    private static final String PRIMARY_HOST =
            "ais-pre-fapx6w2wmpoi5wsmt2tmpj-481023568002.asia-southeast1.run.app";
    private static final String SECONDARY_HOST = "asakaziyo.uz";
    private static final String DEFAULT_URL = "https://" + PRIMARY_HOST + "/";

    @Test
    public void allowsPrimaryOriginDeepLinks() {
        String quranUrl = "https://" + PRIMARY_HOST + "/quran?surah=36";
        assertEquals(
                quranUrl,
                TwaUrlPolicy.resolveLaunchingUrl(quranUrl, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
    }

    @Test
    public void allowsSecondaryCustomDomainAndWww() {
        String customDomainUrl = "https://asakaziyo.uz/media/articles/juma-xutbasi";
        String wwwDomainUrl = "https://www.asakaziyo.uz/prayer-times";

        assertEquals(
                customDomainUrl,
                TwaUrlPolicy.resolveLaunchingUrl(customDomainUrl, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
        assertEquals(
                wwwDomainUrl,
                TwaUrlPolicy.resolveLaunchingUrl(wwwDomainUrl, DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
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
                TwaUrlPolicy.resolveLaunchingUrl("https://bad url with spaces", DEFAULT_URL, PRIMARY_HOST, SECONDARY_HOST)
        );
    }
}
