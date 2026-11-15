package com.patipan.finance.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.patipan.finance.FinanceVM
import com.patipan.finance.data.*
import java.time.*
import java.util.Locale

@Composable
fun ReportsScreen(vm: FinanceVM, onOpen: (Txn) -> Unit = {}) {
    val txns by vm.txns.collectAsState()
    val cats by vm.categories.collectAsState()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val wallets by vm.wallets.collectAsState()
    val wMap = remember(wallets) { wallets.associateBy { it.id } }
    var pickedCat by remember { mutableStateOf<CatPick?>(null) }
    var yearMode by remember { mutableStateOf(false) }
    var ym by remember { mutableStateOf(YearMonth.now()) }
    var year by remember { mutableStateOf(LocalDate.now().year) }
    val today = LocalDate.now()

    val period = remember(txns, yearMode, ym, year) {
        if (yearMode) txns.filter { it.localDate.year == year } else inMonth(txns, ym)
    }
    val income = sumOf(period, INCOME)
    val expense = sumOf(period, EXPENSE)
    val byCat = expenseByCat(period)
    val daysCount = if (yearMode) {
        if (year == today.year) today.dayOfYear else Year.of(year).length()
    } else if (ym == YearMonth.from(today)) today.dayOfMonth else ym.lengthOfMonth()

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + BottomBarSpace), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ScreenTitle("รายงาน") }
        item {
            SoftCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("รายเดือน", !yearMode) { yearMode = false }
                    Pill("รายปี", yearMode) { yearMode = true }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NavCircle(Glyph.ChevronLeft, if (yearMode) "ปีก่อนหน้า" else "เดือนก่อนหน้า") { if (yearMode) year-- else ym = ym.minusMonths(1) }
                    Text(if (yearMode) "ปี ${year + 543}" else monthLabel(ym), Modifier.weight(1f),
                        textAlign = TextAlign.Center, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    NavCircle(Glyph.ChevronRight, if (yearMode) "ปีถัดไป" else "เดือนถัดไป") { if (yearMode) year++ else ym = ym.plusMonths(1) }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    Stat("รายรับ", "${money(income)} บาท", IncomeGreen, Modifier.weight(1f))
                    Stat("รายจ่าย", "${money(expense)} บาท", ExpenseRed, Modifier.weight(1f))
                    Stat("สุทธิ", "${money(income - expense)} บาท", if (income < expense) ExpenseRed else Ink, Modifier.weight(1f))
                }
            }
        }
        item {
            SoftCard {
                SectionTitle(if (yearMode) "รายรับ-รายจ่ายรายเดือน" else "รายรับ-รายจ่ายรายวัน")
                Spacer(Modifier.height(8.dp))
                if (yearMode) {
                    val inc = (1..12).map { m -> sumOf(period.filter { it.localDate.monthValue == m }, INCOME) }
                    val exp = (1..12).map { m -> sumOf(period.filter { it.localDate.monthValue == m }, EXPENSE) }
                    DualBars(inc, exp, introKey = "rep-bars")
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        thMonthsShort.forEach { Text(it, Modifier.weight(1f), fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1, color = InkSoft) }
                    }
                } else {
                    val n = ym.lengthOfMonth()
                    DualBars((1..n).map { d -> sumOf(period.filter { it.localDate.dayOfMonth == d }, INCOME) },
                        (1..n).map { d -> sumOf(period.filter { it.localDate.dayOfMonth == d }, EXPENSE) }, introKey = "rep-bars")
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Text("1", fontSize = 12.sp, color = InkSoft); Spacer(Modifier.weight(1f)); Text("$n", fontSize = 12.sp, color = InkSoft)
                    }
                }
                ChartLegend()
            }
        }
        item {
            SoftCard {
                SectionTitle("ภาพรวมรายจ่าย")
                Spacer(Modifier.height(6.dp))
                val avg = if (daysCount > 0) expense / daysCount else 0L
                Text("ค่าใช้จ่ายเฉลี่ยต่อวัน", fontSize = 13.sp, color = InkSoft)
                Text("${money(avg)} บาท", style = Num, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                val top = byCat.firstOrNull()
                Text(
                    if (top != null) "ใช้เงินมากที่สุด: ${catName(top.first?.let { catMap[it] })} (${money(top.second)} บาท)"
                    else "ใช้เงินมากที่สุด: -", fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
                if (yearMode) {
                    val months = if (year == today.year) today.monthValue else 12
                    Text("เฉลี่ยต่อเดือน: ${money(expense / months)} บาท", fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
                } else {
                    val prev = sumOf(inMonth(txns, ym.minusMonths(1)), EXPENSE)
                    val diff = expense - prev
                    val pct = if (prev > 0) String.format(Locale.US, "%.0f%%", abs(diff) * 100.0 / prev) else "-"
                    Spacer(Modifier.height(10.dp))
                    Text("เทียบกับ ${monthLabel(ym.minusMonths(1))}", fontWeight = FontWeight.Bold)
                    Text("เดือนก่อนจ่าย ${money(prev)} บาท", fontSize = 14.sp)
                    Text(
                        when {
                            prev == 0L && expense == 0L -> "ไม่มีรายจ่ายทั้งสองเดือน"
                            diff > 0 -> "เดือนนี้จ่ายมากกว่า ${money(diff)} บาท ($pct)"
                            diff < 0 -> "เดือนนี้จ่ายน้อยกว่า ${money(-diff)} บาท ($pct)"
                            else -> "จ่ายเท่ากับเดือนก่อน"
                        }, fontWeight = FontWeight.Bold, color = if (diff > 0) ExpenseText else IncomeText
                    )
                }
            }
        }
        item {
            SoftCard {
                SectionTitle("สัดส่วนรายจ่ายตามหมวดหมู่")
                Spacer(Modifier.height(8.dp))
                CategoryShare(byCat.map { catName(it.first?.let { id -> catMap[id] }) to it.second }, introKey = "rep-donut",
                    onItemClick = { i -> pickedCat = CatPick(byCat[i].first) })
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    pickedCat?.let { pc ->
        CategoryTxnDialog(
            title = catName(pc.id?.let { catMap[it] }), subtitle = if (yearMode) "ปี ${year + 543}" else monthLabel(ym),
            txns = period.filter { it.type == EXPENSE && it.categoryId == pc.id },
            cats = catMap, wallets = wMap, onOpen = onOpen, onDismiss = { pickedCat = null })
    }
}
private fun abs(x: Long) = if (x < 0) -x else x
