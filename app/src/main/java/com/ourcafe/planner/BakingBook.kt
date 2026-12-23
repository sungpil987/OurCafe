package com.ourcafe.planner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.math.RoundingMode

private val sampleBake = JSONObject()
    .put("name", "얼그레이 마들렌 · 예시").put("category", "구움과자")
    .put("count", "12").put("oven", "180°C 예열  ·  10~13분")
    .put("items", "달걀 100g\n설탕 85g\n박력분 100g\n베이킹파우더 3g\n얼그레이 찻잎 3g\n무염버터 100g\n화이트 초콜릿 120g")
    .put("steps", "버터를 녹여 미지근하게 식혀요. 찻잎은 곱게 부숴요.\n달걀에 설탕을 넣어 가볍게 섞어요.\n박력분과 베이킹파우더를 체 쳐 넣고 찻잎을 섞어요.\n녹인 버터를 두 번에 나눠 섞고 덮어서 냉장고에서 1시간 휴지해요.\n오븐을 180°C로 예열하고 틀에 버터를 바른 뒤 반죽을 80%까지 채워요.\n10~13분 구워 가장자리가 노릇하고 꼬치에 반죽이 묻지 않으면 꺼내 식혀요.\n화이트 초콜릿을 중탕으로 녹여 식은 마들렌에 입히고 굳혀요.")
    .put("memo", "틀 크기와 오븐에 따라 수량과 굽는 시간이 달라져요.").toString()

private fun String.bakeLines() = lines().map { it.trim() }.filter { it.isNotEmpty() }
private val amountPattern = Regex("""^(.+?)\s+([0-9]+(?:\.[0-9]+)?)\s*([가-힣a-zA-Z㎖㎏]+)$""")
private fun scaledItem(line: String, count: Int, base: Int): Pair<String,String> {
    val m = amountPattern.matchEntire(line) ?: return line to "직접 확인"
    val (name, number, unit) = m.destructured
    val scaled = number.toBigDecimal().multiply(count.toBigDecimal()).divide(base.toBigDecimal(), 3, RoundingMode.HALF_UP)
    return name to (scaled.stripTrailingZeros().toPlainString() + " " + unit)
}

@Composable
private fun BakeCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
fun BakingBook(scroll: ScrollState, exit: () -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("ourcafe_local", 0)
    var book by remember {
        mutableStateOf(runCatching {
            val list = JSONArray(prefs.getString("baking21", "[]"))
            (0 until list.length()).map { list.getJSONObject(it) }
        }.getOrDefault(emptyList()))
    }
    fun store(updated: List<JSONObject>) {
        prefs.edit().putString("baking21", JSONArray(updated).toString()).apply()
        book = updated
    }
    var current by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf("list") }
    var draft by rememberSaveable { mutableStateOf("{}") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var starred by rememberSaveable { mutableStateOf(false) }
    var target by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(intArrayOf()) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val recipe = book.find { it.optString("id") == current }
    val colors = MaterialTheme.colorScheme
    val heading = MaterialTheme.typography.titleLarge
    val full = Modifier.fillMaxWidth()
    fun select(r: JSONObject) {
        current = r.getString("id")
        target = r.optString("count")
        checked = intArrayOf()
        step = 0
        mode = "detail"
    }
    fun back() {
        when (mode) {
            "edit" -> confirm = "discard"
            "cook" -> mode = "detail"
            "detail" -> { current = ""; mode = "list" }
            else -> exit()
        }
    }
    BackHandler { back() }
    LaunchedEffect(mode, step) { scroll.scrollTo(0) }
    val view = LocalView.current
    if (mode == "cook") DisposableEffect(view) {
        val old = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = old }
    }
    if (confirm.isNotBlank()) {
        val remove = confirm == "delete"
        AlertDialog(onDismissRequest = { confirm = "" },
            title = { Text(if (remove) "이 레시피를 삭제할까요?" else "수정한 내용을 버릴까요?") },
            confirmButton = { TextButton(onClick = {
                if (remove) { store(book.filterNot { it.optString("id") == current }); current = "" }
                mode = if (current.isBlank()) "list" else "detail"
                confirm = ""
            }) { Text(if (remove) "삭제" else "버리기", color = colors.error) } },
            dismissButton = { TextButton(onClick = { confirm = "" }) { Text("취소") } })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { back() }) { Icon(Icons.Outlined.ChevronLeft, "뒤로") }
        Text(when(mode) {
            "edit" -> if (current.isBlank()) "새 레시피" else "레시피 수정"
            "list" -> "베이킹 레시피"
            else -> recipe?.optString("name").orEmpty()
        }, Modifier.weight(1f), style = heading, fontWeight = FontWeight.Bold)
        if (mode == "detail" && recipe != null) IconButton(onClick = {
            draft = recipe.toString(); mode = "edit"
        }) { Icon(Icons.Outlined.Edit, "수정") }
    }
    Spacer(Modifier.height(10.dp))
    if (mode == "list") {
        Button(onClick = { draft = "{}"; mode = "edit" }, modifier = full.heightIn(min = 50.dp)) { Text("+ 레시피 등록") }
        OutlinedTextField(query, { query = it }, full, label = { Text("이름 · 종류 · 재료 검색") }, singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "지우기") } })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!starred, { starred = false }, { Text("전체 " + book.size) })
            FilterChip(starred, { starred = true }, { Text("즐겨찾기") })
        }
        val filtered = book.filter { r ->
            (!starred || r.optBoolean("star")) && listOf("name","category","items").any { r.optString(it).contains(query.trim(), true) }
        }
        if (filtered.isEmpty()) BakeCard {
            Text(if (book.isEmpty()) "첫 베이킹 기록을 남겨 보세요." else "조건에 맞는 레시피가 없어요.")
            if (book.isEmpty()) {
                Text("예시를 열어 재료와 순서를 내 방식으로 고칠 수 있어요.")
                OutlinedButton(onClick = { draft = sampleBake; mode = "edit" }) { Text("얼그레이 마들렌 예시 열기") }
            }
        }
        filtered.forEach { r ->
            Surface(onClick = { select(r) }, modifier = full.padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(r.optString("category").ifBlank { "베이킹" } + "  ·  " + r.optString("count") + "개", color = colors.primary)
                        Text(r.optString("name"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(r.optString("oven").ifBlank { "재료 " + r.optString("items").bakeLines().size + "종" }, color = colors.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        store(book.map { if (it === r) JSONObject(r.toString()).put("star", !r.optBoolean("star")) else it })
                    }) { Icon(if (r.optBoolean("star")) Icons.Outlined.Star else Icons.Outlined.StarBorder, "즐겨찾기 전환", tint = colors.primary) }
                }
            }
        }
        Text("이 기기에 저장돼요. ‘설정과 백업’에서 개인 기록으로 내보낼 수 있어요.", color = colors.onSurfaceVariant)
        return
    }
    if (mode == "edit") {
        val form = remember(draft) { JSONObject(draft) }
        val fields = listOf("name" to "레시피 이름", "category" to "분류 (쿠키, 타르트 등)", "count" to "기본 완성 수량 (개)",
            "oven" to "온도 · 시간 · 틀 크기", "items" to "재료와 분량", "steps" to "만드는 순서", "memo" to "팁 · 테스트 기록")
        val valid = listOf("name","items","steps").all { form.optString(it).isNotBlank() } && form.optInt("count") in 1..99999
        Text("이름, 기본 수량, 재료, 만드는 순서를 입력해 주세요.", color = colors.onSurfaceVariant)
        fields.forEach { (key, label) ->
            val multiple = key in listOf("items","steps","memo")
            OutlinedTextField(form.optString(key), { input ->
                draft = JSONObject(draft).put(key, if (key == "count") input.filter { it in '0'..'9' }.take(5) else input).toString()
            }, full.padding(vertical = 4.dp), label = { Text(label) }, singleLine = !multiple,
                minLines = if (multiple) 3 else 1, maxLines = if (multiple) 10 else 1,
                keyboardOptions = if (key == "count") KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default)
            if (key == "items") Text("한 줄에 하나씩, 재료명 뒤에 공백을 넣어 주세요.\n예) 무염버터 100g\n설탕 80g", color = colors.primary)
            if (key == "steps") Text("줄을 바꿀 때마다 새 단계가 돼요.", color = colors.primary)
        }
        Button(onClick = {
            val r = JSONObject(draft).put("id", current.ifBlank { java.util.UUID.randomUUID().toString() })
            store(listOf(r) + book.filterNot { it.optString("id") == current })
            select(r)
        }, enabled = valid, modifier = full.heightIn(min = 52.dp)) { Text("레시피 저장") }
        if (recipe != null) TextButton(onClick = { confirm = "delete" }) { Text("레시피 삭제", color = colors.error) }
        return
    }
    if (recipe == null) { LaunchedEffect(Unit) { mode = "list" }; return }
    val base = recipe.optInt("count", 1).coerceAtLeast(1)
    val count = target.toIntOrNull()?.takeIf { it > 0 }
    val ingredients = recipe.optString("items").bakeLines()
    val steps = recipe.optString("steps").bakeLines()
    val cooking = mode == "cook"
    if (recipe.optString("oven").isNotBlank()) {
        Text(recipe.optString("oven"), style = MaterialTheme.typography.titleMedium, color = colors.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
    }
    if (cooking) {
        Surface(shape = RoundedCornerShape(22.dp), color = colors.primaryContainer, modifier = full) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("STEP " + (step + 1) + " / " + steps.size + "    ·    " + count + "개", fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { (step + 1f) / steps.size }, modifier = full)
                Text(steps[step], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { step-- }, enabled = step > 0, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text("이전") }
                    Button(onClick = {
                        if (step < steps.lastIndex) step++ else { mode = "detail"; step = 0; checked = intArrayOf() }
                    }, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text(if (step == steps.lastIndex) "완료" else "다음") }
                }
            }
        }
        Text("이 화면을 보는 동안 화면이 꺼지지 않아요.", Modifier.padding(vertical = 12.dp), color = colors.onSurfaceVariant)
    } else BakeCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(target, { target = it.filter { ch -> ch in '0'..'9' }.take(5) }, Modifier.weight(1f),
                label = { Text("만들 수량 (개)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            TextButton(onClick = { target = base.toString() }) { Text("기본 " + base + "개") }
        }
        Text(if (count == null) "1개 이상 입력해 주세요." else "재료표만 수량에 맞춰 계산해요. 본문과 온도, 시간은 그대로예요.", color = colors.onSurfaceVariant)
        Button(onClick = { mode = "cook" }, enabled = count != null, modifier = full.heightIn(min = 52.dp)) {
            Text(if (step == 0) "한 단계씩 만들기" else "이어서 만들기")
        }
    }
    if (count != null) BakeCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("재료  " + checked.size + " / " + ingredients.size, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = { checked = intArrayOf() }) { Text("체크 해제") }
        }
        ingredients.forEachIndexed { i, line ->
            val (name, amount) = scaledItem(line, count, base)
            val done = i in checked
            Row(full.clickable {
                checked = if (done) checked.filterNot { it == i }.toIntArray() else checked + i
            }.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(done, null)
                Text(name, Modifier.weight(1f).padding(horizontal = 10.dp), color = if (done) colors.onSurfaceVariant else colors.onSurface)
                Text(amount, fontWeight = FontWeight.Bold, color = colors.primary)
            }
        }
    }
    if (!cooking) BakeCard {
        Text("만드는 순서", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        steps.forEachIndexed { i, line ->
            Row(full.clickable(enabled = count != null) { step = i; mode = "cook" }.padding(vertical = 10.dp)) {
                Text((i + 1).toString().padStart(2,'0'), color = colors.primary, fontWeight = FontWeight.Bold)
                Text(line, Modifier.padding(start = 14.dp))
            }
        }
    }
    if (recipe.optString("memo").isNotBlank()) BakeCard {
        Text("베이킹 노트", fontWeight = FontWeight.Bold)
        Text(recipe.optString("memo"))
    }
}
