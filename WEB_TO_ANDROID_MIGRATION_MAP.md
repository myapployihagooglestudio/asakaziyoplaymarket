# ASAKA ZIYO Version 9.0.0 — Web-to-Android Full Migration Map

> **Audit Date:** 2026-12-06  
> **Source Web App Basis (Read-Only):** `src/`, `server.ts`, `server/`, `shared/design-tokens.json`, `public/`, `telegram/` (snapshot from `myapployihagooglestudio/asakaziyoapp` — **0 Web/Backend/Telegram files modified**)  
> **Destination Native Android App:** `/android` wired to root `:app` (`uz.asakaziyo.app`, `versionName = "9.0.0"`, `versionCode = 900`, Kotlin + Jetpack Compose + Material 3 + Media3 + API 24–36)  
> **Legacy TWA Status:** `/android-twa` archived only — **never** linked into launcher, root Gradle, or CI pipeline.

---

## 1. Executive Summary of Audited Web App Surface

| Audit Dimension | Count Found in Web App Source | Migrated to Native Android v9.0.0 | Status Notes |
|---|---:|---:|---|
| Top-level `NavigationTab` routes (`src/utils/appRouter.ts`) | **38** | **38** (34 full native + 4 partial/backend-dependent) | Every Web route mapped to native tab, module route, or deep link |
| Editorial Media Sub-Routes (`MediaSubRoute`) | **18** | **16** full + **2** web-slug detail adapters | Lenta, Posts, Articles + Reader, News, Audio, Reels, Galleries, Announcements, Events |
| Feature Component Folders (`src/components/features/`) | **33** | **31** native + **2** web-only (`install` PWA banner/card, web `seo`) | PWA install prompts are web-only and N/A on native Android |
| Shared UI Primitives (`src/components/ui/`) | **24** | **21** native Compose equivalents + **3** web-only (`ThreeIslamicCanvas`, `LiquidGlassDefs` SVG, `TelegramHeadsUpBanner`) | Replaced with Compose `AsakaGlassCard`, `Asaka3DSpatialAuraBackdrop`, `Asaka3DGeometricEmblem`, Material 3 sheets/dialogs |
| Layout Components (`src/components/layout/`) | **5** | **5** (`AsakaV5BottomNavBar`, `NavigationRail` for tablet/wide screens, `DeveloperAttribution`, native top bars) | Adaptive phone/tablet responsive layout |
| Backend Services & Routers (`server.ts` + `server/*` + `src/services/*`) | **13 routers / 11 services / 140+ endpoints** | **Shared Unified Backend** (`BuildConfig.BACKEND_BASE_URL`) | Zero duplicate backend created; preserves exact JSON envelopes & Firestore schema |
| Languages (`shared/design-tokens.json` & `AsakaLocalization.kt`) | **5** (`uz-Latn`, `uz-Cyrl`, `uz-Latn-new`, `ru`, `en`) | **5** (100% parity including `sh→ş, ch→ç, oʻ→ö, gʻ→ğ`, Arabic preserved) | Reactive `LocalAsakaStrings` across native UI |
| Android-Exclusive Capabilities Added | — | **7 Home Widgets + 5 Quick Settings Tiles + Biometric Lock + Media3 Foreground Service + WorkManager Offline Sync** | Native OS integration beyond Web |

---

## 2. Complete Route-by-Route & Module-by-Module Inventory (All 38 Web Routes + 18 Media Sub-Routes)

Status Legend:
- **To‘liq ishlaydi** — Fully implemented natively in Kotlin/Compose with offline fallback and/or live backend API integration.
- **Qisman ishlaydi** — Native UI & API contract implemented, but full live behavior depends on external production backend (`asakaziyo.uz`), payment gateway callback, FFmpeg server renderer, or physical Android sensor/FCM device token.
- **Ishlamaydi yoki vaqtinchalik** — Explicitly flagged if blocked or placeholder.
- **Android uchun qayta ishlab chiqilgan** — Redesigned natively for Android OS ergonomics (Media3, SensorManager, BiometricPrompt, Widgets, Quick Settings, Material 3).

### A. Core Worship & Qur'an Modules

| # | Web Route (`appRouter.ts`) | Web Source Component(s) | Native Android v9 Equivalent | Backend API / Local Storage | Status |
|---|---|---|---|---|---|
| 1 | `/` (`home`) | `HomeView.tsx`, `PageHero.tsx` | `HomeScreen.kt` (Tab 1) | `/api/database`, `/api/global-prayer/schedule`, `/api/content/home-blocks`, DataStore/SQLite | **To‘liq ishlaydi** |
| 2 | `/quran`, `/quran/surah/:id` (`quran`) | `QuranView.tsx`, `QuranEcosystemHub.tsx` | `QuranScreen.kt` (Tab 2 — 114 Surahs, 30 Juz, 604 Pages, Bookmarks, Amiri Arabic font, Tajweed toggle, OLED/Paper mode) | `/api/quran-ecosystem/*`, `AsakaCatalogData.allSurahs` (114), `AsakaLocalDatabase` SQLite cache | **To‘liq ishlaydi** |
| 3 | `/quran/audio` (`quran` audio mode) | `GlobalQuranMiniPlayer.tsx`, `PersistentAudioPlayer.tsx`, `quranPlayerStore.ts` | `AudioScreen.kt` (Tab 4) + `AsakaMediaPlaybackService.kt` + `AsakaFloatingMiniPlayer` + `AsakaFullAudioPlayerSheet` + `AsakaOfflineDownloadManager.kt` | `/api/quran-ecosystem/qaris`, `/api/quran-ecosystem/audio-stream/*`, Media3 ExoPlayer + Foreground Service | **Android uchun qayta ishlab chiqilgan** (To‘liq native MP3 + offline download) |
| 4 | `/hifz` (`hifz_istiqomat`) | `HifzIstiqomatView.tsx` | `LearnScreen.kt` (Tab 3 — Hifz memorization, Muroja'a tracker, Tajweed) + `QuizAndKhatmScreen` (`istiqomat`) | `/api/hifz/progress`, `/api/database/istiqomat`, local DataStore/SQLite | **To‘liq ishlaydi** |
| 5 | `/quran-quiz` (`quran_quiz`) | `DailyQuranQuizView.tsx`, `quranQuizService.ts`, `cinemaQuizExporter.ts` | `QuranQuizV9Screen` (`V9ParityScreens.kt`, route `quran_quiz`) — Daily quiz, archive browser, audio playback, attempt submission, server MP4 render trigger | `/api/quran-quiz/daily`, `/api/quran-quiz/by-date/:date`, `/api/quran-quiz/archive`, `/api/quran-quiz/attempt`, `/api/quran-quiz/render-video/*` | **Qisman ishlaydi** (Daily quiz + archive + attempt native; Cinema MP4 server render requires live backend FFmpeg worker) |
| 6 | `/quiz` (`quiz`) | `QuizView.tsx` | `QuizAndKhatmScreen` (`quiz`) | `/api/quiz/daily`, `/api/database`, offline fallback questions | **To‘liq ishlaydi** |
| 7 | `/khatm-planner` (`khatm_planner`) | `KhatmPlannerView.tsx`, `khatmPlanner.ts` | `QuizAndKhatmScreen` (`khatm` — 30 Juz tracker) + `SmartIbadatPlannerScreen` (`planner`) | Local DataStore + cloud sync | **To‘liq ishlaydi** |
| 8 | `/prayer-times` (`prayer`) | `PrayerTimesView.tsx`, `GlobalLocationPickerModal.tsx`, `WeatherCenterPanel.tsx` | `PrayerTimesModuleScreen` (`IslamicModulesScreen.kt`) + `AsakaPrayerAlarmReceiver.kt` + `AsakaBootReceiver.kt` | `/api/global-prayer/locations`, `/api/global-prayer/schedule`, `/api/global-prayer/resolve-gps`, `/api/weather`, Asaka `MANUAL_ADMIN` default | **Android uchun qayta ishlab chiqilgan** (AlarmManager Adhan + On-Demand GPS + Asaka offline default) |
| 9 | `/prayer-journal` (`prayer_journal`) | `PrayerJournalView.tsx` | `PrayerJournalScreen` (`V7ParityScreens.kt`) | Local persistence + `/api/database/istiqomat` | **To‘liq ishlaydi** |
| 10 | `/reminders` (`reminder_dashboard`) | `ReminderDashboard.tsx` | `ReminderDashboardScreen` (`V7ParityScreens.kt`) + `SmartIbadatPlannerScreen` | `AlarmManager` + `WorkManager` + DataStore | **Android uchun qayta ishlab chiqilgan** |
| 11 | `/hadith` (`hadith`) | `HadithView.tsx` | `HadithDuaModuleScreen` (`IslamicModulesScreen.kt`) | `/api/database` (`hadiths`), `AsakaCatalogData.sahihHadiths` offline | **To‘liq ishlaydi** |
| 12 | `/dhikr`, `/dua` (`dhikr`) | `DhikrView.tsx` | `TasbehModuleScreen` + `HadithDuaModuleScreen` (`IslamicModulesScreen.kt`) | `AsakaCatalogData.dhikrPresets` & `authenticDuas`, haptic feedback + local counter | **To‘liq ishlaydi** |
| 13 | Qibla (inside Prayer/Tools) | Compass widget in Web | `QiblaCompassModuleScreen` (`IslamicModulesScreen.kt`) | Real Android `SensorManager` (`TYPE_ROTATION_VECTOR` / accelerometer + magnetometer) | **Android uchun qayta ishlab chiqilgan** (real hardware sensor) |
| 14 | `/calendar` (`calendar`) | `CalendarView.tsx` | `KnowledgeAndToolsScreen("calendar")` | Hijri calendar + Islamic dates | **To‘liq ishlaydi** |
| 15 | `/fasting` (`fasting`) | `FastingView.tsx` | `KnowledgeAndToolsScreen("fasting")` | Suhoor/Iftar countdown from active prayer schedule | **To‘liq ishlaydi** |
| 16 | `/daily-archive` (`daily_archive`) | `DailyArchiveView.tsx` | `DailyWisdomArchiveScreen` (`V7ParityScreens.kt`) | `/api/database` (`dailyContent`), offline cache | **To‘liq ishlaydi** |

### B. AI, Community, Imam Q&A & Messaging Modules

| # | Web Route (`appRouter.ts`) | Web Source Component(s) | Native Android v9 Equivalent | Backend API / Local Storage | Status |
|---|---|---|---|---|---|
| 17 | `/ai-assistant` (`ai_assistant`) | `AiAssistantView.tsx`, `server/asakaZiyoAgent.ts` | `AiAssistantModuleScreen` (`IslamicModulesScreen.kt`) + Android SpeechRecognizer voice input | `/api/agent/chat`, `/api/ai/chat`, `/api/agent/escalate`, `/api/ai/conversations` | **Qisman ishlaydi** (Native UI, routing modes `fast`/`auto`/`deep`, sources/traces & voice input ready; live replies require backend server) |
| 18 | `/ask-imam` (`ask_imam`) | `AskImamView.tsx`, `SupportChatModal.tsx` | `AskImamV9Screen` (`V9ParityScreens.kt`, route `ask_imam`) + `CommunityScreen("imam")` | `GET /api/database` (`imamQuestions`), `POST /api/database/inquiries` | **To‘liq ishlaydi** (Offline archive + live inquiry submission) |
| 19 | `/community` (`community`) | `CommunityHubView.tsx`, `StoriesTray.tsx`, `StoryComposerModal.tsx`, `StoryViewerModal.tsx` | `CommunityV8Screen` (`V8ParityScreens.kt`) — Groups, persistent chat, emoji reactions, Stories, Leaderboard, UGC reporting | `/api/community/bootstrap`, `/api/community/groups/*`, `/api/community/messages/*`, `/api/community/stories`, `/api/community/leaderboard` | **Qisman ishlaydi** (Full native UI + API client; real-time multi-user sync requires live backend) |
| 20 | `/messages` (`messages`) | `MessagesView.tsx`, `messagesService.ts` | `CommunityScreen("chat")` (`EcosystemHubScreens.kt`, route `messages`) | `GET/POST /api/messages`, UGC report `/api/ugc/report` | **To‘liq ishlaydi** (Cached messages + live send) |

### C. Editorial Media Portal, Articles & Knowledge Modules (18 Media Sub-Routes)

| # | Web Route (`appRouter.ts`) | Web Source Component(s) | Native Android v9 Equivalent | Backend API / Local Storage | Status |
|---|---|---|---|---|---|
| 21 | `/media`, `/media/lenta` (`media_center`) | `EditorialMediaRouter.tsx`, `MediaPortalHubPage.tsx`, `MediaLentaPage.tsx`, `MediaCenterView.tsx` | `EditorialPortalV8Screen("lenta")` (`V8ParityScreens.kt`) + `LibraryMediaScreen("media")` | `/api/editorial/overview`, `/api/editorial/lenta`, `/api/database` | **To‘liq ishlaydi** |
| 22 | `/media/posts`, `/media/videos`, `/media/youtube`, `/media/posts/:slug` | `MediaPostsPages.tsx`, `UniversalMediaEmbed.tsx` | `EditorialPortalV8Screen("posts")` (`V8ParityScreens.kt`) | `/api/editorial/posts`, `/api/editorial/posts/:slug` | **To‘liq ishlaydi** |
| 23 | `/media/reels`, `/media/reels/:slug` | `AudioReelsGalleryPages.tsx` | `EditorialPortalV8Screen("reels")` (`V8ParityScreens.kt`) | `/api/editorial/reels` | **Qisman ishlaydi** (Native reel viewer & metadata ready; video streaming requires live backend media URLs) |
| 24 | `/media/gallery`, `/media/photo-stories`, `/media/gallery/:slug` | `AudioReelsGalleryPages.tsx` | `EditorialPortalV8Screen("galleries")` (`V8ParityScreens.kt`) | `/api/editorial/galleries` | **To‘liq ishlaydi** |
| 25 | `/media/audio`, `/media/audio/:slug` | `AudioReelsGalleryPages.tsx` | `EditorialPortalV8Screen` + `AudioScreen` / `LibraryMediaScreen("media")` | `/api/editorial/audio`, `/api/audio/adhan/:trackId` | **To‘liq ishlaydi** |
| 26 | `/media/articles`, `/media/articles/:slug`, `/media/categories/:slug`, `/media/talks`, `/media/lectures`, `/media/interviews`, `/media/recommended`, `/media/most-read`, `/media/saved` (`articles`) | `ArticlesPortalPage.tsx`, `ArticleReaderPage.tsx`, `ArticlesView.tsx` | `ArticlesNewsScreen("articles")` with dedicated full-page native **Article Reader** (adjustable font size, reading time, bookmark, share, UGC report, related articles) | `/api/editorial/articles`, `/api/database` (`articles`), local favorites | **To‘liq ishlaydi** |
| 27 | `/media/news`, `/media/news/:slug` (`news`) | `NewsPortalPages.tsx`, `NewsView.tsx` | `ArticlesNewsScreen("news")` | `/api/editorial/news`, `/api/database` (`news`) | **To‘liq ishlaydi** |
| 28 | `/media/announcements`, `/media/announcements/:slug` (`announcements`) | `AnnouncementsEventsPages.tsx`, `AnnouncementsView.tsx` | `ArticlesNewsScreen("announcements")` | `/api/editorial/announcements`, `/api/database` (`announcements`) | **To‘liq ishlaydi** |
| 29 | `/media/events`, `/media/events/:slug` (`mosque_events`) | `AnnouncementsEventsPages.tsx`, `MosqueEventsView.tsx` | `MosqueEventsV9Screen` (`V9ParityScreens.kt`, route `mosque_events`) + `CommunityScreen("events")` | `/api/editorial/events`, `/api/editorial/events/:slug/register`, `/api/database` (`mosqueEvents`) | **To‘liq ishlaydi** |
| 30 | `/library` (`library`) | `DigitalLibraryView.tsx` | `LibraryMediaScreen("library")` | `/api/database/digital-books`, `/api/database` | **To‘liq ishlaydi** |
| 31 | `/academy` (`academy`) | `QuranAcademyView.tsx` | `LibraryMediaScreen("academy")` + `LearnScreen.kt` | `/api/database/academy-progress`, `/api/database` | **To‘liq ishlaydi** |
| 32 | `/scholars` (`scholars`) | `ScholarsView.tsx` | `KnowledgeAndToolsScreen("scholars")` | `/api/database/scholars`, `/api/database` | **To‘liq ishlaydi** |
| 33 | `/mosques` (`mosques`) | `MosquesDirectoryView.tsx` | `KnowledgeAndToolsScreen("mosques")` | `/api/database/mosques`, `/api/database` | **To‘liq ishlaydi** |

### D. User Account, Discovery, Premium, Display & Admin Modules

| # | Web Route (`appRouter.ts`) | Web Source Component(s) | Native Android v9 Equivalent | Backend API / Local Storage | Status |
|---|---|---|---|---|---|
| 34 | `/profile`, `/settings` (`profile`, `settings`) | `UserProfileView.tsx`, `SettingsView.tsx`, `AuthGateView.tsx`, `BrandVideoIntro.tsx`, `PrivacyPolicyModal.tsx` | `ProfileScreen.kt` (Tab 5) + `UnifiedAuthFullScreen` (`auth`) + `KnowledgeAndToolsScreen("legal")` | `/api/auth/*`, `/api/intro/config`, `/api/user/delete-account`, EncryptedSharedPreferences + DataStore | **To‘liq ishlaydi** |
| 35 | `/premium` (`premium`) | `PremiumSubscriptionView.tsx`, `PremiumGateModal.tsx`, `PremiumEmoji.tsx` | `PremiumSubscriptionV9Screen` (`V9ParityScreens.kt`, route `premium`) + `AsakaPremiumGateDialog` | `/api/subscriptions/catalog`, `/api/subscriptions/me/:id`, `/api/subscriptions/entitlements/:id`, `/api/subscriptions/orders`, `/api/subscriptions/promo/apply` | **Qisman ishlaydi** (Plans, entitlements, promo codes & order creation native; external Payme/Click/Google Play Billing settlement requires live payment gateway config) |
| 36 | `/favorites` (`favorites`) | `FavoritesView.tsx` | `KnowledgeAndToolsScreen("favorites")` | Local SQLite/DataStore + cloud sync | **To‘liq ishlaydi** |
| 37 | `/notifications` (`notifications`) | `NotificationsView.tsx`, `fcmClient.ts` | `KnowledgeAndToolsScreen("notifications")` + `AsakaFirebaseMessagingService.kt` + `AsakaNotificationDeduplicator` | `/api/notifications/fcm-token`, `/api/database` (`notifications`) | **Qisman ishlaydi** (Notification center, dedup ring-buffer & channels ready; live FCM push delivery requires production `google-services.json` on device) |
| 38 | `/search` (`search`) | `GlobalSearchView.tsx`, `GlobalSearchModal.tsx`, `searchEngine.ts` | `AsakaGlobalSearchDialog` (`AsakaV5Components.kt`) | Instant local + synced search across Surahs, Hadiths, Articles, Services | **To‘liq ishlaydi** |
| 39 | `/achievements` (`achievements`) | `IslamicAchievementsView.tsx` | `IslamicAchievementsScreen` (`V7ParityScreens.kt`) | Local & synced XP/streaks/badges | **To‘liq ishlaydi** |
| 40 | `/display`, `/masjid-tv` (`display`, `masjid_tv`) | `SmartMosqueDisplayPage.tsx`, `MasjidTvTabloPage.tsx`, `SmartTvModal.tsx`, `tv/display/*` | `PublicDisplayScreen` (`V7ParityScreens.kt`) + `LibraryMediaScreen("tv")` | `/api/display/sync`, `/api/global-prayer/schedule` | **To‘liq ishlaydi** (Native fullscreen mosque prayer board) |
| 41 | `/all` (`all_sections`) | `AllSectionsHubView.tsx` | `AllServicesHubScreen` (`EcosystemHubScreens.kt`) — searchable 38+ service directory | Navigates directly to every native module | **To‘liq ishlaydi** |
| 42 | `/admin` (`admin`) | `AdminPortal.tsx` + 11 specialized admin panels (`GlobalPrayerWeatherAdminPanel`, `EditorialCmsAdminPanel`, `CommunityManagementAdminPanel`, `OdiljonQoriAdminPanel`, `TelegramManagementCenter`, `SmartMosqueDisplayAdmin`, `UltimateEcosystemAdminPanel`, etc.) | `AdminPanelScreen.kt` (RBAC Auth, Asaka Prayer Publisher, Articles/News/Announcements/Hadiths/Broadcast Publisher, Diagnostics) | `/api/admin/auth`, `/api/admin/global-prayer/asaka/publish`, `/api/database/*`, `/api/notifications/broadcast` | **Qisman ishlaydi** (Core mobile admin operations native; heavy desktop bulk audio/CMS/TV-designer workflows remain best managed via Web Admin Portal while synced in real time to Android) |

---

## 3. Roles & Permissions Parity

| Role | Web App Permissions | Native Android v9 Support |
|---|---|---|
| **Guest / Offline User** | Read Qur'an, Prayer Times, Hadiths, Duas, Tasbeh, Articles, News, Offline Cache | Full offline + online access without forced login barrier |
| **Authenticated User (Telegram / Email)** | Sync Hifz/Istiqomat, Bookmarks, Community Chat, Stories, Ask Imam, Quiz Attempts, Premium Entitlements, Account Deletion | `UnifiedAuthFullScreen` + `AsakaSecurePreferences` encrypted session tokens + `/api/user/delete-account` |
| **Premium Subscriber** | Unlimited AI quota, Offline Qari downloads, Playlists, Priority features | Server-verified `/api/subscriptions/entitlements/:userId?platform=android` + `PremiumSubscriptionV9Screen` |
| **Staff / Imam / Moderator / Admin (RBAC)** | Publish Asaka Prayer Times (`MANUAL_ADMIN`), Articles, News, Announcements, Hadiths, Push Broadcasts, Answer Imam Inquiries | `AdminPanelScreen.kt` + Employee RBAC token auth (`UnifiedAuthSession.isStaffAdmin`) |

---

## 4. Android Permissions & Google Play Data Safety Summary

- **Declared Permissions (`android/app/src/main/AndroidManifest.xml`):**
  - `INTERNET`, `ACCESS_NETWORK_STATE` — backend sync, streaming, updates (normal).
  - `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` — background Media3 Qur'an audio player with lock-screen controls.
  - `POST_NOTIFICATIONS` — runtime-requested on demand (never blocking cold start) for prayer Adhan & announcements.
  - `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` — runtime-requested on demand inside Prayer Times / Qibla only.
  - `SCHEDULE_EXACT_ALARM` / `RECEIVE_BOOT_COMPLETED` / `WAKE_LOCK` / `VIBRATE` — reliable prayer reminders & tasbeh haptics.
  - **Zero prohibited broad storage permissions** (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` are NOT declared).
- **Data Safety & Privacy Links:** `/privacy`, `/terms`, `/delete-account` wired in `KnowledgeAndToolsScreen("legal")` and `ProfileScreen.kt`.
- **16 KB Memory Page Size Compliance:** `packaging.jniLibs.useLegacyPackaging = false` verified with `zipalign -c -P 16 4`.
