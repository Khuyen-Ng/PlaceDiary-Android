
//Quy định kiểu chữ
package com.placediary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.placediary.R

/** Chữ viết tay nghiêng, nét mảnh (Josefin Sans Italic), đủ dấu tiếng Việt. */
val Handwriting = FontFamily(
    Font(R.font.josefin_sans_italic, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.josefin_sans_italic, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.josefin_sans_italic, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/** Chữ Quicksand tròn, dễ đọc, đủ dấu tiếng Việt. */
val Serif = FontFamily(
    Font(R.font.quicksand, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.quicksand, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.quicksand, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.quicksand, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

private fun style(size: Int, line: Int, weight: FontWeight, family: FontFamily = Serif) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    color = TextPrimary,
)

/** Tiêu đề/số liệu dùng chữ viết tay, phần còn lại dùng serif. */
object PdText {
    val DisplayNumber = style(26, 36, FontWeight.SemiBold, Handwriting)
    val H1 = style(28, 40, FontWeight.SemiBold, Handwriting)
    val H2 = style(23, 34, FontWeight.SemiBold, Handwriting)
    val Title = style(22, 32, FontWeight.SemiBold, Handwriting)
    val H3 = style(16, 24, FontWeight.SemiBold)
    val Input = style(16, 24, FontWeight.Normal)
    val Body = style(14, 21, FontWeight.Normal)
    val BodyMedium = style(14, 21, FontWeight.Medium)
    val BodySemiBold = style(14, 21, FontWeight.SemiBold)
    val Caption = style(12, 17, FontWeight.Normal)
    val CaptionSemiBold = style(12, 17, FontWeight.SemiBold)
    val LabelNav = style(11, 14, FontWeight.Medium)
}

val AppTypography = Typography(
    bodyLarge = PdText.Body,
    bodyMedium = PdText.Body,
    bodySmall = PdText.Caption,
    titleLarge = PdText.H2,
    titleMedium = PdText.H3,
    titleSmall = PdText.BodySemiBold,
    labelLarge = PdText.BodySemiBold,
    labelMedium = PdText.CaptionSemiBold,
    labelSmall = PdText.LabelNav,
    headlineMedium = PdText.H1,
)
