package uz.asakaziyo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.asakaziyo.app.AsakaShareUtils
import uz.asakaziyo.app.data.AsakaEcosystemApiClient
import uz.asakaziyo.app.data.QuizQuestionItem
import uz.asakaziyo.app.i18n.LocalAsakaStrings
import uz.asakaziyo.app.ui.theme.AsakaGlassCard
import uz.asakaziyo.app.ui.theme.LocalAsakaColors
import uz.asakaziyo.app.viewmodel.AsakaAppViewModel
import uz.asakaziyo.app.viewmodel.AsakaUiState

/**
 * ASAKA ZIYO Version 9.0.0 — Full Web-to-Android Native Parity Screens:
 * 1. PremiumSubscriptionV9Screen (`/premium`)
 * 2. AskImamV9Screen (`/ask-imam`)
 * 3. MosqueEventsV9Screen (`/media/events`, `/mosque-events`)
 * 4. QuranQuizV9Screen (`/quran-quiz`)
 */

@Composable
private fun V9TopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onRefresh: (() -> Unit)? = null
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("v9_back_button")) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = s.pick("Orqaga", "Орқага", "Назад", "Back"),
                    tint = palette.goldAccent
                )
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            }
        }
        if (onRefresh != null) {
            IconButton(onClick = onRefresh) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = s.pick("Yangilash", "Янгилаш", "Обновить", "Refresh"),
                    tint = palette.goldAccent
                )
            }
        }
    }
}

@Composable
fun PremiumSubscriptionV9Screen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    val sub = state.subscription
    var selectedPlanId by remember(state.plans) { mutableStateOf(state.plans.firstOrNull()?.id ?: "monthly") }
    var promoCode by remember { mutableStateOf("") }
    var receiptRef by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.refreshSubscriptionsAndEntitlements()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("premium_v9_screen")
    ) {
        V9TopBar(
            title = s.pick("ASAKA ZIYO Premium & Obunalar", "ASAKA ZIYO Premium ва Обуналар", "ASAKA ZIYO Premium и Подписки", "ASAKA ZIYO Premium & Subscriptions"),
            subtitle = s.pick("Yagona Web + Android + Telegram obunasi", "Ягона Web + Android + Telegram обунаси", "Единая подписка Web + Android + Telegram", "Unified Web + Android + Telegram plan"),
            onBack = onBack,
            onRefresh = { vm.refreshSubscriptionsAndEntitlements() }
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsakaGlassCard(
                    elevated = true,
                    borderColor = if (sub?.isPremium == true) palette.emeraldAccent else palette.goldAccent
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (sub?.isPremium == true) Icons.Rounded.Verified else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (sub?.isPremium == true) palette.emeraldAccent else palette.goldAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (sub?.isPremium == true)
                                    s.pick("Premium Faol (${sub.daysRemaining} kun qoldi)", "Premium Фаол (${sub.daysRemaining} кун қолди)", "Premium активен (осталось ${sub.daysRemaining} дн.)", "Premium Active (${sub.daysRemaining} days left)")
                                else
                                    s.pick("Joriy tarif: Bepul (Free)", "Жорий тариф: Бепул (Free)", "Текущий тариф: Бесплатный (Free)", "Current Plan: Free"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (sub?.isPremium == true) palette.emeraldAccent else palette.goldAccent
                            )
                        }
                        Text(
                            text = s.pick(
                                "Barcha asosiy ibodat xizmatlari (Qurʼon, Namoz, Qibla, Hadis, Zikr, Duolar) doimo bepul. Premium — kengaytirilgan AI Ustoz, cheksiz oflayn MP3 va ekotizim imkoniyatlarini ochadi.",
                                "Барча асосий ибодат хизматлари (Қуръон, Намоз, Қибла, Ҳадис, Зикр, Дуолар) доимо бепул. Premium — кенгайтирилган AI Устоз ва чексиз офлайн MP3 имкониятларини очади.",
                                "Базовые сервисы (Коран, Намаз, Кибла, Хадисы, Зикр) всегда бесплатны. Premium открывает расширенный AI Устаз и безлимитные офлайн-загрузки.",
                                "Core worship modules (Qur'an, Prayer, Qibla, Hadith, Dhikr, Duas) are always free. Premium unlocks expanded AI Ustoz & unlimited offline audio."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            if (state.plans.isNotEmpty()) {
                item {
                    Text(
                        s.pick("Obuna tariflari", "Обуна тарифлари", "Тарифные планы", "Subscription Plans"),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldAccent
                    )
                }
                items(state.plans, key = { it.id }) { plan ->
                    val active = selectedPlanId == plan.id
                    AsakaGlassCard(
                        cornerRadius = 18.dp,
                        borderColor = if (active) palette.goldAccent else null,
                        onClick = { selectedPlanId = plan.id }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(plan.nameUz, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                if (plan.descriptionUz.isNotBlank()) {
                                    Text(plan.descriptionUz, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                Text(
                                    "${plan.durationDays} ${s.pick("kun", "кун", "дней", "days")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.emeraldAccent
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${plan.priceUzs} UZS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (plan.badgeUz.isNotBlank()) {
                                    Text(plan.badgeUz, style = MaterialTheme.typography.labelMedium, color = palette.emeraldAccent)
                                }
                            }
                        }
                    }
                }
            }

            item {
                AsakaGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            s.pick("Obunani faollashtirish / Promokod", "Обунани фаоллаштириш / Промокод", "Активация подписки / Промокод", "Activate Subscription / Promo Code"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.goldAccent
                        )
                        if (state.cardConfig.cardNumber.isNotBlank()) {
                            Text(
                                "${state.cardConfig.bankName}: ${state.cardConfig.cardNumber} (${state.cardConfig.cardholderName})",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary
                            )
                            if (state.cardConfig.instructionsUz.isNotBlank()) {
                                Text(state.cardConfig.instructionsUz, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            }
                        }
                        OutlinedTextField(
                            value = promoCode,
                            onValueChange = { promoCode = it },
                            label = { Text(s.pick("Promokod (ixtiyoriy)", "Промокод (ихтиёрий)", "Промокод (необязательно)", "Promo code (optional)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = receiptRef,
                            onValueChange = { receiptRef = it },
                            label = { Text(s.pick("Toʻlov cheki / izoh", "Тўлов чеки / изоҳ", "Номер чека / комментарий", "Payment receipt / note")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                vm.submitCardOrder(selectedPlanId, receiptRef.trim(), promoCode.trim())
                                receiptRef = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF030706)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("premium_submit_order_button")
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                s.pick("Buyurtma yuborish", "Буюртма юбориш", "Отправить заявку", "Submit Order"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (state.entitlements.isNotEmpty()) {
                item {
                    Text(
                        s.pick("Imkoniyatlar va limitlar (${state.entitlements.size})", "Имкониятлар ва лимитлар (${state.entitlements.size})", "Права доступа и лимиты (${state.entitlements.size})", "Feature Entitlements (${state.entitlements.size})"),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldAccent
                    )
                }
                items(state.entitlements, key = { it.key }) { ent ->
                    AsakaGlassCard(cornerRadius = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ent.titleUz.ifBlank { ent.key }, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                if (ent.descriptionUz.isNotBlank()) {
                                    Text(ent.descriptionUz, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (ent.allowed) palette.emeraldSoftBg else palette.goldSoftBg
                            ) {
                                Text(
                                    text = if (ent.access == "premium") "PREMIUM" else "FREE",
                                    color = if (ent.allowed) palette.emeraldAccent else palette.goldAccent,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AskImamV9Screen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    val context = LocalContext.current
    var questionInput by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") } // all | answered | pending

    val filteredInquiries = remember(state.centralDb.imamInquiries, filter) {
        when (filter) {
            "answered" -> state.centralDb.imamInquiries.filter { it.answer.isNotBlank() }
            "pending" -> state.centralDb.imamInquiries.filter { it.answer.isBlank() }
            else -> state.centralDb.imamInquiries
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ask_imam_v9_screen")
    ) {
        V9TopBar(
            title = s.pick("Imomdan Soʻrang", "Имомдан Сўранг", "Спросить Имама", "Ask the Imam"),
            subtitle = s.pick("Sharʼiy savol-javob va rasmiy fatvo arxivi", "Шаръий савол-жавоб ва расмий архив", "Шариатские вопросы и официальные ответы", "Islamic Q&A and verified scholar archive"),
            onBack = onBack,
            onRefresh = { vm.checkManifestAndRefresh(force = true) }
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsakaGlassCard(elevated = true, borderColor = palette.goldAccent) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, tint = palette.goldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                s.pick("Yangi savol yoʻllash", "Янги савол йўллаш", "Задать новый вопрос", "Submit a New Question"),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldAccent
                            )
                        }
                        OutlinedTextField(
                            value = questionInput,
                            onValueChange = { questionInput = it },
                            placeholder = {
                                Text(
                                    s.pick(
                                        "Namoz, roʻza, zakot yoki kundalik sharʼiy savolingizni yozing...",
                                        "Намоз, рўза, закот ёки кундалик шаръий саволингизни ёзинг...",
                                        "Напишите ваш вопрос о намазе, посте или фикхе...",
                                        "Write your question on prayer, fasting, or Islamic jurisprudence..."
                                    )
                                )
                            },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ask_imam_input")
                        )
                        Button(
                            onClick = {
                                if (questionInput.isNotBlank()) {
                                    vm.submitImamInquiry(questionInput.trim())
                                    questionInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF030706)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ask_imam_submit_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.pick("Imomga yuborish", "Имомга юбориш", "Отправить имаму", "Send to Imam"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tabs = listOf(
                        "all" to s.pick("Barchasi", "Барчаси", "Все", "All"),
                        "answered" to s.pick("Javob berilgan", "Жавоб берилган", "С ответом", "Answered"),
                        "pending" to s.pick("Kutilmoqda", "Кутилмоқда", "В ожидании", "Pending")
                    )
                    items(tabs) { (key, label) ->
                        val active = filter == key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) palette.goldSoftBg else palette.glassSurface,
                            border = BorderStroke(1.dp, if (active) palette.goldAccent else palette.luminousBorder),
                            modifier = Modifier.clickable { filter = key }
                        ) {
                            Text(
                                label,
                                color = if (active) palette.goldAccent else palette.textSecondary,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            if (filteredInquiries.isEmpty()) {
                item {
                    AsakaGlassCard {
                        Text(
                            s.pick(
                                "Hozircha bu boʻlimda savollar topilmadi. Yuqoridagi shakl orqali birinchi savolingizni yuborishingiz mumkin.",
                                "Ҳозирча бу бўлимда саволлар топилмади. Юқоридаги шакл орқали саволингизни юборишингиз мумкин.",
                                "В этой категории пока нет вопросов. Вы можете отправить свой вопрос выше.",
                                "No questions in this category yet. Submit your question using the form above."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                items(filteredInquiries, key = { it.id }) { inq ->
                    AsakaGlassCard(cornerRadius = 18.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${s.pick("Savol", "Савол", "Вопрос", "Question")} · ${inq.authorName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.goldAccent
                                )
                                IconButton(onClick = {
                                    AsakaShareUtils.shareText(
                                        context,
                                        "ASAKA ZIYO — Imomdan Soʻrang",
                                        "Savol: ${inq.question}\n\nJavob: ${inq.answer.ifBlank { "Kutilmoqda" }}",
                                        "ask_imam"
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = s.pick("Ulashish", "Улашиш", "Поделиться", "Share"), tint = palette.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(inq.question, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            if (inq.answer.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.emeraldSoftBg
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(s.pick("Imom javobi:", "Имом жавоби:", "Ответ имама:", "Imam's Answer:"), style = MaterialTheme.typography.labelMedium, color = palette.emeraldAccent)
                                        Text(inq.answer, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                                    }
                                }
                            } else {
                                Text(
                                    s.pick("Holat: Imom-xatib javobi kutilmoqda", "Ҳолат: Имом-хатиб жавоби кутилмоқда", "Статус: Ожидает ответа имама", "Status: Awaiting Imam response"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MosqueEventsV9Screen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    val context = LocalContext.current
    val rsvpIds = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mosque_events_v9_screen")
    ) {
        V9TopBar(
            title = s.pick("Masjid Tadbirlari & Majlislar", "Масжид Тадбирлари ва Мажлислар", "События и Мероприятия Мечети", "Mosque Events & Gatherings"),
            subtitle = s.pick("Juma xutbalari, ilmiy suhbatlar va xayriya tadbirlari", "Жума хутбалари ва илмий суҳбатлар", "Пятничные хутбы, лекции и собрания", "Friday sermons, talks & community events"),
            onBack = onBack,
            onRefresh = { vm.checkManifestAndRefresh(force = true) }
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val events = state.centralDb.mosqueEvents
            if (events.isEmpty()) {
                item {
                    AsakaGlassCard(elevated = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = palette.goldAccent)
                            Text(
                                s.pick("Yaqin masjid tadbirlari", "Яқин масжид тадбирлари", "Ближайшие мероприятия мечети", "Upcoming Mosque Events"),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                s.pick(
                                    "Hozircha yangi tadbirlar yuklanmoqda yoki rejalashtirilmagan. Admin yangi tadbir qoʻshishi bilan shu yerda koʻrinadi.",
                                    "Ҳозирча янги тадбирлар режалаштирилмаган. Админ янги тадбир қўшиши билан шу ерда кўринади.",
                                    "Пока нет запланированных событий. Как только администратор добавит мероприятие, оно появится здесь.",
                                    "No scheduled events yet. Events published by the mosque admin sync here automatically."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(events, key = { it.id }) { ev ->
                    val joined = ev.id in rsvpIds
                    AsakaGlassCard(cornerRadius = 18.dp, borderColor = if (joined) palette.emeraldAccent else null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(ev.title, style = MaterialTheme.typography.titleMedium, color = palette.goldAccent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.emeraldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "${ev.mosqueName} · ${ev.date} ${ev.time}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.emeraldAccent
                                )
                            }
                            if (ev.description.isNotBlank()) {
                                Text(ev.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        if (joined) {
                                            rsvpIds.remove(ev.id)
                                        } else {
                                            rsvpIds.add(ev.id)
                                            vm.registerMosqueEvent(ev.id)
                                        }
                                    }
                                ) {
                                    Icon(
                                        if (joined) Icons.Rounded.CheckCircle else Icons.Rounded.EventAvailable,
                                        contentDescription = null,
                                        tint = if (joined) palette.emeraldAccent else palette.goldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (joined) s.pick("Qatnashaman ✓", "Қатнашаман ✓", "Я пойду ✓", "Attending ✓")
                                        else s.pick("Qatnashish", "Қатнашиш", "Участвовать", "RSVP"),
                                        color = if (joined) palette.emeraldAccent else palette.goldAccent
                                    )
                                }
                                OutlinedButton(onClick = {
                                    AsakaShareUtils.shareText(
                                        context,
                                        ev.title,
                                        "${ev.title}\n${ev.mosqueName} — ${ev.date} ${ev.time}\n${ev.description}",
                                        "mosque_events"
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.pick("Ulashish", "Улашиш", "Поделиться", "Share"), color = palette.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranQuizV9Screen(
    state: AsakaUiState,
    vm: AsakaAppViewModel,
    onBack: () -> Unit
) {
    val palette = LocalAsakaColors.current
    val s = LocalAsakaStrings.current
    var dailySelected by remember { mutableIntStateOf(-1) }
    var practiceIdx by remember { mutableIntStateOf(0) }
    var practiceSelected by remember { mutableIntStateOf(-1) }
    var practiceScore by remember { mutableIntStateOf(0) }
    var archiveDates by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedArchiveDate by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        archiveDates = AsakaEcosystemApiClient.fetchQuranQuizArchiveDates()
    }

    val offlineBank = remember {
        listOf(
            QuizQuestionItem(
                id = "qq_1",
                question = "«Alhamdu lillahi Robbil ʼalamiyn» oyati qaysi surada keladi?",
                options = listOf("Al-Fotiha (1-sura)", "Al-Baqara (2-sura)", "Al-Ixlos (112-sura)", "Yosin (36-sura)"),
                correctIndex = 0,
                explanation = "Al-Fotiha surasi 2-oyat — Qurʼoni Karimning ochuvchi surasi."
            ),
            QuizQuestionItem(
                id = "qq_2",
                question = "Qurʼoni Karimning qalbi deb taʼriflangan sura qaysi?",
                options = listOf("Ar-Rahmon", "Yosin", "Al-Mulk", "Al-Kahf"),
                correctIndex = 1,
                explanation = "Hadisi sharifda Yosin surasi Qurʼonning qalbi ekani zikr qilingan."
            ),
            QuizQuestionItem(
                id = "qq_3",
                question = "Oyatal Kursiy qaysi suraning nechanchi oyatidir?",
                options = listOf("Oli Imron, 18-oyat", "Baqara, 255-oyat", "Baqara, 286-oyat", "Nur, 35-oyat"),
                correctIndex = 1,
                explanation = "Oyatal Kursiy — Baqara surasining 255-oyatidir."
            ),
            QuizQuestionItem(
                id = "qq_4",
                question = "Qurʼonda nechta juz va nechta sura mavjud?",
                options = listOf("20 juz, 110 sura", "30 juz, 114 sura", "30 juz, 120 sura", "40 juz, 114 sura"),
                correctIndex = 1,
                explanation = "Qurʼoni Karim 30 juz va 114 suradan iborat."
            )
        )
    }
    val bank = state.centralDb.quizQuestions.ifEmpty { offlineBank }
    val currentQ = bank[practiceIdx % bank.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_quiz_v9_screen")
    ) {
        V9TopBar(
            title = s.pick("Kunlik Qurʼon Viktorinasi", "Кунлик Қуръон Викторинаси", "Ежедневная Викторина Корана", "Daily Qur'an Quiz"),
            subtitle = s.pick("Kunlik savollar · Arxiv · Natijalar · Oflayn mashq", "Кунлик саволлар · Архив · Офлайн машқ", "Ежедневные вопросы · Архив · Практика", "Daily challenge · Archive · Offline practice"),
            onBack = onBack,
            onRefresh = { vm.checkManifestAndRefresh(force = true) }
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (archiveDates.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(archiveDates.take(7)) { dIso ->
                            val isSelected = selectedArchiveDate == dIso
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) palette.goldSoftBg else palette.glassSurface,
                                border = BorderStroke(1.dp, if (isSelected) palette.goldAccent else palette.luminousBorder),
                                modifier = Modifier.clickable {
                                    selectedArchiveDate = dIso
                                    dailySelected = -1
                                    vm.loadDailyQuranQuizForDate(dIso)
                                }
                            ) {
                                Text(
                                    text = dIso,
                                    color = if (isSelected) palette.goldAccent else palette.textSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
            state.dailyQuranQuiz?.let { dq ->
                item {
                    AsakaGlassCard(elevated = true, borderColor = palette.goldAccent) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.goldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "${s.pick("BUGUNGI RASMIY SAVOL", "БУГУНГИ РАСМИЙ САВОЛ", "ОФИЦИАЛЬНЫЙ ВОПРОС ДНЯ", "TODAY'S OFFICIAL CHALLENGE")} · ${dq.dateIso}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.goldAccent
                                )
                            }
                            if (dq.surahRef.isNotBlank()) {
                                Text(dq.surahRef, style = MaterialTheme.typography.labelMedium, color = palette.emeraldAccent)
                            }
                            Text(dq.question, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            dq.options.forEachIndexed { idx, opt ->
                                val picked = dailySelected == idx
                                val isRight = dailySelected != -1 && idx == dq.correctIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isRight -> palette.emeraldSoftBg
                                        picked -> palette.danger.copy(alpha = 0.2f)
                                        else -> palette.glassSurface
                                    },
                                    border = BorderStroke(1.dp, if (isRight) palette.emeraldAccent else palette.luminousBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = dailySelected == -1) {
                                            dailySelected = idx
                                            vm.submitDailyQuranQuizAttempt(dq.id, idx, idx == dq.correctIndex)
                                        }
                                ) {
                                    Text(opt, color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                }
                            }
                            if (dailySelected != -1 && dq.explanation.isNotBlank()) {
                                Text(dq.explanation, style = MaterialTheme.typography.bodySmall, color = palette.emeraldAccent)
                            }
                        }
                    }
                }
            }

            item {
                AsakaGlassCard(cornerRadius = 20.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = palette.goldAccent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "${s.pick("Mashq savoli", "Машқ саволи", "Вопрос", "Question")} ${(practiceIdx % bank.size) + 1} / ${bank.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.goldAccent
                                )
                            }
                            Text(
                                "${s.pick("Ball", "Балл", "Очки", "Score")}: $practiceScore",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.emeraldAccent
                            )
                        }
                        Text(currentQ.question, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        currentQ.options.forEachIndexed { idx, opt ->
                            val chosen = practiceSelected == idx
                            val right = practiceSelected != -1 && idx == currentQ.correctIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    right -> palette.emeraldSoftBg
                                    chosen -> palette.danger.copy(alpha = 0.2f)
                                    else -> palette.glassSurface
                                },
                                border = BorderStroke(1.dp, if (right) palette.emeraldAccent else palette.luminousBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = practiceSelected == -1) {
                                        practiceSelected = idx
                                        if (idx == currentQ.correctIndex) practiceScore++
                                    }
                            ) {
                                Text(opt, color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }
                        if (practiceSelected != -1) {
                            if (currentQ.explanation.isNotBlank()) {
                                Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    practiceSelected = -1
                                    practiceIdx = (practiceIdx + 1) % bank.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF030706))
                            ) {
                                Text(s.pick("Keyingi savol →", "Кейинги савол →", "Следующий вопрос →", "Next Question →"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
