# Security Summary

During the full source-code security review of **ASAKA ZIYO** (`myapployihagooglestudio/asakaziyoplaymarket`), five real security and configuration defects were identified and fixed across the Android TWA wrapper, backend server, frontend bootstrap, Firebase deployment configuration, and repository documentation, while existing backend and database safeguards were verified against the actual source code.

### Vulnerabilities & Misconfigurations Fixed

1. **Plaintext Admin Password Exposure in Tracked Docs (`ASAKA_ZIYO_REPAIR_TRACKER.md`, `ENVIRONMENT_VARIABLES.md`)**
   - **Risk:** Tracked markdown documentation exposed a plaintext admin password and mixed an archived upstream tracker (`asakaziyoapp`) into this repository.
   - **Fix:** Redacted the plaintext password in both files, explicitly documented that admin credentials must come strictly from environment secrets (`ADMIN_INITIAL_USERNAME` / `ADMIN_INITIAL_PASSWORD`), and added a clear isolation banner marking `ASAKA_ZIYO_REPAIR_TRACKER.md` as archived history only.

2. **Silent Fallback to Temporary Preview Origin in TWA Packaging & Server Links (`android-twa/twa-config.gradle`, `android-twa/gradle.properties`, `android-twa/app/build.gradle`, `app/build.gradle`, `android-twa/twa-manifest.json`, `server.ts`, `.github/workflows/android-release.yml`)**
   - **Risk:** Release packaging and server canonical link generation silently defaulted to a temporary Cloud Run AI Studio preview host (`ais-pre-fapx6w2wmpoi5wsmt2tmpj-...`), which could cause Play Store builds to ship pointing at an ephemeral preview endpoint or break Digital Asset Links verification.
   - **Fix:** Centralized TWA origin configuration in `android-twa/twa-config.gradle` and added a fail-closed `verifyProductionTwaHost` Gradle gate wired into `assembleRelease`, `bundleRelease`, and `lintVitalRelease`. Release builds now refuse to compile unless `ASAKA_TWA_HOST` is explicitly provided, passes strict canonical hostname validation (blocking `ais-pre-*`, `ais-dev-*`, `*.aistudio.google.com`, `localhost`, and IP literals), and `ASAKA_TWA_HOST_VERIFIED=true` is confirmed. Removed the stale preview URL fallback from `server.ts` and `twa-manifest.json`.

3. **Runtime Deep-Link & Temporary-Origin Hardening in TWA Launcher (`android-twa/app/src/main/java/uz/asakaziyo/app/TwaUrlPolicy.java`, `LauncherActivity.java`)**
   - **Risk:** Incoming Android deep-link intents or misconfigured hosts could attempt to launch untrusted origins, cleartext HTTP URLs, dangerous schemes (`javascript:`, `file:`), or temporary preview hosts inside the TWA container.
   - **Fix:** Hardened `TwaUrlPolicy.resolveLaunchingUrl(...)` and added `isTemporaryPreviewHost(...)` so release builds (`BuildConfig.DEBUG == false`) strictly allow only verified HTTPS canonical origins and fall back safely to the canonical launch URL.

4. **Unsafe `innerHTML` Fallback Sink in Frontend Bootstrap (`src/main.tsx`)**
   - **Risk:** The root mount error handler interpolated an exception message into `rootEl.innerHTML` with an inline `onclick` attribute.
   - **Fix:** Replaced `rootEl.innerHTML` with safe DOM APIs (`document.createElement`, `textContent`, and `addEventListener('click', ...)`), eliminating HTML string injection in the error fallback.

5. **Unprovisioned `(default)` Firestore Database Binding (`firebase.json`)**
   - **Risk:** `firebase.json` declared rules for both the authorized named database (`ai-studio-asakaziyoapp-1ea697da-bde1-4c61-a495-c8b1e8c8ca94`) and an unprovisioned `(default)` database, causing rules deployment/emulator drift.
   - **Fix:** Scoped `firebase.json` strictly to the single authorized Firestore database `ai-studio-asakaziyoapp-1ea697da-bde1-4c61-a495-c8b1e8c8ca94` alongside `storage.rules`.

### Existing Safeguards Verified in Source Code

- **Server-Side Secret Isolation (`server.ts`, `server/paymentGatewayAdapter.ts`):** `GEMINI_API_KEY`, `PAYME_SECRET_KEY`, `CLICK_SECRET_KEY`, `SUPABASE_SERVICE_ROLE_KEY`, `ADMIN_SESSION_SECRET`, and `FIREBASE_SERVICE_ACCOUNT_KEY` remain strictly server-side.
- **Admin Auth & Brute-Force Protection (`server.ts`):** Uses PBKDF2-SHA512 password hashing (`pbkdf2_v2:<salt>:<hash>`), HMAC-SHA256 signed `HttpOnly` session cookies, server-side logout token revocation, and Express rate limiting on sensitive endpoints.
- **SSRF Controls on Audio Proxies (`server.ts`):** `/api/quran-quiz/proxy-audio` enforces an explicit HTTPS host allowlist, and `/api/audio/adhan/:trackId` maps track IDs against a static server allowlist (`ADHAN_STREAM_MAP`).
- **Database & Storage Access Control (`firestore.rules`, `storage.rules`):** Default-deny catch-all rules, strict per-user ownership checks on private user collections, and immutable versioned Quran audio objects (`allow update, delete: if false`).
- **Release Signing Integrity (`app/build.gradle`, `android-twa/app/build.gradle`, `android-twa/sign-v8-twa-release.sh`):** Release builds never silently fall back to `debug.keystore`; signing scripts and CI enforce the pinned RSA-4096 certificate SHA-256 fingerprint (`8049b7e65b87ac1e95e7006754475c497b2fb45771c1f4f58b36deefb36c6d2b`).

---

## PoC Verification

### 1. Fail-Closed Release Host Gate (`verifyProductionTwaHost`)
- **Test Case A (Missing Host — Expected FAIL):** Running `gradle :app:bundleRelease` without `-PASAKA_TWA_HOST` / `-PASAKA_TWA_HOST_VERIFIED=true` aborts during `:app:verifyProductionTwaHost` with `RELEASE BLOCKED: ASAKA_TWA_HOST is not set`.
- **Test Case B (Temporary Preview Host — Expected FAIL):** Running `gradle :app:bundleRelease -PASAKA_TWA_HOST=ais-pre-example.asia-southeast1.run.app -PASAKA_TWA_HOST_VERIFIED=true` aborts with `RELEASE BLOCKED: ... temporary preview, dev, localhost, IP, or invalid domain`.
- **Test Case C (Valid Canonical Host Dry-Run — Expected PASS):** Running `gradle :app:assembleRelease :app:bundleRelease -PASAKA_TWA_HOST=asakaziyo.uz -PASAKA_TWA_HOST_VERIFIED=true` passes `verifyProductionTwaHost` and compiles unsigned release APK and AAB with `uz.asakaziyo.app`, `versionCode 801`, `versionName 8.0.1`, and `0` `.so` libraries.

### 2. Runtime Deep-Link & Origin Policy (`TwaUrlPolicyTest`)
- **Command:** `gradle :app:testDebugUnitTest`
- **Verified Behaviors:**
  - Allows `https://asakaziyo.uz/quran?surah=36`, `https://www.asakaziyo.uz/prayer-times`, and explicit canonical secondary origins.
  - Rejects `ais-pre-*.run.app`, `ais-dev-*.run.app`, `localhost`, and `127.0.0.1` when `allowTemporaryHosts = false` (release mode), falling back to canonical `DEFAULT_URL`.
  - Rejects cleartext `http://`, `javascript:alert(1)`, `file:///etc/hosts`, spoofed domains (`asakaziyo.uz.evil.com`), and malformed URLs.

### 3. Static Configuration & DOM Safety Verification
- Confirmed zero occurrences of `ais-pre-fapx6w2wmpoi5wsmt2tmpj` remain in TWA build files, `twa-manifest.json`, CI workflow, `server.ts`, or `GOOGLE_PLAY_RELEASE_GUIDE.md`.
- Confirmed zero `rootEl.innerHTML` assignments remain in `src/main.tsx`.
- Confirmed `firebase.json` parses cleanly and references only `ai-studio-asakaziyoapp-1ea697da-bde1-4c61-a495-c8b1e8c8ca94` + `storage.rules`.
- Confirmed `public/.well-known/assetlinks.json` is valid JSON bound to `uz.asakaziyo.app` and pinned RSA-4096 SHA-256 fingerprint.
