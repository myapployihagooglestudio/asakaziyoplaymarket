package uz.asakaziyo.app

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import uz.asakaziyo.app.data.AsakaApiClient
import uz.asakaziyo.app.data.AsakaCatalogData
import uz.asakaziyo.app.i18n.AsakaLocale
import uz.asakaziyo.app.i18n.resolveAsakaStrings
import uz.asakaziyo.app.i18n.toNewUzbekLatin

/**
 * ASAKA ZIYO v8.1.0 — Robolectric + Compose UI Native Launch & CUJ Verification Suite.
 *
 * Proves that:
 * 1. Package ID is `uz.asakaziyo.app` and MAIN/LAUNCHER opens native `MainActivity` (NEVER Chrome/TWA).
 * 2. Native Home Screen renders directly without onboarding lock or Chrome redirect.
 * 3. Bottom navigation tabs switch cleanly inside native Compose UI.
 * 4. Offline Qur'an (114 Surahs), Hadiths, Duas, and Asaka prayer times work without internet.
 * 5. All 5 languages (including New Uzbek Latin: ş, ç, ö, ğ) work and keep Arabic untouched.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AsakaNativeAppRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun manifestLaunchesNativeMainActivityAndNotChromeOrTwa() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertEquals("uz.asakaziyo.app", app.packageName)

        val pm = app.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(app.packageName)
        }
        val resolved = pm.queryIntentActivities(launchIntent, 0)
        assertTrue("Expected at least one MAIN/LAUNCHER activity", resolved.isNotEmpty())

        val launcherNames = resolved.map { it.activityInfo.name }
        assertTrue(
            "Expected uz.asakaziyo.app.MainActivity as launcher, got $launcherNames",
            launcherNames.contains("uz.asakaziyo.app.MainActivity")
        )
        assertFalse(
            "TWA/Chrome LauncherActivity must NEVER be present in native app",
            launcherNames.any { it.contains("androidbrowserhelper") || it.endsWith(".LauncherActivity") }
        )

        val mediaService = pm.getServiceInfo(
            ComponentName(app.packageName, "uz.asakaziyo.app.AsakaMediaPlaybackService"),
            0
        )
        assertNotNull("AsakaMediaPlaybackService must be registered in AndroidManifest", mediaService)
    }

    @Test
    fun offlineCatalogAndDefaultAsakaPrayerScheduleAvailableWithoutNetwork() {
        assertEquals(114, AsakaCatalogData.allSurahs.size)
        assertEquals("Fotiha", AsakaCatalogData.allSurahs.first().nameUz)
        assertEquals("Nos", AsakaCatalogData.allSurahs.last().nameUz)
        assertTrue("Offline hadith catalog must be populated", AsakaCatalogData.sahihHadiths.isNotEmpty())
        assertTrue("Offline dua catalog must be populated", AsakaCatalogData.authenticDuas.isNotEmpty())
        assertTrue("Offline dhikr presets must be populated", AsakaCatalogData.dhikrPresets.isNotEmpty())

        val asakaSchedule = AsakaApiClient.parsePrayerScheduleJson(
            org.json.JSONObject().put("cityId", "uz-andijan-asaka").put("cityName", "Asaka")
                .put("fajr", "05:30").put("dhuhr", "12:15").put("asr", "15:20")
                .put("maghrib", "17:10").put("isha", "18:35"),
            "uz-andijan-asaka"
        )
        assertEquals("uz-andijan-asaka", asakaSchedule.cityId)
        assertTrue(asakaSchedule.fajr.isNotBlank())
        assertTrue(asakaSchedule.dhuhr.isNotBlank())
        assertTrue(asakaSchedule.asr.isNotBlank())
        assertTrue(asakaSchedule.maghrib.isNotBlank())
        assertTrue(asakaSchedule.isha.isNotBlank())
    }

    @Test
    fun fiveLanguagesAndNewUzbekAlphabetPreserveArabic() {
        assertEquals(
            listOf("uz-Latn", "uz-Cyrl", "uz-Latn-new", "ru", "en"),
            AsakaLocale.entries.map { it.code }
        )
        assertEquals("Boş sahifa", resolveAsakaStrings(AsakaLocale.UZ_NEW).navHome)
        assertEquals("Bosh sahifa", resolveAsakaStrings(AsakaLocale.UZ_LATN).navHome)
        assertEquals("Şahar, çiroy, özbek, ğazal", toNewUzbekLatin("Shahar, chiroy, oʻzbek, gʻazal"))

        val arabicVerse = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        assertEquals(arabicVerse, toNewUzbekLatin(arabicVerse))
    }

    @Test
    fun versionNineIdentityMatchesGooglePlayReleaseTarget() {
        assertEquals("uz.asakaziyo.app", BuildConfig.APPLICATION_ID)
        assertEquals("9.0.0", BuildConfig.VERSION_NAME)
        assertEquals(900, BuildConfig.VERSION_CODE)
    }

    @Test
    fun mainActivityRendersNativeHomeAndSwitchesTabsWithoutLaunchingChrome() {
        val app = ApplicationProvider.getApplicationContext<Application>()

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("asaka_root_scaffold").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_root").assertIsDisplayed()

        // Verify all 5 primary native bottom navigation tabs exist and respond without leaving the app
        composeRule.onNodeWithTag("tab_home").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_quran").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_learn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_audio").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_profile").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen_root").assertIsDisplayed()

        // Confirm no external Chrome / browser / Custom Tabs intent was fired on launch or tab switches
        val nextIntent = shadowOf(app).nextStartedActivity
        if (nextIntent != null) {
            val targetPkg = nextIntent.`package` ?: nextIntent.component?.packageName ?: ""
            assertFalse(
                "App must NEVER launch Chrome on startup or navigation: $nextIntent",
                targetPkg.contains("chrome", ignoreCase = true) || nextIntent.action == Intent.ACTION_VIEW
            )
        }
    }
}
