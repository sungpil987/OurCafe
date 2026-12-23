package com.ourcafe.planner

import android.os.Bundle
import android.content.Intent
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import org.json.JSONArray

import java.time.LocalDate
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
private val roadmap = listOf(
    "창업 예산 정하기", "카페 콘셉트 정하기", "고객층 정의하기", "경쟁 카페 조사",
    "상권 분석하기", "손익분기점 계산", "매물 후보 비교", "임대차 계약 검토",
    "브랜드 이름과 로고", "인테리어 견적 비교", "커피 장비 선정",
    "메뉴와 원가표", "인허가 준비", "가오픈 테스트", "정식 오픈"
)
private data class Tile(val icon: ImageVector, val title: String, val subtitle: String, val destination: String)
private fun category13(destination: String): String = when (destination) {
    "roadmap", "startupcost", "contract", "scorer", "decisions", "launch", "branding" -> "창업 준비"
    "ledger", "expenses", "moneydashboard", "profit", "menuprofit", "labor", "seats", "ingredientprices", "recipecost" -> "돈·수익"
    "baking", "menus", "recipes", "inventory", "vendors" -> "메뉴·운영"
    "interior", "designstudio", "properties", "locationstudio", "competitors", "quotes" -> "공간·상권"
    else -> "기록·홍보"
}
private val categories13 = listOf("전체", "즐겨찾기", "창업 준비", "돈·수익", "메뉴·운영", "공간·상권", "기록·홍보")
private val tiles = listOf(
    Tile(Icons.Outlined.Cake, "베이킹 레시피", "디저트·재료 계량·단계별 만들기", "baking"),
    Tile(Icons.Outlined.Calculate, "손익 시뮬레이터", "매출·비용·손익분기점", "profit"),
    Tile(Icons.Outlined.ReceiptLong, "지출 내역", "실제 지출 입력·수정", "ledger"),
    Tile(Icons.Outlined.Build, "추가 도구", "창업 실무 도구 모음", "extras"),
    Tile(Icons.Outlined.Settings, "설정과 백업", "화면 테마·개인 기록 복원", "settings"),
    Tile(Icons.Outlined.Assignment, "창업 로드맵", "실전 팁·체크리스트·계약 주의", "roadmap"),
    Tile(Icons.Outlined.AccountBalanceWallet, "예산 관리", "목표 예산·예상 비용·잔액", "expenses"),
    Tile(Icons.Outlined.ShowChart, "월 손익 계획", "창업 예산·월 고정비·손익분기점", "moneydashboard"),
    Tile(Icons.Outlined.Description, "기획 메모", "아이디어·회의록", "notes"),
    Tile(Icons.Outlined.Image, "인테리어 보드", "사진·디자인·레퍼런스", "interior"),
    Tile(Icons.Outlined.Palette, "공간 디자인", "무드보드·배치 계획·투표·구매", "designstudio"),
    Tile(Icons.Outlined.Place, "상권·매물", "후보지 비교·임대정보", "properties"),
    Tile(Icons.Outlined.Map, "입지 분석", "매물 비교·방문 체크리스트·지도", "locationstudio"),
    Tile(Icons.Outlined.LocalCafe, "메뉴 연구소", "레시피·원가·시식", "menus"),
    Tile(Icons.Outlined.Calculate, "창업 견적표", "12개 비용 항목 총합", "startupcost"),
    Tile(Icons.Outlined.FactCheck, "계약 점검", "계약 전 12가지 확인", "contract"),
    Tile(Icons.Outlined.StarRate, "매물 점수", "100점 상권 평가", "scorer"),
    Tile(Icons.Outlined.EditNote, "우리의 결정", "선택지·결정 이유 기록", "decisions"),
    Tile(Icons.Outlined.Storefront, "경쟁 카페 조사", "방문·가격·차별점 기록", "competitors"),
    Tile(Icons.Outlined.RequestQuote, "장비·공사 견적", "업체별 가격·AS 비교", "quotes"),
    Tile(Icons.Outlined.PriceCheck, "메뉴별 이익", "포장·수수료·폐기 반영", "menuprofit"),
    Tile(Icons.Outlined.EventAvailable, "오픈 준비", "15개 실무 체크리스트", "launch"),
    Tile(Icons.Outlined.Inventory2, "원재료 재고", "재고 부족·발주 확인", "inventory"),
    Tile(Icons.Outlined.LocalShipping, "거래처 관리", "납품·연락처·발주 조건", "vendors"),
    Tile(Icons.Outlined.Groups, "인건비 계산", "시급·인원·근무일", "labor"),
    Tile(Icons.Outlined.TableRestaurant, "좌석 매출", "회전율·이용률 시뮬레이션", "seats"),
    Tile(Icons.Outlined.MenuBook, "표준 레시피", "재료 계량·제조 순서", "recipes"),
    Tile(Icons.Outlined.Palette, "브랜드 콘셉트", "상호·슬로건·차별점", "branding"),
    Tile(Icons.Outlined.Campaign, "오픈 마케팅", "홍보 준비·아이디어", "marketing"),
    Tile(Icons.Outlined.Scale, "원재료 단가표", "구매량·가격·단위당 원가", "ingredientprices"),
    Tile(Icons.Outlined.AutoGraph, "레시피 자동 원가", "재료 사용량으로 이익 계산", "recipecost")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("ourcafe_local", MODE_PRIVATE)
        fun readList(key: String): List<String> = try {
            val arr = JSONArray(prefs.getString(key, "[]"))
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) { emptyList() }
        setContent {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            var tileQuery13 by rememberSaveable { mutableStateOf("") }
            var tileCategory13 by rememberSaveable { mutableStateOf("전체") }
            var favorites13 by remember { mutableStateOf(readList("favorite_tiles_13").toSet()) }
            var page by rememberSaveable { mutableStateOf<String?>(null) }
            var notes by remember { mutableStateOf(readList("notes")) }
            var tasks by remember { mutableStateOf(readList("tasks")) }
            var completed by remember { mutableStateOf(readList("completed").toSet()) }
            var guideCompleted by remember { mutableStateOf(readList("guide_completed").toSet()) }
            var expenses by remember { mutableStateOf(readList("expenses")) }
            var schedule by remember { mutableStateOf(readList("schedule")) }
            var taskDone by remember { mutableStateOf(readList("task_done").toSet()) }
            var restoreDraft by remember { mutableStateOf("") }
            var restoreMessage by remember { mutableStateOf("") }
            var restoreConfirm by remember { mutableStateOf(false) }
            fun save(key: String, values: Collection<String>) {
                prefs.edit().putString(key, JSONArray(values.toList()).toString()).apply()
            }
            var themePreference by remember { mutableStateOf(prefs.getString("theme_mode_15", "system") ?: "system") }
            val dark = when (themePreference) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val palette = if (dark) darkColorScheme(
                surfaceContainerHighest = Color(0xFF293A31),
                onSecondaryContainer = Color(0xFFE0F4E7),
                secondaryContainer = Color(0xFF324A40),
                surfaceContainer = Color(0xFF26362E),
                onPrimaryContainer = Color(0xFFD7EEE4),
                primaryContainer = Color(0xFF234F43),
                primary = Color(0xFFA5C9AC),
                onPrimary = Color(0xFF193424),
                background = Color(0xFF151C18),
                onBackground = Color(0xFFF1F3ED),
                surface = Color(0xFF222D26),
                onSurface = Color(0xFFF1F3ED),
                surfaceVariant = Color(0xFF344239),
                onSurfaceVariant = Color(0xFFCED9CF),
                outline = Color(0xFF819588)
            ) else lightColorScheme(
                surfaceContainerHighest = Color(0xFFFFFFFF),
                onSecondaryContainer = Color(0xFF123F33),
                secondaryContainer = Color(0xFFDBECE2),
                surfaceContainer = Color(0xFFFFFFFF),
                onPrimaryContainer = Color(0xFF123F33),
                primaryContainer = Color(0xFFD7EEE4),
                primary = Color(0xFF155847),
                background = Color(0xFFF5F6F2),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF222922),
                surfaceVariant = Color(0xFFE5EDE1)
            )
            val forest = palette.primary
            val cream = palette.background
            val muted = if (dark) Color(0xFFB6C5B9) else Color(0xFF52645D)
            var openingDate by remember { mutableStateOf(prefs.getString("opening_date_11", "") ?: "") }

            var editor by rememberSaveable { mutableStateOf<String?>(null) }
            var index by rememberSaveable { mutableIntStateOf(-1) }
            var datePicker by rememberSaveable { mutableStateOf(false) }
            var calendarDay by rememberSaveable { mutableStateOf("") }
            var previous by rememberSaveable { mutableStateOf<String?>(null) }
            val tabs = listOf("홈", "할 일", "기획", "일정", "우리")
            val icons = listOf(Icons.Outlined.Home, Icons.Outlined.CheckCircle, Icons.Outlined.GridView, Icons.Outlined.Event, Icons.Outlined.People)
            val scrolls = List(5) { rememberScrollState() }
            val destination = page ?: listOf("home", "tasks", "tools", "schedule", "shared")[tab]
            fun go(i: Int) {
                previous = null
                page = null
                tab = i
                if (i == 3) calendarDay = ""
            }
            fun open(id: String) {
                previous = page
                page = id
            }
            fun back() {
                if (page != null) { page = previous; previous = null } else go(0)
            }
            fun check(value: String) {
                taskDone = if (value in taskDone) taskDone - value else taskDone + value
                save("task_done", taskDone)
            }
            fun edit(kind: String, position: Int = -1) {
                index = position
                editor = kind
            }
            BackHandler(enabled = page != null || tab != 0) { back() }
            MaterialTheme(colorScheme = palette) {
                if (datePicker) {
                    OpeningPicker(openingDate, { datePicker = false }) {
                        openingDate = it
                        prefs.edit().putString("opening_date_11", it).apply()
                        datePicker = false
                    }
                }
                editor?.let { kind ->
                    val records = when (kind) { "tasks" -> tasks; "notes" -> notes; else -> expenses }
                    RecordDialog(kind, records, index, { editor = null }) { value ->
                        val old = records.getOrNull(index)
                        val updated = records.toMutableList()
                        if (value == null) updated.removeAt(index)
                        else if (old == null) updated.add(value) else updated[index] = value
                        if (kind == "tasks") {
                            if (old != null && old in taskDone) {
                                if (old !in updated) taskDone = taskDone - old
                                if (value != null) taskDone = taskDone + value
                            } else if (value != null) taskDone = taskDone - value
                            save("task_done", taskDone)
                            tasks = updated
                        } else if (kind == "notes") notes = updated else expenses = updated
                        save(kind, updated)
                        editor = null
                    }
                }
                Scaffold(containerColor = cream, bottomBar = {
                    NavigationBar(containerColor = palette.surface, tonalElevation = 0.dp) {
                        tabs.forEachIndexed { i, name ->
                            NavigationBarItem(selected = tab == i, onClick = { go(i) },
                                icon = { Icon(icons[i], null) }, label = { Text(name) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = palette.primaryContainer,
                                    selectedIconColor = palette.onPrimaryContainer, selectedTextColor = forest))
                        }
                    }
                }) { padding ->
                    val detailScroll = key(destination) { rememberScrollState() }
                    val scroll = if (page == null) scrolls[tab] else detailScroll
                    Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(scroll)
                        .padding(horizontal = 18.dp, vertical = 18.dp)) {
                        if (destination != "home" && destination != "baking") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (page != null) IconButton(onClick = { back() }) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "뒤로")
                                }
                                Text(tiles.find { it.destination == destination }?.title ?:
                                    listOf("", "할 일", "기획 도구", "일정", "공동 공간")[tab],
                                    Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                if (destination == "shared") IconButton(onClick = { open("settings") }) {
                                    Icon(Icons.Outlined.Settings, "설정과 백업")
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                        when (destination) {
                            "home" -> {
                                val finance = getSharedPreferences("ourcafe_06", MODE_PRIVATE)
                                val calendar = getSharedPreferences("ourcafe_calendar_14", MODE_PRIVATE)
                                HomePlan(openingDate, completed, tasks, taskDone, notes, favorites13,
                                    finance.getString("budget_target", "")?.toLongOrNull() ?: 0L,
                                    rowsOf(finance.getString("budget_rows", null)).sumOf { it.optLong("amount") },
                                    expenses.sumOf { it.substringBefore("|").toLongOrNull() ?: 0L },
                                    rowsOf(calendar.getString("events_14", null)),
                                    { datePicker = true }, { open(it) }, { go(it) }, { check(it) },
                                    { edit(it) }, { go(3); calendarDay = it })
                            }
                            "tools" -> ToolBox(tileQuery13, { tileQuery13 = it }, tileCategory13,
                                { tileCategory13 = it }, favorites13, { open(it) }) { id ->
                                favorites13 = if (id in favorites13) favorites13 - id else favorites13 + id
                                save("favorite_tiles_13", favorites13)
                            }
                            "baking" -> BakingBook(scroll) { back() }
                            "extras" -> CafeTools07()
                            "tasks", "notes", "ledger" -> RecordList(destination,
                                when (destination) { "tasks" -> tasks; "notes" -> notes; else -> expenses },
                                taskDone, { check(it) }, { edit(if (destination == "ledger") "expenses" else destination, it) })
                            "roadmap" -> {
                                Section("오픈까지 15단계", "${completed.count { it in roadmap }} / 15")
                                roadmap.forEach { stage ->
                                    TaskLine(stage, stage in completed) {
                                        completed = if (stage in completed) completed - stage else completed + stage
                                        save("completed", completed)
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                                CafeGuide08(onOpen = { open(it) }, completed = guideCompleted, onComplete = { title, checked ->
                                    guideCompleted = if (checked) guideCompleted + title else guideCompleted - title
                                    save("guide_completed", guideCompleted)
                                })
                            }
                            "moneydashboard" -> MoneyDashboard13()
                            "profit" -> CafeProfit08()
                            "startupcost" -> StartupCost09()
                            "contract" -> ContractChecklist09()
                            "scorer" -> PropertyScorer09()
                            "decisions" -> DecisionJournal09()
                            "competitors" -> CompetitorResearch10()
                            "quotes" -> VendorQuotes10()
                            "menuprofit" -> MenuProfit10()
                            "launch" -> LaunchReady10()
                            "inventory" -> Inventory11()
                            "vendors" -> Vendors11()
                            "labor" -> Labor11()
                            "seats" -> Seats11()
                            "recipes" -> Recipes11()
                            "designstudio" -> DesignStudio16()
                            "branding" -> Branding11()
                            "marketing" -> Marketing11()
                            "ingredientprices" -> IngredientPrices12()
                            "recipecost" -> RecipeCost12()
                            "shared" -> {
                                GoogleLoginPanel()
                                Spacer(Modifier.height(14.dp))
                                SharedCafePanel()
                                Spacer(Modifier.height(12.dp))
                                Text("공유 데이터는 위 공동 공간에서 관리됩니다. 다른 화면의 기록은 현재 이 휴대폰에 저장돼요.", style = MaterialTheme.typography.bodySmall, color = muted)
                            }
                            "settings" -> {
                                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.Palette, contentDescription = null, tint = forest)
                                            Spacer(Modifier.width(10.dp))
                                            Text("화면 테마", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text("원하는 화면 모드를 선택하세요. 다음 실행에도 유지됩니다.", color = muted, style = MaterialTheme.typography.bodySmall)
                                        listOf(
                                            "system" to "휴대폰 설정 따라가기",
                                            "light" to "라이트 모드",
                                            "dark" to "다크 모드"
                                        ).forEach { (value, label) ->
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
                                                themePreference = value
                                                prefs.edit().putString("theme_mode_15", value).apply()
                                            }) {
                                                RadioButton(selected = themePreference == value, onClick = {
                                                    themePreference = value
                                                    prefs.edit().putString("theme_mode_15", value).apply()
                                                })
                                                Text(label)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("개인 기록 백업", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("이 휴대폰에 저장된 설정과 기록을 JSON 텍스트로 내보냅니다. 개인 정보가 포함될 수 있으니 안전한 곳에만 보관하세요.",
                                            style = MaterialTheme.typography.bodySmall)
                                        OutlinedButton(onClick = {
                                            val backup = JSONObject()
                                            prefs.all.forEach { (key, value) ->
                                                when (value) {
                                                    is String -> backup.put(key, value)
                                                    is Boolean -> backup.put(key, value)
                                                    is Int -> backup.put(key, value)
                                                    is Long -> backup.put(key, value)
                                                    is Float -> backup.put(key, value.toDouble())
                                                }
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "SS CAFE PLAN 개인 기록 백업")
                                                putExtra(Intent.EXTRA_TEXT, backup.toString(2))
                                            }
                                            startActivity(Intent.createChooser(intent, "백업 저장 또는 공유"))
                                        }) { Text("개인 기록 백업 내보내기") }
                                        Text("공동 공간의 Firebase 기록은 이 백업에 포함되지 않습니다. 아래 복원은 기본 개인 기록과 설정만 지원합니다.",
                                            style = MaterialTheme.typography.bodySmall, color = muted)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("개인 기록 복원", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("이 앱에서 내보낸 JSON 백업을 붙여 넣으세요. 현재 데이터는 복원 전에 별도로 백업하세요. 공동 공간 데이터는 변경되지 않습니다.", style = MaterialTheme.typography.bodySmall)
                                        OutlinedTextField(value = restoreDraft, onValueChange = { restoreDraft = it },
                                            label = { Text("JSON 백업 붙여넣기") }, modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 5)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = restoreConfirm, onCheckedChange = { restoreConfirm = it })
                                            Text("현재 개인 기록을 백업 데이터로 덮어쓰는 데 동의합니다.", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Button(enabled = restoreConfirm && restoreDraft.isNotBlank(), onClick = {
                                            try {
                                                val obj = JSONObject(restoreDraft)
                                                val allowed = setOf("baking21","notes","tasks","completed","guide_completed","expenses","interior","properties","menus","schedule","task_done","favorite_tiles_13","opening_date_11","theme_mode_15")
                                                val editor = prefs.edit()
                                                val keys = obj.keys()
                                                var count = 0
                                                while (keys.hasNext()) {
                                                    val key = keys.next()
                                                    if (key !in allowed) continue
                                                    val value = obj.get(key)
                                                    when (value) {
                                                        is String -> editor.putString(key, value)
                                                        is Boolean -> editor.putBoolean(key, value)
                                                        is Int -> editor.putInt(key, value)
                                                        is Long -> editor.putLong(key, value)
                                                        is Double -> editor.putFloat(key, value.toFloat())
                                                        else -> continue
                                                    }
                                                    count++
                                                }
                                                if (count == 0) throw IllegalArgumentException("복원 가능한 기록이 없습니다.")
                                                if (!editor.commit()) throw IllegalStateException("저장에 실패했습니다.")
                                                restoreMessage = "${count}개 항목 복원 완료. 앱을 다시 실행하면 적용됩니다."
                                                restoreDraft = ""; restoreConfirm = false
                                            } catch (ex: Exception) {
                                                restoreMessage = "복원 실패: ${ex.localizedMessage}"
                                            }
                                        }) { Text("개인 기록 복원") }
                                        if (restoreMessage.isNotBlank()) Text(restoreMessage, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            "interior" -> InteriorBoard06()
                            "expenses" -> {
                                OutlinedButton(onClick = { open("ledger") }, modifier = Modifier.fillMaxWidth()) {
                                    Text("실제 지출 입력 및 내역 보기")
                                }
                                Spacer(Modifier.height(12.dp))
                                BudgetCalculator06(expenses)
                            }
                            "menus" -> MenuLab06()
                            "locationstudio" -> LocationStudio15()
                            "properties" -> PropertyCompare07()
                            "schedule" -> MonthlyCalendar14(schedule, calendarDay)
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun rowsOf(raw: String?): List<JSONObject> = runCatching {
    val array = JSONArray(raw ?: "[]")
    (0 until array.length()).mapNotNull { array.optJSONObject(it) }
}.getOrDefault(emptyList())

private fun cash(n: Long) = java.text.NumberFormat.getIntegerInstance(java.util.Locale.KOREA).format(n) + "원"

@Composable
private fun Section(name: String, action: String, click: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (click != null) TextButton(onClick = click) { Text(action) }
        else Text(action, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), content = content)
    }
}

@Composable
private fun TaskLine(task: String, done: Boolean, toggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(done, role = Role.Checkbox, onValueChange = { toggle() })
        .heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(done, null)
        Spacer(Modifier.width(12.dp))
        Text(task, Modifier.padding(vertical = 9.dp),
            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun HomePlan(date: String, completed: Set<String>, tasks: List<String>, done: Set<String>,
    notes: List<String>, favorites: Set<String>, goal: Long, planned: Long, spent: Long,
    events: List<JSONObject>, pick: () -> Unit, open: (String) -> Unit, tab: (Int) -> Unit,
    toggle: (String) -> Unit, add: (String) -> Unit, calendar: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) { today = LocalDate.now(); kotlinx.coroutines.delay(30000L) }
    }
    val days = runCatching { LocalDate.parse(date).toEpochDay() - today.toEpochDay() }.getOrNull()
    val count = roadmap.count { it in completed }
    val next = roadmap.firstOrNull { it !in completed }
    val pending = tasks.filterNot { it in done }
    val upcoming = events.filter { it.optString("date") >= today.toString() }.sortedBy { it.optString("date") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("SS CAFE PLAN", Modifier.weight(1f), color = colors.primary, fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium)
        Text(today.format(java.time.format.DateTimeFormatter.ofPattern("M월 d일 EEEE", java.util.Locale.KOREA)),
            style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    }
    Spacer(Modifier.height(16.dp))
    Surface(color = Color(0xFF174B40), contentColor = Color.White, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = pick).padding(vertical = 6.dp)) {
                    Text(when {
                        days == null -> "오픈일 정하기"
                        days > 0 -> "오픈 D-$days"
                        days == 0L -> "오늘 오픈!"
                        else -> "오픈 D+${-days}"
                    }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(if (days == null) "목표 날짜 선택  ›" else "$date  ·  변경", color = Color(0xFFCCE5D7),
                        style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Outlined.LocalCafe, null, Modifier.size(58.dp), tint = Color(0xFFFFDAA6))
            }
            Spacer(Modifier.height(12.dp))
            Row {
                Text("창업 준비  $count / 15", Modifier.weight(1f))
                Text("${count * 100 / 15}%", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(9.dp))
            LinearProgressIndicator(progress = { count / 15f }, modifier = Modifier.fillMaxWidth().height(7.dp),
                color = Color(0xFFFFDAA6), trackColor = Color(0xFF427063))
            Row(Modifier.fillMaxWidth().clickable { open("roadmap") }.heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(if (next == null) "준비 단계 모두 완료" else "다음  ·  $next", Modifier.weight(1f))
                Icon(Icons.Outlined.ChevronRight, "로드맵 보기")
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(Triple("할 일", Icons.Outlined.AddTask, "tasks"), Triple("메모", Icons.Outlined.EditNote, "notes"),
            Triple("지출", Icons.Outlined.AccountBalanceWallet, "expenses")).forEach { (label, icon, id) ->
            Surface(onClick = { add(id) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, null, tint = colors.primary)
                    Text("$label 추가", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Surface(onClick = { open("baking") }, color = colors.primaryContainer, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Cake, null)
            Text("베이킹 레시피", Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.Bold)
            Icon(Icons.Outlined.ChevronRight, null)
        }
    }
    Section("남은 할 일  ${pending.size}", "전체 보기") { tab(1) }
    Panel {
        if (pending.isEmpty()) TextButton(onClick = { add("tasks") }) {
            Text(if (tasks.isEmpty()) "+ 첫 할 일 적기" else "모두 완료했어요!  + 새 할 일")
        }
        pending.take(3).forEach { TaskLine(it, false) { toggle(it) } }
    }
    Section("다가오는 일정", "달력 보기") { tab(3) }
    Panel {
        if (upcoming.isEmpty()) TextButton(onClick = { tab(3) }) { Text("+ 방문이나 미팅 일정 잡기") }
        upcoming.take(3).forEach { event ->
            val day = event.optString("date")
            Row(Modifier.fillMaxWidth().clickable { calendar(day) }.heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(if (day == today.toString()) "오늘" else day.removePrefix("${today.year}-").replace("-", "."),
                    color = colors.primary, fontWeight = FontWeight.Bold)
                Text(event.optString("title"), Modifier.padding(start = 14.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    Section("창업 예산", "예산 관리") { open("expenses") }
    Panel {
        val left = goal - planned - spent
        Text(if (goal > 0) (if (left < 0) "초과 " else "잔여 ") + cash(kotlin.math.abs(left)) else "목표 예산 미설정",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = if (goal > 0 && left < 0) colors.error else colors.primary)
        if (goal > 0) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(progress = { ((planned + spent).toFloat() / goal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth())
            Section("목표", cash(goal))
        }
        Section("예상 비용", cash(planned)) { open("expenses") }
        Section("실제 지출", cash(spent) + "  ›") { open("ledger") }
    }
    Section("최근 메모", "전체 보기") { open("notes") }
    Panel {
        if (notes.isEmpty()) TextButton(onClick = { add("notes") }) { Text("+ 떠오른 아이디어 남기기") }
        notes.takeLast(2).reversed().forEach {
            Text(it, Modifier.fillMaxWidth().clickable { open("notes") }.padding(vertical = 12.dp),
                maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
    Section(if (favorites.isEmpty()) "기획 바로가기" else "즐겨찾기", "기획 도구") { tab(2) }
    val pinned = favorites.ifEmpty { setOf("branding", "properties", "menus", "designstudio") }
    tiles.filter { it.destination in pinned }.forEach { ToolRow(it, open, true, null) }
    Text("공동 기록과 투표는 ‘우리’ 탭에서 확인하세요. 홈에는 이 기기의 개인 기록이 표시돼요.",
        Modifier.padding(vertical = 16.dp), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
}

@Composable
private fun ToolRow(tile: Tile, open: (String) -> Unit, pinned: Boolean, pin: ((String) -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = { open(tile.destination) }, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Row(Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(tile.icon, null, Modifier.size(26.dp), tint = colors.primary)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(tile.title, fontWeight = FontWeight.Bold)
                Text(tile.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            if (pin != null) IconButton(onClick = { pin(tile.destination) }) {
                Icon(if (pinned) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                    if (pinned) "즐겨찾기 해제" else "즐겨찾기 추가",
                    tint = if (pinned) colors.primary else colors.outline)
            } else Icon(Icons.Outlined.ChevronRight, null)
        }
    }
}

@Composable
private fun ToolBox(query: String, search: (String) -> Unit, category: String, select: (String) -> Unit,
    favorites: Set<String>, open: (String) -> Unit, pin: (String) -> Unit) {
    SearchBox(query, "예산, 계약, 원가 등 검색", search)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories13.forEach { name ->
            FilterChip(category == name, { select(name) }, { Text(name) })
        }
    }
    val matches = tiles.filter {
        (category == "전체" || category == category13(it.destination) ||
            (category == "즐겨찾기" && it.destination in favorites)) &&
            "${it.title} ${it.subtitle} ${category13(it.destination)}".contains(query.trim(), true)
    }
    if (matches.isEmpty()) Text(if (category == "즐겨찾기" && favorites.isEmpty())
        "별을 누르면 자주 쓰는 도구가 홈에도 표시돼요." else "검색어나 분류를 바꿔 보세요.")
    categories13.drop(2).forEach { name ->
        val group = matches.filter { category13(it.destination) == name }
        if (group.isNotEmpty()) Section(name, "${group.size}개")
        group.forEach { ToolRow(it, open, it.destination in favorites, pin) }
    }
}

@Composable
private fun SearchBox(query: String, hint: String, search: (String) -> Unit) {
    OutlinedTextField(query, search, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp),
        placeholder = { Text(hint) }, leadingIcon = { Icon(Icons.Outlined.Search, null) },
        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { search("") }) {
            Icon(Icons.Outlined.Close, "검색 지우기")
        } })
}

@Composable
private fun RecordList(kind: String, records: List<String>, done: Set<String>,
    toggle: (String) -> Unit, edit: (Int) -> Unit) {
    var query by rememberSaveable(kind) { mutableStateOf("") }
    var filter by rememberSaveable(kind) { mutableIntStateOf(0) }
    val tasks = kind == "tasks"
    val ledger = kind == "ledger"
    val name = if (tasks) "할 일" else if (ledger) "지출" else "메모"
    if (ledger) Section("누적 지출", cash(records.sumOf { it.substringBefore("|").toLongOrNull() ?: 0L }))
    Button(onClick = { edit(-1) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text("+ $name 추가")
    }
    Spacer(Modifier.height(12.dp))
    SearchBox(query, "$name 검색") { query = it }
    if (tasks) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("전체", "남은 일", "완료").forEachIndexed { i, text ->
            FilterChip(filter == i, { filter = i }, { Text(text) })
        }
    }
    val indices = records.indices.filter {
        records[it].contains(query.trim(), true) && (!tasks || filter == 0 || (records[it] in done) == (filter == 2))
    }
    val order = if (tasks) indices.sortedBy { records[it] in done } else indices.reversed()
    Spacer(Modifier.height(10.dp))
    if (order.isEmpty()) Text(if (records.isEmpty()) "아직 기록이 없어요." else "조건에 맞는 기록이 없어요.")
    order.forEach { i ->
        val value = records[i]
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (tasks) TaskLine(value, value in done) { toggle(value) }
                    else Column(Modifier.fillMaxWidth().clickable { edit(i) }) {
                        Text(if (ledger) value.substringAfter("|") else value)
                        if (ledger) Text(cash(value.substringBefore("|").toLongOrNull() ?: 0L), fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = { edit(i) }) { Icon(Icons.Outlined.Edit, "수정 또는 삭제") }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun RecordDialog(kind: String, records: List<String>, index: Int, close: () -> Unit, save: (String?) -> Unit) {
    val old = records.getOrNull(index)
    val money = kind == "expenses"
    val label = when (kind) { "tasks" -> "할 일"; "notes" -> "메모"; else -> "지출 항목" }
    var value by rememberSaveable { mutableStateOf(if (money) old.orEmpty().substringAfter("|") else old.orEmpty()) }
    var amount by rememberSaveable { mutableStateOf(if (money) old.orEmpty().substringBefore("|") else "") }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val duplicate = kind == "tasks" && value.trim() != old && value.trim() in records
    if (deleting) {
        AlertDialog(onDismissRequest = { deleting = false }, title = { Text("기록을 삭제할까요?") },
            text = { Text(old.orEmpty(), maxLines = 4, overflow = TextOverflow.Ellipsis) },
            confirmButton = { TextButton(onClick = { save(null) }) { Text("삭제", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text("취소") } })
        return
    }
    AlertDialog(onDismissRequest = close, title = { Text(label + if (old == null) " 추가" else " 수정") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value, { value = it }, label = { Text(label) }, minLines = if (kind == "notes") 4 else 1,
                    maxLines = 8, isError = duplicate)
                if (duplicate) Text("이미 등록한 할 일이에요.", color = MaterialTheme.colorScheme.error)
                if (money) {
                    OutlinedTextField(amount, { amount = it.filter(Char::isDigit).take(14) },
                        label = { Text("실제 지출액 (원)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("같은 항목이 예상 비용에도 있으면 예산에서 두 번 차감돼요.")
                }
                if (old != null) TextButton(onClick = { deleting = true }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = {
            Button(onClick = { save(if (money) "$amount|${value.trim()}" else value.trim()) },
                enabled = value.isNotBlank() && !duplicate && (!money || (amount.toLongOrNull() ?: 0L) > 0)) { Text("저장") }
        }, dismissButton = { TextButton(onClick = close) { Text("취소") } })
}

@Composable
private fun OpeningPicker(value: String, close: () -> Unit, save: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    DisposableEffect(Unit) {
        val start = runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())
        val dialog = android.app.DatePickerDialog(context, { _, y, m, d ->
            save(LocalDate.of(y, m + 1, d).toString())
        }, start.year, start.monthValue - 1, start.dayOfMonth)
        dialog.setOnCancelListener { close() }
        dialog.show()
        onDispose { dialog.dismiss() }
    }
}
