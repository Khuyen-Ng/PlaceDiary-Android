package com.placediary.ui.journal

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import kotlin.math.floor
import kotlin.math.ceil
import kotlin.math.roundToInt

import androidx.compose.runtime.rememberUpdatedState

import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import kotlin.math.pow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.sp
import com.placediary.ui.theme.Handwriting
import com.placediary.ui.theme.BrandPrimaryDark
import com.placediary.ui.theme.BorderDefault
import com.placediary.ui.theme.PolaroidWhite
import com.placediary.ui.components.DashedDivider
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.placediary.AppContainer
import com.placediary.R
import com.placediary.data.local.CheckInDetail
import com.placediary.data.local.PlaceEntity
import com.placediary.ui.Fmt
import com.placediary.ui.appViewModel
import com.placediary.ui.areaText
import com.placediary.ui.chipKind
import com.placediary.ui.chipText
import com.placediary.ui.components.ButtonStyle
import com.placediary.ui.components.EmptyState
import com.placediary.ui.components.IconAction
import com.placediary.ui.components.PdButton
import com.placediary.ui.components.PdCard
import com.placediary.ui.components.PdChip
import com.placediary.ui.components.PdDialog
import com.placediary.ui.components.PdIcon
import com.placediary.ui.components.PdTopBar
import com.placediary.ui.components.PhotoThumb
import com.placediary.ui.components.ScreenColumn
import com.placediary.ui.components.StarRow
import com.placediary.ui.components.BottomActionBar
import com.placediary.ui.placeName
import com.placediary.ui.theme.BgMuted
import com.placediary.ui.theme.BrandPrimary
import com.placediary.ui.theme.PdText
import com.placediary.ui.theme.StatusDanger
import com.placediary.ui.theme.StatusDangerSoft
import com.placediary.ui.theme.TextPrimary
import com.placediary.ui.theme.TextSecondary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MemoryDetailViewModel(private val c: AppContainer, private val id: String) : ViewModel() {
    val userId: StateFlow<String?> = c.sessionStore.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val detail: StateFlow<CheckInDetail?> = c.diaryRepository.detail(id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Đây là lần ghé thứ mấy của mình tại quán này (tính đến ngày của kỷ niệm). */
    val visitNumber: StateFlow<Int> = combine(c.diaryRepository.all(), detail, userId) { all, current, me ->
        if (current == null || me == null) 1
        else all.count {
            it.checkIn.userId == me && it.checkIn.placeId == current.checkIn.placeId &&
                it.checkIn.visitedAt <= current.checkIn.visitedAt
        }.coerceAtLeast(1)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 1)

    /** Lưu các ảnh vào thư viện điện thoại. [onDone] nhận (số ảnh lưu được, tổng số ảnh). */
    fun download(paths: List<String?>, baseName: String, onDone: (saved: Int, total: Int) -> Unit) {
        viewModelScope.launch {
            val stamp = System.currentTimeMillis()
            var saved = 0
            paths.forEachIndexed { index, path ->
                if (path != null && c.photoStorage.saveToGallery(path, "PlaceDiary_${baseName}_${stamp}_${index + 1}")) saved++
            }
            onDone(saved, paths.size)
        }
    }

    /** Ẩn kỷ niệm ngay; trả về trạng thái cũ để màn gốc cho phép hoàn tác. */
    fun delete(onDone: (previousState: Int?) -> Unit) {
        viewModelScope.launch { onDone(c.diaryRepository.markDeleted(id)) }
    }
}

@Composable
fun MemoryDetailScreen(
    id: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: (id: String, previousState: Int) -> Unit,
) {
    val vm = appViewModel(key = "memory-$id") { MemoryDetailViewModel(it, id) }
    val detail by vm.detail.collectAsStateWithLifecycle()
    val me by vm.userId.collectAsStateWithLifecycle()
    val visitNumber by vm.visitNumber.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    // giữ trang đang xem khi xoay màn hình
    var selectedPhoto by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    var showAllThumbs by remember { mutableStateOf(false) }
    var downloadMenu by remember { mutableStateOf(false) }
    var pendingDownload by remember { mutableStateOf<List<String?>?>(null) }

    fun startDownload(paths: List<String?>) {
        val name = detail?.placeName()?.filter { it.isLetterOrDigit() }?.take(20).orEmpty().ifEmpty { "kyniem" }
        vm.download(paths, name) { saved, total ->
            val message = when {
                saved == 0 -> "Ảnh chưa có trên máy. Hãy thử lại khi có mạng."
                saved < total -> "Đã lưu $saved/$total ảnh vào thư viện (Pictures/PlaceDiary)"
                else -> "Đã lưu $saved ảnh vào thư viện (Pictures/PlaceDiary)"
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    // Android 9 cần cấp quyền ghi bộ nhớ trước khi lưu ảnh; Android 10 trở lên không cần
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val paths = pendingDownload
        pendingDownload = null
        if (granted && paths != null) startDownload(paths)
        else Toast.makeText(context, "Cần cấp quyền lưu ảnh để tải về máy.", Toast.LENGTH_LONG).show()
    }
    fun requestDownload(paths: List<String?>) {
        val needsPermission = Build.VERSION.SDK_INT < 29 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDownload = paths
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            startDownload(paths)
        }
    }

    val item = detail
    val mine = item != null && item.checkIn.userId == me

    Box(Modifier.fillMaxSize()) {
    if (item != null) DiaryBackdrop(item.checkIn.id)
    ScreenColumn {
        PdTopBar("Chi tiết kỷ niệm", onBack = onBack, actions = {
            if (mine) {
                Box {
                    IconAction(R.drawable.ic_ellipsis, { menuOpen = true }, tint = TextPrimary)
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Sửa", style = PdText.Body) }, onClick = { menuOpen = false; onEdit(id) })
                        DropdownMenuItem(
                            text = { Text("Xóa", style = PdText.Body.copy(color = StatusDanger)) },
                            onClick = { menuOpen = false; confirmDelete = true },
                        )
                    }
                }
            }
        })

        if (item == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(R.drawable.ic_map_pin, "Không tìm thấy kỷ niệm", "Kỷ niệm này có thể đã bị xóa.")
            }
        } else {
            val photos = item.sortedPhotos
            val paths = photos.map { it.localPath }
            JournalBook(
                item = item,
                paths = paths,
                visitNumber = visitNumber,
                page = selectedPhoto,
                onPage = { selectedPhoto = it },
                onOpenMaps = { item.place?.let { openInMaps(context, it) } },
                onDownloadThis = { requestDownload(listOf(paths.getOrNull((selectedPhoto - 1).coerceAtLeast(0)))) },
                onDownloadAll = { requestDownload(paths) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )

            if (mine) {
                BottomActionBar {
                    PdButton("Sửa", { onEdit(id) }, Modifier.fillMaxWidth(), style = ButtonStyle.Outline)
                }
            }
        }
    }
    }

    if (confirmDelete) {
        PdDialog(
            iconRes = R.drawable.ic_trash_2,
            iconBackground = StatusDangerSoft,
            iconTint = StatusDanger,
            title = "Xóa kỷ niệm này?",
            message = "Ảnh, đánh giá và chi phí sẽ bị xóa khỏi nhật ký. Bạn có 5 giây để hoàn tác sau khi xóa.",
            primaryLabel = "Xóa kỷ niệm",
            primaryStyle = ButtonStyle.Danger,
            onPrimary = {
                confirmDelete = false
                vm.delete { previous -> if (previous != null) onDeleted(id, previous) else onBack() }
            },
            secondaryLabel = "Hủy",
            onSecondary = { confirmDelete = false },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun InfoRow(iconRes: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PdIcon(iconRes, tint = BrandPrimary, size = 20.dp)
        Text(text, style = PdText.Input.copy(color = TextPrimary))
    }
}

private val Moss = Color(0xFF649E51)
private val SkyBlueSoft = Color(0xFF99BBE0)
private val Backgrounds = listOf(R.drawable.bg_window, R.drawable.bg_lake, R.drawable.bg_stairs, R.drawable.bg_street, R.drawable.bg_village, R.drawable.bg_interlaken, R.drawable.bg_alps, R.drawable.bg_treestreet, R.drawable.bg_pergola, R.drawable.bg_wall, R.drawable.bg_cafe, R.drawable.bg_ginkgo, R.drawable.bg_arch, R.drawable.bg_greenwin, R.drawable.bg_plane)

/** Sao 4 cánh vẽ tay (doodle) như trang nhật ký mẫu. */
@Composable
private fun StarDoodle(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 22.dp, color: Color = TextPrimary) {
    Canvas(modifier.size(size)) {
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val r = this.size.minDimension / 2
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(c.x, c.y - r)
            quadraticTo(c.x, c.y, c.x + r, c.y)
            quadraticTo(c.x, c.y, c.x, c.y + r)
            quadraticTo(c.x, c.y, c.x - r, c.y)
            quadraticTo(c.x, c.y, c.x, c.y - r)
            close()
        }
        drawPath(path, color)
    }
}

/** Ảnh nền riêng của từng kỷ niệm, phủ kín cả màn hình (kể cả sau thanh tiêu đề). */
@Composable
private fun DiaryBackdrop(id: String) {
    val bg = remember(id) { Backgrounds[Math.floorMod(id.hashCode() * -1640531527, Backgrounds.size)] }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(
            Modifier.fillMaxSize().background(
                androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color.Transparent, Color(0x66102030))),
            ),
        )
    }
}

/**
 * Trang nhật ký lật trên nền ảnh phong cảnh, không có bìa và không bị cắt trong khung chữ nhật:
 * trang đang lật xoay quanh gáy bên trái (GPU, có phối cảnh) và lộ mặt sau giấy caro xanh lá.
 * Trang đầu là thông tin, các trang sau là ảnh.
 */
@Composable
private fun JournalBook(
    item: CheckInDetail,
    paths: List<String?>,
    visitNumber: Int,
    page: Int,
    onPage: (Int) -> Unit,
    onOpenMaps: () -> Unit,
    onDownloadThis: () -> Unit,
    onDownloadAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageCount = 1 + paths.size
    val scope = rememberCoroutineScope()
    var position by remember { mutableFloatStateOf(page.coerceIn(0, pageCount - 1).toFloat()) }
    var anim by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val current by remember { derivedStateOf { position.roundToInt().coerceIn(0, pageCount - 1) } }

    fun settle(target: Float) {
        anim?.cancel()
        val from = position
        anim = scope.launch {
            androidx.compose.animation.core.animate(
                from, target,
                animationSpec = androidx.compose.animation.core.tween(
                    run {
                    val n = kotlin.math.abs(target - from)
                    if (n <= 1f) (650 * n).toInt().coerceAtLeast(220) else (650 + 200 * (n - 1f)).toInt().coerceAtMost(1200)
                },
                    easing = androidx.compose.animation.core.FastOutSlowInEasing,
                ),
            ) { v, _ -> position = v }
            // chỉ báo trang cho màn cha khi đã dừng hẳn, tránh dựng lại cả màn hình giữa lúc đang lật
            onPage(target.roundToInt())
        }
    }

    Box(modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .pointerInput(pageCount) {
                    var lastDx = 0f
                    val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                    var startPos = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { anim?.cancel(); lastDx = 0f; tracker.resetTracking(); startPos = position },
                        onHorizontalDrag = { change, dx ->
                            tracker.addPosition(change.uptimeMillis, change.position)
                            change.consume(); lastDx = dx
                            position = (position - dx / (size.width * 0.75f)).coerceIn(0f, pageCount - 1f)
                        },
                        onDragEnd = {
                            val vx = tracker.calculateVelocity().x
                            val f = position - floor(position)
                            val target = when {
                                // vuốt nhanh: lật hẳn theo hướng vuốt, mỗi lần một trang
                                vx < -700f -> minOf(ceil(position), floor(startPos) + 1f)
                                vx > 700f -> maxOf(floor(position), ceil(startPos) - 1f)
                                lastDx < 0 -> if (f > 0.3f) ceil(position) else floor(position)
                                else -> if (f < 0.7f) floor(position) else ceil(position)
                            }
                            settle(target.coerceIn(0f, pageCount - 1f))
                        },
                        onDragCancel = { settle(position.roundToInt().toFloat()) },
                    )
                }
                .pointerInput(pageCount) {
                    detectTapGestures { o ->
                        val t = position.roundToInt()
                        settle((if (o.x > size.width * 0.35f) t + 1 else t - 1).coerceIn(0, pageCount - 1).toFloat())
                    }
                },
        ) {
            // Màn dọc: trang tỷ lệ 340 x 600. Màn ngang: trang cao hết màn hình, nội dung cuộn dọc bên trong.
            val landscape = maxWidth > maxHeight
            val pw: androidx.compose.ui.unit.Dp
            val ph: androidx.compose.ui.unit.Dp
            if (landscape) {
                pw = minOf(maxWidth - 120.dp, 560.dp)
                ph = maxHeight - 48.dp
            } else {
                pw = minOf(maxWidth - 80.dp, (maxHeight - 48.dp) * (340f / 600f))
                ph = pw * (600f / 340f)
            }
            Box(Modifier.align(Alignment.Center).padding(start = 26.dp, bottom = 14.dp).size(pw, ph)) {
                // gáy caro xanh lá: khi đã lật sang trang là giữ nguyên độ rộng (các tờ đã lật chồng bên trái), không co lại
                // (đọc position ở pha layout để không dựng lại cả khối mỗi khung hình khi lật)
                Box(
                    Modifier
                        .layout { measurable, constraints ->
                            val w = ((27f + 17f * position.coerceIn(0f, 1f)) * density).roundToInt()
                            val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(w, constraints.maxHeight))
                            layout(w, placeable.height) { placeable.place(-(w - 1.dp.roundToPx()), 0) }
                        }
                        .shadow(6.dp, RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp))
                        .clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp)),
                ) {
                    GinghamPage(gutter = false)
                    Box(
                        Modifier.align(Alignment.CenterEnd).width(8.dp).fillMaxHeight().background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Transparent, Color(0x4428323A))),
                        ),
                    )
                }
                for (p in (current - 1).coerceAtLeast(0)..(current + 2).coerceAtMost(pageCount - 1)) {
                    key(p) {
                    FlipPage(p, pageCount, { position }) {
                        if (p == 0) InfoPage(item, visitNumber, paths.isNotEmpty(), onOpenMaps, 1, pageCount)
                        else PhotoPage(paths[p - 1], p, paths.size, item.placeName(), p + 1, pageCount, onDownloadThis, onDownloadAll)
                    }
                    }
                }
            }
            // nhảy nhanh tới trang bất kỳ: chấm trang bấm được + nút về trang đầu
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pageCount) { i ->
                    Box(
                        Modifier.size(width = 22.dp, height = 36.dp).clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                        ) { settle(i.toFloat()) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(if (i == current) 10.dp else 7.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (i == current) Color.White else Color.White.copy(alpha = 0.55f)),
                        )
                    }
                }
            }
            if (current > 0) {
                Box(
                    Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 6.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                        .background(Color(0xFF2F2F2F).copy(alpha = 0.62f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), androidx.compose.foundation.shape.RoundedCornerShape(50))
                        .clickable { settle(0f) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text("« Trang đầu", style = PdText.CaptionSemiBold.copy(color = Color.White)) }
            }
        }
    }
}

/** Một tờ giấy: mặt trước là nội dung, mặt sau (lộ ra khi lật qua nửa vòng) là giấy caro xanh lá. */
@Composable
private fun FlipPage(p: Int, pageCount: Int, position: () -> Float, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().zIndex((pageCount - p).toFloat())) {
        // mặt sau
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val d = p - position()
                val ry = (d * 180f).coerceIn(-180f, 0f)
                transformOrigin = TransformOrigin(0f, 0.5f)
                cameraDistance = 16f * density
                rotationY = ry
                // giữ hiện sau khi lật xong: mặt sau là phần gáy caro đang nằm bên trái
                alpha = if (d < 0f && ry <= -90f) 1f else 0f
            }
            .drawWithContent {
                // nửa sau của cú lật: cắt dần mặt sau (từ mép xa gáy) về đúng bề rộng gáy, nên khi lật xong
                // nó trùng khít với gáy, không còn cảnh biến mất rồi gáy hiện lại
                val d = p - position()
                val t = ((-d - 0.5f) / 0.5f).coerceIn(0f, 1f)
                val spinePx = 44.dp.toPx()
                val w = size.width + (minOf(spinePx, size.width) - size.width) * t
                clipRect(0f, 0f, w, size.height) { this@drawWithContent.drawContent() }
            },
        ) {
            Box(Modifier.fillMaxSize().graphicsLayer { scaleX = -1f }) { GinghamPage() }
        }
        // mặt trước
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val d = p - position()
                    if (d <= 0f) {
                        val ry = (d * 180f).coerceAtLeast(-180f)
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = 16f * density
                        rotationY = ry
                        alpha = if (ry <= -90f) 0f else 1f
                    } else {
                        val s = 0.97f + 0.03f * (1f - d.coerceAtMost(1f))
                        scaleX = s; scaleY = s
                    }
                },
        ) {
            // Nội dung nằm trong lớp riêng không đọc trạng thái lật: GPU chỉ ghi nó một lần rồi
            // xoay/dịch lớp đó mỗi khung hình, không vẽ lại chữ, ảnh, giấy mỗi lần lật.
            Box(Modifier.fillMaxSize().graphicsLayer { }) { content() }
            // lớp bóng rẻ tiền: chỉ một hình chữ nhật đổi độ mờ
            Box(
                Modifier.fillMaxSize().drawBehind {
                    val d = p - position()
                    // trang đang lật tối dần khi dựng đứng; trang bên dưới được che bóng
                    if (d < 0f) drawRect(Color(0xFF1B2A38), alpha = (-d).coerceIn(0f, 0.5f) * 0.7f)
                    else if (d > 0f) drawRect(Color(0xFF1B2A38), alpha = d.coerceIn(0f, 1f) * 0.26f)
                },
            )
        }
    }
}

/** Mặt sau tờ giấy: caro xanh lá như trang trái của cuốn sổ mẫu. */
@Composable
private fun GinghamPage(gutter: Boolean = true) {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Color(0xFFF1F0DD))
        val cell = 26.dp.toPx()
        val band = Color(0xFF9DBB84).copy(alpha = 0.38f)
        var x = 0f
        while (x < size.width) { drawRect(band, Offset(x, 0f), androidx.compose.ui.geometry.Size(cell / 2, size.height)); x += cell }
        var y = 0f
        while (y < size.height) { drawRect(band, Offset(0f, y), androidx.compose.ui.geometry.Size(size.width, cell / 2)); y += cell }
        val gw = 46.dp.toPx()
        if (gutter) drawRect(
            androidx.compose.ui.graphics.Brush.horizontalGradient(
                0f to Color(0xFF28323A).copy(alpha = 0.45f), 1f to Color.Transparent, endX = gw,
            ),
            size = androidx.compose.ui.geometry.Size(gw, size.height),
        )
    }
}

@Composable
private fun PaperBg() {
    Image(painterResource(R.drawable.paper_plain), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    // gáy sổ đậm dần vào trong
    Canvas(Modifier.fillMaxSize()) {
        val gutter = 46.dp.toPx()
        drawRect(
            androidx.compose.ui.graphics.Brush.horizontalGradient(
                0f to Color(0xFF28323A).copy(alpha = 0.45f), 0.25f to Color(0xFF28323A).copy(alpha = 0.22f),
                0.6f to Color(0xFF28323A).copy(alpha = 0.06f), 1f to Color.Transparent, endX = gutter,
            ),
            size = androidx.compose.ui.geometry.Size(gutter, size.height),
        )
    }
}

@Composable
private fun PageFooter(pageNo: Int, pageCount: Int, modifier: Modifier = Modifier) {
    Text(
        "$pageNo / $pageCount",
        style = PdText.Caption.copy(color = TextSecondary.copy(alpha = 0.8f), fontSize = 11.sp),
        modifier = modifier,
    )
}

/** Dòng gạch đầu dòng có ô vuông nhỏ như danh sách việc cần làm. */
@Composable
private fun CheckLine(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(12.dp).border(1.2.dp, TextPrimary.copy(alpha = 0.8f), RoundedCornerShape(2.dp)))
        content()
    }
}

/** Trang đầu: giấy kem kẻ dòng mờ, tiêu đề tô xanh lá như bút dạ, danh sách có ô vuông, vài ngôi sao. */
@Composable
private fun InfoPage(item: CheckInDetail, visitNumber: Int, hasPhotos: Boolean, onOpenMaps: () -> Unit, pageNo: Int, pageCount: Int) {
    val ink = TextPrimary
    val script = PdText.Body.copy(fontFamily = Handwriting, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
    Box(Modifier.fillMaxSize()) {
        PaperBg()
        Row(Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 18.dp), verticalAlignment = Alignment.Top) {
            StarDoodle(Modifier.padding(top = 10.dp), size = 9.dp)
            StarDoodle(size = 22.dp)
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 32.dp, end = 20.dp, top = 24.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Text(
                "NHẬT KÝ · LẦN GHÉ THỨ $visitNumber",
                style = PdText.Caption.copy(color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.6.sp),
            )
            Text(
                item.placeName(),
                style = PdText.H1.copy(fontSize = 24.sp, lineHeight = 32.sp),
                modifier = Modifier.padding(end = 38.dp).drawBehind {
                    drawRoundRect(
                        Moss.copy(alpha = 0.5f),
                        topLeft = Offset(-6.dp.toPx(), size.height * 0.42f),
                        size = androidx.compose.ui.geometry.Size(size.width + 12.dp.toPx(), size.height * 0.5f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
                    )
                },
            )
            Text(Fmt.dateLong(item.checkIn.visitedAt), style = script.copy(fontSize = 14.sp, color = TextSecondary))

            Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CheckLine {
                    Text(
                        item.place?.address?.ifBlank { null } ?: item.areaText(),
                        style = script.copy(fontSize = 14.sp, color = ink),
                        modifier = Modifier.weight(1f).then(if (item.place != null) Modifier.clickable(onClick = onOpenMaps) else Modifier),
                    )
                }
                CheckLine {
                    // chip, sao và điểm xuống dòng nguyên khối khi trang hẹp, không bẻ chữ giữa chừng
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        PdChip(item.chipText(), item.chipKind())
                        StarRow(item.checkIn.rating, size = 16.dp)
                        Text(
                            Fmt.ratingText(item.checkIn.rating),
                            style = script.copy(fontSize = 13.sp, color = TextSecondary),
                            maxLines = 1, softWrap = false,
                        )
                    }
                }
                if (item.checkIn.cost > 0) CheckLine {
                    Text("Chi phí: ${Fmt.money(item.checkIn.cost)}", style = script.copy(fontSize = 14.sp, color = ink), modifier = Modifier.weight(1f))
                }
            }

            val note = item.checkIn.note
            Text(
                if (note.isNotBlank()) note else "Chưa viết gì cho chuyến đi này.",
                style = script.copy(fontSize = 15.sp, lineHeight = 30.sp, color = if (note.isNotBlank()) ink else TextSecondary),
                modifier = Modifier.padding(top = 6.dp).fillMaxWidth().drawBehind {
                    val step = 30.dp.toPx()
                    var y = step - 4.dp.toPx()
                    while (y < size.height + 2.dp.toPx()) {
                        drawLine(Color(0xFF8DA6B8).copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        y += step
                    }
                },
            )
            if (hasPhotos) {
                Text("Vuốt sang trái để lật trang ảnh  ➜", style = script.copy(fontSize = 12.sp, color = TextSecondary), modifier = Modifier.padding(top = 4.dp))
            }
        }
        PageFooter(pageNo, pageCount, Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
    }
}

/** Trang ảnh: ảnh giữ nguyên tỷ lệ gốc trong khung tem bưu điện; cuộn dọc được khi ảnh cao hơn trang. */
@Composable
private fun PhotoPage(
    path: String?,
    index: Int,
    total: Int,
    title: String,
    pageNo: Int,
    pageCount: Int,
    onDownloadThis: () -> Unit,
    onDownloadAll: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    // đọc kích thước ảnh ngoài luồng chính, để không khựng khi trang vừa được dựng trong lúc lật
    val ratio by androidx.compose.runtime.produceState(4f / 3f, path) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { photoAspect(path) } ?: (4f / 3f)
    }
    Box(Modifier.fillMaxSize()) {
        PaperBg()
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val viewport = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewport)
                    .padding(start = 34.dp, end = 22.dp, top = 34.dp, bottom = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // khung tem: viền xanh đen có răng cưa
                Box(
                    Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            // viền ảnh mờ dần vào giấy
                            val e = 16.dp.toPx(); val w = size.width; val h = size.height
                            val clear = Color.Transparent; val keep = Color.Black
                            val m = androidx.compose.ui.graphics.BlendMode.DstIn
                            drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(clear, keep), 0f, e), size = androidx.compose.ui.geometry.Size(e, h), blendMode = m)
                            drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(keep, clear), w - e, w), topLeft = Offset(w - e, 0f), size = androidx.compose.ui.geometry.Size(e, h), blendMode = m)
                            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(clear, keep), 0f, e), size = androidx.compose.ui.geometry.Size(w, e), blendMode = m)
                            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(keep, clear), h - e, h), topLeft = Offset(0f, h - e), size = androidx.compose.ui.geometry.Size(w, e), blendMode = m)
                        },
                ) {
                    PhotoThumb(path, Modifier.fillMaxWidth().aspectRatio(ratio), tintIndex = index, radius = 1.dp, iconSize = 32.dp)
                }
                Text(
                    "$title · ảnh $index/$total",
                    style = PdText.Body.copy(fontFamily = Handwriting, fontSize = 14.sp, color = TextSecondary),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }
        Row(Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp)) { StarDoodle(Modifier.padding(top = 8.dp), size = 8.dp); StarDoodle(size = 18.dp) }
        Box(Modifier.align(Alignment.TopStart).padding(start = 40.dp, top = 8.dp)) {
            Box(
                Modifier.size(34.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(0xFF2F2F2F).copy(alpha = 0.7f)).clickable { menu = true },
                contentAlignment = Alignment.Center,
            ) { PdIcon(R.drawable.ic_download, tint = Color.White, size = 18.dp) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Tải ảnh này về máy", style = PdText.Body) }, onClick = { menu = false; onDownloadThis() })
                if (total > 1) DropdownMenuItem(text = { Text("Tải tất cả $total ảnh", style = PdText.Body) }, onClick = { menu = false; onDownloadAll() })
            }
        }
        PageFooter(pageNo, pageCount, Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
    }
}

/** Tỷ lệ gốc (rộng/cao) của ảnh, có tính hướng xoay EXIF; null nếu chưa có file trên máy. */
private fun photoAspect(path: String?): Float? {
    val file = path?.let { java.io.File(it) }?.takeIf { it.exists() } ?: return null
    val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(file.path, opts)
    var w = opts.outWidth
    var h = opts.outHeight
    if (w <= 0 || h <= 0) return null
    val orientation = runCatching {
        androidx.exifinterface.media.ExifInterface(file.path)
            .getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION, 1)
    }.getOrDefault(1)
    if (orientation in 5..8) { val t = w; w = h; h = t }
    return w.toFloat() / h
}

/** Mở địa điểm trong Google Maps (hoặc trình duyệt nếu máy chưa cài Maps). */
private fun openInMaps(context: android.content.Context, place: PlaceEntity) {
    val query = if (place.latitude != null && place.longitude != null) {
        "${place.latitude},${place.longitude}"
    } else {
        Uri.encode("${place.name} ${place.address}".trim())
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$query"))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // Máy không có ứng dụng nào mở được liên kết: không có gì để làm
    }
}
