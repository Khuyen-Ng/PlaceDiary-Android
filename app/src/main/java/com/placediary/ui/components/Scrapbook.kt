package com.placediary.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.placediary.ui.theme.BorderDefault
import com.placediary.ui.theme.BrandPrimary
import com.placediary.ui.theme.GinghamBlue
import com.placediary.ui.theme.Handwriting
import com.placediary.ui.theme.PolaroidWhite
import com.placediary.ui.theme.TapeYellow
import com.placediary.ui.theme.TextPrimary
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

/** Băng keo dán giấy (washi tape), hơi nghiêng. */
@Composable
fun TapeStrip(modifier: Modifier = Modifier, angle: Float = -4f, color: Color = TapeYellow, width: Dp = 56.dp) {
    Box(modifier.rotate(angle).width(width).height(18.dp).background(color, RoundedCornerShape(1.dp)))
}

/** Dải vải caro (gingham) xanh dịu như bìa sổ. */
@Composable
fun GinghamBand(modifier: Modifier = Modifier, height: Dp = 8.dp, cell: Dp = 8.dp) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val c = cell.toPx()
        drawRect(Color(0xFFF1F4F4))
        var x = 0f
        var col = 0
        while (x < size.width) {
            drawRect(GinghamBlue.copy(alpha = 0.55f), Offset(x, 0f), Size(c, size.height))
            x += c * 2
            col++
        }
        var y = 0f
        while (y < size.height) {
            drawRect(GinghamBlue.copy(alpha = 0.55f), Offset(0f, y), Size(size.width, c))
            y += c * 2
        }
    }
}

/** Ảnh dán kiểu polaroid: viền trắng dày, bóng nhẹ, nghiêng nhẹ, có băng keo trên đỉnh. */
@Composable
fun PolaroidPhoto(
    @DrawableRes image: Int,
    modifier: Modifier = Modifier,
    angle: Float = 0f,
    caption: String? = null,
    tape: Boolean = true,
    ratio: Float = 1f,
) {
    Box(modifier.rotate(angle), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .padding(top = 8.dp)
                .shadow(4.dp, RoundedCornerShape(2.dp))
                .background(PolaroidWhite, RoundedCornerShape(2.dp))
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = if (caption != null) 4.dp else 6.dp),
        ) {
            Image(
                painterResource(image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(ratio),
            )
            if (caption != null) {
                Text(
                    caption,
                    style = TextStyle(fontFamily = Handwriting, fontSize = 18.sp, color = TextPrimary),
                    modifier = Modifier.padding(top = 2.dp, start = 2.dp),
                )
            }
        }
        if (tape) TapeStrip(Modifier.align(Alignment.TopCenter), angle = -3f, width = 44.dp)
    }
}

/** Tem bưu điện / dấu mộc tròn nét đứt có biểu tượng bên trong. */
@Composable
fun StampBadge(@DrawableRes icon: Int, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color = BrandPrimary, angle: Float = -8f) {
    Box(
        modifier
            .rotate(angle)
            .size(size)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                )
                drawCircle(tint.copy(alpha = 0.75f), radius = this.size.minDimension / 2 - 1.dp.toPx(), style = stroke)
            },
        contentAlignment = Alignment.Center,
    ) { PdIcon(icon, tint = tint, size = size * 0.5f) }
}

/** Đường kẻ đứt nét như mép vé / đường cắt. */
@Composable
fun DashedDivider(modifier: Modifier = Modifier, color: Color = BorderDefault) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color, Offset(0f, 0f), Offset(size.width, 0f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        )
    }
}



