//Quy định màu sắc ứng dụng
package com.placediary.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Theme "đồng cỏ": xanh rêu (Moss Green), xanh lam bầu trời (Sky Blue), be lanh (Linen Beige).
// Riêng màn đăng nhập giữ nguyên bảng màu nâu sepia cũ (bật qua [LegacyPalette]).

/** Bật khi màn đăng nhập đang hiển thị để nó giữ nguyên diện mạo cũ. */
var LegacyPalette by mutableStateOf(false)

val BrandPrimary: Color get() = if (LegacyPalette) Color(0xFF8B5E3C) else Color(0xFF649E51)       // xanh lam
val BrandPrimaryDark: Color get() = if (LegacyPalette) Color(0xFF5E3B22) else Color(0xFF4A7A3A)
val BrandPrimarySoft: Color get() = if (LegacyPalette) Color(0xFFF0E0C8) else Color(0xFFE1EDD9)
val BrandGroup: Color get() = if (LegacyPalette) Color(0xFF4F7A9A) else Color(0xFF4F7FB8)         // xanh lá đồi cỏ
val BrandGroupSoft: Color get() = if (LegacyPalette) Color(0xFFDFEAF1) else Color(0xFFDCE8F5)

val BgCanvas: Color get() = if (LegacyPalette) Color(0xFFF4EBD9) else Color(0xFFF2ECDD)           // trang giấy be
val BgSurface: Color get() = if (LegacyPalette) Color(0xFFFCF7EB) else Color(0xFFFAF7EE)          // mảnh giấy dán

val TextPrimary = Color(0xFF3A2A1D)         // mực nâu đậm
val TextSecondary = Color(0xFF7D6B58)
val TextOnPrimary = Color(0xFFFFFAF0)

val BorderDefault: Color get() = if (LegacyPalette) Color(0xFFDCCBAE) else Color(0xFFD5CBB4)
val BgMuted: Color get() = if (LegacyPalette) Color(0xFFEADDC4) else Color(0xFFE0D7C4)
val ScrimColor = Color(0x993A2A1D)

val StatusStar = Color(0xFFD9A21B)
val StatusWarningSoft = Color(0xFFFBEFC8)
val StatusDanger = Color(0xFFC4343B)
val StatusDangerSoft = Color(0xFFF6DDD6)

// Màu trang trí scrapbook
val TapeYellow = Color(0xCCEBD58A)
val GinghamBlue = Color(0xFF99BBE0)
val PolaroidWhite = Color(0xFFFFFDF7)

val SkyBlue = Color(0xFF99BBE0)
val GoldenBrown = Color(0xFFD18D55)
val Charcoal = Color(0xFF2F2F2F)

// Kính mờ (glassmorphism) phủ trên ảnh nền thiên nhiên
val GlassTop = Color(0xCCFFFFFF)
val GlassBottom = Color(0x99FFFFFF)
val GlassBorder = Color(0xB3FFFFFF)
val GlassDark = Color(0x992F2F2F)
