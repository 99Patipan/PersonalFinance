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

// ---- ธีม Frosted Glass: พื้นหลังฟ้า-ม่วงมีแสงฟุ้ง + การ์ดขาวโปร่งแสงขอบสะท้อนแสง ----
// (ชื่อตัวแปรเดิมยังอยู่เพื่อไม่ต้องแก้ทุกหน้า แต่ค่าสีเปลี่ยนเป็นชุดใหม่ทั้งหมด)
val BgTop = Color(0xFFB4C7FF)         // พื้นหลังไล่สี: ฟ้าอมม่วง (ด้านบน)
val BgMid = Color(0xFFA9CBFF)
val BgBottom = Color(0xFFD3E2FF)      // ฟ้าจาง (ด้านล่าง)
val Cream = Color(0xFFEFF4FF)         // พื้นช่องกรอก/ตัวเลือก (ขาวอมฟ้า)
val Violet = Color(0xFF3D6BFF)        // สีหลัก: ปุ่ม + เมนู (น้ำเงินสด)
val VioletLight = Color(0xFF7B9BFF)
val Sage = Color(0xFF6D8DFF)          // (ชื่อเดิม) แถบงบประมาณปกติ = ฟ้า
val SageDeep = Color(0xFF3D6BFF)
val SageLight = Color(0xFFC6D4FF)
val Lime = Color(0xFF6D8DFF)
val Forest = Color(0xFF3F5FE6)        // การ์ดยอดรวม (น้ำเงิน → ม่วง ตัวอักษรขาวอ่านชัด)
val ForestLight = Color(0xFF7A5CF0)
val Yellow = Color(0xFFFFE9DC)        // (ชื่อเดิม) = พีชอ่อน วงกลมไอคอนรายจ่าย
val Pink = Color(0xFFFFE8E6)
val Mint = Color(0xFFDDE7FF)          // (ชื่อเดิม) = ฟ้าอ่อน พื้นที่เลือก/ไอคอน
val MintGreen = Color(0xFFD6F4E8)     // เขียวอ่อน วงกลมไอคอนรายรับ
val Sand = Color(0xFFE4EBFB)          // พื้นช่อง/รางโปรเกรส
val Orange = Color(0xFFF5A06A)
val OrangeLight = Color(0xFFF9C9A8)
val Ink = Color(0xFF16204F)           // กรมท่าเข้ม
val IncomeGreen = Color(0xFF2EC4A0)   // สีเติม (แท่งกราฟ จุด)
val ExpenseRed = Color(0xFFF2784B)    // สีเติม (แท่งกราฟ จุด)

// สีสำหรับ "ตัวอักษร/ไอคอน" ที่ต้องอ่านชัดบนพื้นโปร่งแสงสว่าง (คอนทราสต์ ≥ 4.5:1)
val Moss = Color(0xFF2751E0)          // น้ำเงินหลัก: ไอคอนที่เลือก ปุ่ม ลิงก์
val IncomeText = Color(0xFF0F7A55)    // เขียว: รายรับ
val ExpenseText = Color(0xFFC2410C)   // ส้มอิฐ: รายจ่าย คำเตือน ลบ
val Action = Violet                   // ปุ่มหลัก "เพิ่มรายการ"
val InkSoft = Ink.copy(alpha = 0.68f) // ข้อความรอง
val Num = TextStyle(fontFeatureSettings = "tnum") // ตัวเลขกว้างเท่ากัน ยอดเงินเรียงตรงหลัก

/** พื้นที่ว่างท้ายหน้าเลื่อน ให้รายการสุดท้ายพ้นแถบเมนูลอย */
val BottomBarSpace = 96.dp

/** เงาน้ำเงินนุ่ม ๆ ใช้กับการ์ดและแถบเมนู */
fun Modifier.softShadow(radius: Dp = 24.dp, elevation: Dp = 10.dp, alpha: Float = 0.16f): Modifier =
    this.shadow(elevation, RoundedCornerShape(radius), ambientColor = Violet.copy(alpha = alpha), spotColor = Violet.copy(alpha = alpha + 0.04f))

/**
 * กระจกฝ้า (Frosted Glass): พื้นขาวโปร่งไล่เฉด (บนสว่างกว่า) + ขอบสะท้อนแสง (มุมบนซ้ายสว่าง ล่างขวาจาง) + เงานุ่ม
 * พื้นหลังด้านหลังเป็นสีไล่เฉดและแสงฟุ้ง จึงเห็นสีทะลุการ์ดคล้ายกระจกเบลอ
 */
fun Modifier.frosted(radius: Dp = 28.dp, tint: Color = Color.White, alpha: Float = 0.58f, elevation: Dp = 12.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this.softShadow(radius, elevation, 0.20f)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(tint.copy(alpha = (alpha + 0.14f).coerceAtMost(1f)), tint.copy(alpha = (alpha - 0.06f).coerceAtLeast(0f)))))
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.60f))), shape)
}

@Composable
fun FinanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Moss, onPrimary = Color.White, secondary = Sage,
            outline = Color(0xFF9FB1E0), outlineVariant = Color(0xFFD0DAF5),
            background = BgTop, surface = Color.White, onSurface = Ink, onBackground = Ink,
            surfaceVariant = Sand,
            secondaryContainer = Mint, onSecondaryContainer = Ink,
            surfaceContainerHigh = Color(0xFFFBFAFF)
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(14.dp), small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp), extraLarge = RoundedCornerShape(32.dp)
        ),
        content = content
    )
}

/** พื้นหลังฟ้า-ม่วงไล่สี พร้อมแสงฟุ้งหลายจุด (ให้การ์ดโปร่งแสงมีสีให้ทะลุ) */
fun Modifier.gridBackground(): Modifier = this.drawBehind {
    drawRect(Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom)))
    fun blob(c: Color, cx: Float, cy: Float, r: Float) {
        val center = Offset(cx, cy)
        drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), center = center, radius = r), radius = r, center = center)
    }
    val w = size.width; val h = size.height
    blob(Color(0xFF8E7CF8).copy(alpha = 0.50f), w * 0.95f, h * 0.22f, w * 0.75f)   // ม่วง ขวาบน
    blob(Color(0xFF4FB8F5).copy(alpha = 0.40f), w * 0.00f, h * 0.38f, w * 0.70f)   // ฟ้าสด ซ้ายกลาง
    blob(Color(0xFFC9A8FF).copy(alpha = 0.45f), w * 0.85f, h * 0.62f, w * 0.70f)   // ลาเวนเดอร์ ขวากลาง
    blob(Color(0xFF5B8CFF).copy(alpha = 0.40f), w * 0.05f, h * 0.85f, w * 0.80f)   // น้ำเงิน ซ้ายล่าง
    blob(Color.White.copy(alpha = 0.55f), w * 0.90f, h * 1.00f, w * 0.60f)         // แสงขาว ขวาล่าง
}
