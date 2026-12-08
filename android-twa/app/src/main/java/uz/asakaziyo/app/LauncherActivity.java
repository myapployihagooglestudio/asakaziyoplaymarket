package uz.asakaziyo.app;

import android.net.Uri;
import android.os.Bundle;
import androidx.core.splashscreen.SplashScreen;

/**
 * ASAKA ZIYO — Google Play Trusted Web Activity (TWA) Launcher.
 *
 * Opens the ASAKA ZIYO Web App / PWA directly in full-screen Chrome Trusted Web Activity mode
 * (zero browser address bar when Digital Asset Links at /.well-known/assetlinks.json match
 * the app signing certificate), preserving 100% identical Web App UI, Liquid Glass design,
 * audio player, Qur'an, prayer times, AI assistant, media, and admin-driven live content.
 *
 * Notification permission delegation is handled contextually by {@link DelegationService}
 * when the user enables notifications in the Web App rather than blocking cold-start launch.
 */
public class LauncherActivity extends com.google.androidbrowserhelper.trusted.LauncherActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected Uri getLaunchingUrl() {
        Uri rawUri = super.getLaunchingUrl();
        String defaultUrl = getString(R.string.launchUrl);
        String primaryHost = getString(R.string.hostName);
        String secondaryHost = getString(R.string.secondaryHostName);

        String validated = TwaUrlPolicy.resolveLaunchingUrl(
                rawUri != null ? rawUri.toString() : null,
                defaultUrl,
                primaryHost,
                secondaryHost,
                BuildConfig.DEBUG
        );
        return Uri.parse(validated);
    }
}
