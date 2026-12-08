package uz.asakaziyo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.asakaziyo.app.AsakaShareUtils
import uz.asakaziyo.app.BuildConfig
import uz.asakaziyo.app.data.AsakaApiClient
import uz.asakaziyo.app.data.AsakaEcosystemApiClient
import uz.asakaziyo.app.i18n.AsakaLocale
import uz.asakaziyo.app.i18n.LocalAsakaStrings
import uz.asakaziyo.app.ui.theme.AsakaGlassCard
import uz.asakaziyo.app.ui.theme.LocalAsakaColors
import uz.asakaziyo.app.viewmodel.AsakaAppViewModel
import uz.asakaziyo.app.viewmodel.AsakaUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ASAKA ZIYO — Exclusive Android Native Screens:
 * 1. Smart Personal Ibadat Planner (`planner`)
 * 2. App Performance & Sync Diagnostics Center (`performance`)
 * 3. Optional Native Onboarding Flow (`V6OnboardingOverlay`)
 */

@Composable
fun SmartIbadatPlannerScreen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    val context = LocalContext.current
    val goalMin = state.settings.dailyQuranGoalMinutes.coerceAtLeast(5)
    val doneMin = state.settings.completedQuranMinutesToday
    val quranPct = ((doneMin.toFloat() / goalMin.toFloat()).coerceIn(0f, 1f))
    val dhikrGoal = state.settings.dailyDhikrGoal.coerceAtLeast(33)
    val dhikrPct = ((state.tasbehTotalToday.toFloat() / dhikrGoal.toFloat()).coerceIn(0f, 1f))
    val ist = state.istiqomatToday
    val completedPrayers = listOf(ist.fajr, ist.dhuhr, ist.asr, ist.maghrib, ist.isha).count { it }

    Column(modifier = Modifier.fillMaxSize()) {
        V6TopBar(
            title = s.pick("Aqlli Ibodat Rejalashtirgichi", "Ақлли Ибодат Режалаштиргичи", "Умный планировщик ибадата", "Smart Ibadat Planner"),
            subtitle = s.pick("Kunlik Qurʼon · Zikr · Hifz · Murojaʼa rejasi", "Кунлик Қуръон · Зикр · Ҳифз · Мурожаъа режаси", "Ежедневный план Корана · Зикра · Хифза", "Daily Qur'an · Dhikr · Hifz · Revision"),
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsakaGlassCard(elevated = true, borderColor = palette.goldAccent) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = palette.goldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    s.pick("Bugungi Ibodat Hisoboti", "Бугунги Ибодат Ҳисоботи", "Отчёт ибадата за сегодня", "Today's Worship Report"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent
                                )
                            }
                            IconButton(onClick = {
                                AsakaShareUtils.shareText(
                                    context,
                                    s.pick("ASAKA ZIYO — Bugungi Ibodat Natijam", "ASAKA ZIYO — Бугунги Ибодат Натижам", "ASAKA ZIYO — Мой результат за сегодня", "ASAKA ZIYO — Today's Worship Summary"),
                                    "${s.prayerTimes}: $completedPrayers/5\n${s.navQuran}: $doneMin/$goalMin\n${s.pick("Zikr", "Зикр", "Зикр", "Dhikr")}: ${state.tasbehTotalToday}/$dhikrGoal\nHifz: ${state.hifzItems.size}",
                                    "planner"
                                )
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = s.pick("Ulashish", "Улашиш", "Поделиться", "Share"), tint = palette.goldAccent)
                            }
                        }

                        Text(
                            "${s.pick("Qurʼon tilovati", "Қуръон тиловати", "Чтение Корана", "Qur'an recitation")}: $doneMin / $goalMin ${s.pick("daqiqa", "дақиқа", "мин", "min")} (${(quranPct * 100).toInt()}%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                        LinearProgressIndicator(
                            progress = { quranPct },
                            color = palette.goldAccent,
                            trackColor = palette.glassSurface,
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(10, 15, 30, 60).forEach { m ->
                                val active = goalMin == m
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) palette.goldSoftBg else palette.glassSurface,
                                    border = BorderStroke(1.dp, if (active) palette.goldAccent else palette.luminousBorder),
                                    modifier = Modifier.weight(1f).clickable { vm.updateDailyGoal(m) }
                                ) {
                                    Text(
                                        "$m ${s.pick("daq", "дақ", "мин", "min")}",
                                        color = if (active) palette.goldAccent else palette.textSecondary,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                        OutlinedButton(onClick = { vm.logReadingMinutes(5) }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                s.pick("+5 daqiqa Qurʼon tilovatini belgilash", "+5 дақиқа Қуръон тиловатини белгилаш", "+5 минут чтения Корана", "Log +5 minutes of Qur'an reading"),
                                color = palette.emeraldAccent
                            )
                        }
                    }
                }
            }

            item {
                AsakaGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "${s.pick("Kunlik Zikr Maqsadi", "Кунлик Зикр Мақсади", "Дневная цель зикра", "Daily Dhikr Goal")}: ${state.tasbehTotalToday} / $dhikrGoal",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        LinearProgressIndicator(
                            progress = { dhikrPct },
                            color = palette.emeraldAccent,
                            trackColor = palette.glassSurface,
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(33, 99, 300, 1000).forEach { target ->
                                val active = dhikrGoal == target
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) palette.emeraldSoftBg else palette.glassSurface,
                                    border = BorderStroke(1.dp, if (active) palette.emeraldAccent else palette.luminousBorder),
                                    modifier = Modifier.weight(1f).clickable { vm.updateDailyDhikrGoal(target) }
                                ) {
                                    Text("$target", color = if (active) palette.emeraldAccent else palette.textSecondary, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                AsakaGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "${s.pick("5 Vaqt Namoz va Istiqomat", "5 Вақт Намоз ва Истиқомат", "5 намазов и постоянство", "5 Daily Prayers & Istiqomat")} ($completedPrayers/5)",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.goldAccent
                        )
                        val items = listOf(
                            "fajr" to (s.pick("Bomdod", "Бомдод", "Фаджр", "Fajr") to ist.fajr),
                            "dhuhr" to (s.pick("Peshin", "Пешин", "Зухр", "Dhuhr") to ist.dhuhr),
                            "asr" to (s.pick("Asr", "Аср", "Аср", "Asr") to ist.asr),
                            "maghrib" to (s.pick("Shom", "Шом", "Магриб", "Maghrib") to ist.maghrib),
                            "isha" to (s.pick("Xufton", "Хуфтон", "Иша", "Isha") to ist.isha),
                            "quranRead" to (s.pick("Kunlik Qurʼon oʻqildi", "Кунлик Қуръон ўқилди", "Ежедневный Коран прочитан", "Daily Qur'an completed") to ist.quranRead),
                            "morningDhikr" to (s.pick("Tonggi va kechki zikrlar", "Тонгги ва кечки зикрлар", "Утренний и вечерний зикр", "Morning & evening adhkar") to ist.morningDhikr),
                            "charity" to (s.pick("Sadaqa va yaxshilik", "Садақа ва яхшилик", "Садака и благое дело", "Charity & good deed") to ist.charity)
                        )
                        items.forEach { (field, pair) ->
                            val (label, done) = pair
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.toggleIstiqomatField(field) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = if (done) palette.emeraldAccent else palette.textPrimary)
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = label,
                                    tint = if (done) palette.emeraldAccent else palette.textMuted
                                )
                            }
                        }
                    }
                }
            }

            item {
                AsakaGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            s.pick("Aqlli Bildirishnoma Markazi", "Ақлли Билдиришнома Маркази", "Центр умных напоминаний", "Smart Reminder Center"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.goldAccent
                        )
                        PlannerToggle(s.pick("Namoz va Azon eslatmalari", "Намоз ва Азон эслатмалари", "Напоминания о намазе и азане", "Prayer & Adhan reminders"), state.settings.prayerNotificationsEnabled) { vm.updatePrayerNotifications(it) }
                        PlannerToggle(s.pick("Kunlik Qurʼon oʻqish eslatmasi", "Кунлик Қуръон ўқиш эслатмаси", "Ежедневное напоминание о Коране", "Daily Qur'an reading reminder"), state.settings.quranReminderEnabled) { vm.updateSmartReminders(quran = it) }
                        PlannerToggle(s.pick("Hifz va Murojaʼa jadvali", "Ҳифз ва Мурожаъа жадвали", "Расписание хифза и повторения", "Hifz & revision schedule"), state.settings.hifzReminderEnabled) { vm.updateSmartReminders(hifz = it) }
                        PlannerToggle(s.pick("Tonggi va kechki zikrlar", "Тонгги ва кечки зикрлар", "Утренний и вечерний зикр", "Morning & evening adhkar"), state.settings.dhikrReminderEnabled) { vm.updateSmartReminders(dhikr = it) }
                    }
                }
            }
        }
    }
}

@Composable
fun AppPerformanceCenterScreen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    val formattedSyncTime = remember(state.lastSyncTimestampMs, s.locale) {
        if (state.lastSyncTimestampMs <= 0L) s.pick("Hali bajarilmagan", "Ҳали бажарилмаган", "Ещё не выполнялось", "Not synced yet")
        else SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US).format(Date(state.lastSyncTimestampMs))
    }
    val totalDownloadedMb = remember(state.downloadedTracks) {
        state.downloadedTracks.sumOf { it.second } / (1024L * 1024L)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        V6TopBar(
            title = s.pick("Ishlash va Sinxronizatsiya Markazi", "Ишлаш ва Синхронизация Маркази", "Центр синхронизации и диагностики", "Performance & Sync Center"),
            subtitle = s.pick("Real-time Backend · Oflayn Kesh · Diagnostika", "Real-time Backend · Офлайн Кеш · Диагностика", "Real-time Backend · Офлайн-кэш · Диагностика", "Real-time Backend · Offline Cache · Diagnostics"),
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsakaGlassCard(elevated = true, borderColor = palette.emeraldAccent) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = palette.emeraldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                s.pick("Markaziy Server Sinxronizatsiyasi", "Марказий Сервер Синхронизацияси", "Синхронизация с сервером", "Central Server Synchronization"),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.emeraldAccent
                            )
                        }
                        DiagRow(s.pick("Ilova versiyasi", "Илова версияси", "Версия приложения", "App version"), "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                        DiagRow(s.pick("Server manzili", "Сервер манзили", "Адрес сервера", "Server endpoint"), BuildConfig.BACKEND_BASE_URL)
                        DiagRow(s.pick("Oxirgi sinxronizatsiya", "Охирги синхронизация", "Последняя синхронизация", "Last sync"), formattedSyncTime)
                        DiagRow("Content Version", state.contentVersion.ifBlank { s.pick("Tekshirilmoqda...", "Текширилмоқда...", "Проверка...", "Checking...") })
                        DiagRow("Manifest ETag", state.contentEtag.take(28).ifBlank { "—" })
                        DiagRow(s.pick("API javob tezligi", "API жавоб тезлиги", "Задержка API", "API latency"), "${AsakaApiClient.lastApiLatencyMs} ms · Sync: ${AsakaEcosystemApiClient.lastSyncLatencyMs} ms")
                        DiagRow(s.pick("Navbatdagi oflayn yozuvlar", "Навбатдаги офлайн ёзувлар", "Очередь офлайн-синхронизации", "Pending offline queue"), "${state.pendingSyncCount}")
                        val err = AsakaApiClient.lastApiError.ifBlank { AsakaEcosystemApiClient.lastSyncError }
                        DiagRow(
                            s.pick("Tarmoq holati", "Тармоқ ҳолати", "Статус сети", "Network status"),
                            if (err.isBlank()) s.pick("Barqaror (HTTP 200 OK)", "Барқарор (HTTP 200 OK)", "Стабильно (HTTP 200 OK)", "Healthy (HTTP 200 OK)") else err
                        )

                        Button(
                            onClick = {
                                vm.checkManifestAndRefresh(force = true)
                                vm.triggerManualSync()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF031814)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.pick("Hozir toʻliq sinxronlash", "Ҳозир тўлиқ синхронлаш", "Синхронизировать сейчас", "Sync all now"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                AsakaGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = palette.goldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                s.pick("Oflayn Kesh va Xotira Holati", "Офлайн Кеш ва Хотира Ҳолати", "Офлайн-кэш и хранилище", "Offline Cache & Storage"),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.goldAccent
                            )
                        }
                        DiagRow(s.pick("Keshlangan suralar (Mushaf)", "Кешланган суралар (Мусҳаф)", "Кэшированные суры", "Cached Mushaf surahs"), "${state.cachedMushafSurahs.size} / 114")
                        DiagRow(s.pick("Yuklab olingan qiroatlar", "Юклаб олинган қироатлар", "Загруженные аудио", "Downloaded recitations"), "${state.downloadedTracks.size} ($totalDownloadedMb MB)")
                        DiagRow(s.pick("Boʻsh xotira", "Бўш хотира", "Свободная память", "Free storage"), "${state.freeStorageMb} MB")
                        DiagRow(s.pick("Namoz rejimi", "Намоз режими", "Режим намаза", "Prayer source"), state.prayerSchedule?.sourceMode ?: s.pick("Kesh", "Кеш", "Кэш", "Cached"))
                        DiagRow(s.pick("Mavjud shaharlar", "Мавжуд шаҳарлар", "Доступные города", "Available cities"), "${state.availableCities.size}")
                        DiagRow(s.pick("Maqola / Hadis / Yangilik", "Мақола / Ҳадис / Янгилик", "Статьи / Хадисы / Новости", "Articles / Hadiths / News"), "${state.centralDb.articles.size} / ${state.centralDb.dynamicHadiths.size} / ${state.centralDb.news.size}")
                        DiagRow(s.pick("Qorilar / Obunalar", "Қорилар / Обуналар", "Чтецы / Подписки", "Qaris / Entitlements"), "${state.qaris.size} / ${state.entitlements.size}")
                    }
                }
            }
        }
    }
}

@Composable
fun V6OnboardingOverlay(
    state: AsakaUiState,
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onComplete: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    var step by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundGradient)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AsakaGlassCard(elevated = true, borderColor = palette.goldAccent) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.goldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ASAKA ZIYO v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = palette.goldAccent, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onComplete) {
                        Text(s.pick("Oʻtkazib yuborish", "Ўтказиб юбориш", "Пропустить", "Skip"), color = palette.textSecondary)
                    }
                }

                when (step) {
                    0 -> {
                        Text(
                            s.pick("Assalomu alaykum! Tilni tanlang", "Ассалому алайкум! Тилни танланг", "Ассаламу алейкум! Выберите язык", "Assalamu alaikum! Choose a language"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            s.pick(
                                "ASAKA ZIYO 5 ta til va Yangi Oʻzbek Lotin yozuvini toʻliq qoʻllab-quvvatlaydi.",
                                "ASAKA ZIYO 5 та тил ва Янги Ўзбек Лотин ёзувини тўлиқ қўллаб-қувватлайди.",
                                "ASAKA ZIYO поддерживает 5 языков, включая новый узбекский латинский алфавит.",
                                "ASAKA ZIYO supports 5 languages including the New Uzbek Latin alphabet."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        AsakaLocale.entries.forEach { loc ->
                            val active = state.settings.languageCode.equals(loc.code, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) palette.goldSoftBg else palette.glassSurface,
                                border = BorderStroke(1.dp, if (active) palette.goldAccent else palette.luminousBorder),
                                modifier = Modifier.fillMaxWidth().clickable { onSelectLanguage(loc.code) }
                            ) {
                                Text(loc.nativeLabel, color = if (active) palette.goldAccent else palette.textPrimary, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                    1 -> {
                        Text(
                            s.pick("Koʻrinish va qulaylik", "Кўриниш ва қулайлик", "Оформление и комфорт", "Appearance & Comfort"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            s.pick(
                                "OLED tungi rejim, fil suyagi kunduzgi rejim yoki tizim mavzusini tanlang.",
                                "OLED тунги режим, фил суяги кундузги режим ёки тизим мавзусини танланг.",
                                "Выберите тёмную OLED-тему, светлую тему слоновой кости или системную тему.",
                                "Choose OLED Dark, Warm Ivory Light, or System theme."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        listOf(
                            "dark" to s.pick("Tungi (OLED Emerald & Gold)", "Тунги (OLED Emerald & Gold)", "Тёмная (OLED Изумруд и Золото)", "Dark (OLED Emerald & Gold)"),
                            "light" to s.pick("Kunduzgi (Fil suyagi)", "Кундузги (Фил суяги)", "Светлая (Слоновая кость)", "Light (Warm Ivory)"),
                            "system" to s.pick("Tizim boʻyicha", "Тизим бўйича", "Системная", "System default")
                        ).forEach { (mode, lbl) ->
                            val active = state.settings.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) palette.goldSoftBg else palette.glassSurface,
                                border = BorderStroke(1.dp, if (active) palette.goldAccent else palette.luminousBorder),
                                modifier = Modifier.fillMaxWidth().clickable { onSelectTheme(mode) }
                            ) {
                                Text(lbl, color = if (active) palette.goldAccent else palette.textPrimary, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                    else -> {
                        Text(
                            s.pick("Barcha imkoniyatlar tayyor!", "Барча имкониятлар тайёр!", "Всё готово к работе!", "Everything is ready!"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            s.pick(
                                "• Asaka shahri uchun rasmiy namoz vaqtlari va Oʻzbekiston + Jahon shaharlari\n• 114 suralik Madina Mushafi, Hifz/Murojaʼa, Tajvid akademiyasi\n• Fon Qurʼon MP3 pleeri, 7 ta Home Screen vidjeti va 5 ta Quick Settings plitkasi\n• Oflayn ishlash va real vaqt sinxronizatsiyasi",
                                "• Асака шаҳри учун расмий намоз вақтлари ва Ўзбекистон + Жаҳон шаҳарлари\n• 114 суралик Мадина Мусҳафи, Ҳифз/Мурожаъа, Тажвид академияси\n• Фон Қуръон MP3 плеери, 7 та Home Screen виджети ва 5 та Quick Settings плиткаси\n• Офлайн ишлаш ва реал вақт синхронизацияси",
                                "• Официальное расписание намаза для Асаки, городов Узбекистана и мира\n• 114 сур Корана, хифз, таджвид, хадисы и дуа\n• Фоновый MP3-плеер Корана, 7 виджетов и 5 плиток быстрых настроек\n• Полноценная офлайн-работа и синхронизация",
                                "• Official prayer times for Asaka, Uzbekistan & worldwide cities\n• Complete 114-surah Mushaf, Hifz, Tajweed, Hadiths & Duas\n• Background Media3 Qur'an player, 7 Home widgets & 5 Quick Tiles\n• Full offline readiness with real-time cloud sync"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (step > 0) {
                        OutlinedButton(onClick = { step -= 1 }) { Text(s.pick("Orqaga", "Орқага", "Назад", "Back"), color = palette.textPrimary) }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Button(
                        onClick = {
                            if (step < 2) step += 1 else onComplete()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF031814))
                    ) {
                        Text(
                            if (step < 2) s.pick("Keyingi", "Кейинги", "Далее", "Next")
                            else s.pick("Boshlash", "Бошлаш", "Начать", "Get Started"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun V6TopBar(title: String, subtitle: String, onBack: () -> Unit) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.pick("Orqaga", "Орқага", "Назад", "Back"), tint = palette.goldAccent)
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    val palette = LocalAsakaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PlannerToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalAsakaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
