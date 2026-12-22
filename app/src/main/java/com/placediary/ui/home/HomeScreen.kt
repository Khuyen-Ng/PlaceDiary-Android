package com.placediary.ui.home

import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewModelScope
import com.placediary.AppContainer
import com.placediary.R
import com.placediary.data.local.CheckInDetail
import com.placediary.data.local.ProfileEntity
import com.placediary.ui.Fmt
import com.placediary.ui.appViewModel
import com.placediary.ui.areaText
import com.placediary.ui.chipKind
import com.placediary.ui.chipText
import com.placediary.ui.components.Avatar
import com.placediary.ui.components.EmptyState
import com.placediary.ui.components.IconAction
import com.placediary.ui.components.MemoryRow
import com.placediary.ui.components.PdCard
import com.placediary.ui.components.StampBadge
import com.placediary.ui.components.TapeStrip
import com.placediary.ui.components.PdIcon
import com.placediary.ui.components.ScreenColumn
import com.placediary.ui.components.SectionHeader
import com.placediary.ui.firstPhotoPath
import com.placediary.ui.isPendingSync
import com.placediary.ui.placeName
import com.placediary.ui.theme.BrandPrimary
import com.placediary.ui.theme.BrandPrimaryDark
import com.placediary.ui.theme.PdText
import com.placediary.ui.theme.StatusDanger
import com.placediary.ui.theme.TextOnPrimary
import com.placediary.ui.theme.TextSecondary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val c: AppContainer) : ViewModel() {
    private val userId = c.sessionStore.userId.filterNotNull()

    private fun <T> kotlinx.coroutines.flow.Flow<T>.state(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    val profile: StateFlow<ProfileEntity?> = userId.flatMapLatest { c.profileRepository.profile(it) }.state(null)
    val recent: StateFlow<List<CheckInDetail>?> =
        userId.flatMapLatest { c.diaryRepository.recent(it, 3) }.state(null)
    val placeCount: StateFlow<Int> = userId.flatMapLatest { c.diaryRepository.placeCount(it) }.state(0)
    val visitCount: StateFlow<Int> = userId.flatMapLatest { c.diaryRepository.visitCount(it) }.state(0)
    val monthCost: StateFlow<Long> =
        userId.flatMapLatest { c.diaryRepository.costInMonth(it, YearMonth.now()) }.state(0L)
    val hasUnread: StateFlow<Boolean> =
        userId.flatMapLatest { c.notificationRepository.unreadCount(it) }.map { it > 0 }.state(false)

    /** Mở app / quay lại Home: đồng bộ, và gợi ý check-in nếu người dùng đang ở gần một quán. */
    fun refresh() {
        c.syncScheduler.schedule()
        viewModelScope.launch { suggestNearbyPlace() }
    }

    private suspend fun suggestNearbyPlace() {
        val id = c.sessionStore.currentUserId() ?: return
        val settings = c.profileRepository.settings(id).first()
        if (settings?.checkInReminder == false) return
        val here = c.locationProvider.current() ?: return
        val nearest = c.placeSearch.nearby(here.latitude, here.longitude).getOrNull()
            ?.firstOrNull { (it.distanceMeters ?: Int.MAX_VALUE) <= ARRIVED_RADIUS_M } ?: return
        c.notificationRepository.suggestCheckIn(id, nearest.toEntity())
    }

    private companion object {
        const val ARRIVED_RADIUS_M = 60
    }
}

@Composable
fun HomeScreen(
    onCheckIn: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenMemory: (String) -> Unit,
) {
    val vm = appViewModel { HomeViewModel(it) }
    val profile by vm.profile.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val places by vm.placeCount.collectAsStateWithLifecycle()
    val visits by vm.visitCount.collectAsStateWithLifecycle()
    val cost by vm.monthCost.collectAsStateWithLifecycle()
    val hasUnread by vm.hasUnread.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    ScreenColumn {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp)).background(com.placediary.ui.theme.SkyBlue.copy(alpha = 0.72f)).border(1.dp, com.placediary.ui.theme.GlassBorder, androidx.compose.foundation.shape.RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Xin chào, người đi tìm kỷ niệm", style = PdText.Caption.copy(color = Color.White.copy(alpha = 0.9f)))
                    Text(profile?.fullName?.ifBlank { null } ?: "Bạn", style = PdText.H2.copy(color = Color.White), maxLines = 1)
                }
                Box {
                    IconAction(R.drawable.ic_bell, onOpenNotifications, tint = Color.White)
                    if (hasUnread) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 9.dp).size(8.dp)
                                .clip(CircleShape).background(StatusDanger),
                        )
                    }
                }
                Box(Modifier.padding(start = 4.dp).clip(CircleShape).clickable(onClick = onOpenProfile)) {
                    Avatar(profile?.fullName.orEmpty().ifBlank { "Bạn" }, profile?.avatarUrl)
                }
            }

            CheckInCta(onCheckIn)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(R.drawable.ic_map_pin, places.toString(), "Địa điểm", Modifier.weight(1f))
                StatCard(R.drawable.ic_ticket, visits.toString(), "Lượt ghé", Modifier.weight(1f))
                StatCard(R.drawable.ic_wallet, Fmt.moneyShort(cost), "Chi phí T${YearMonth.now().monthValue}", Modifier.weight(1f))
            }

            SectionHeader("Kỷ niệm gần đây", Modifier.padding(top = 4.dp), "Xem tất cả", onOpenJournal)

            when {
                recent == null -> Unit
                recent!!.isEmpty() -> PdCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        R.drawable.ic_map_pin,
                        "Chưa có kỷ niệm nào",
                        "Check-in nơi bạn vừa ghé để bắt đầu nhật ký của mình.",
                        Modifier.padding(vertical = 24.dp),
                    )
                }
                else -> recent!!.forEachIndexed { index, item ->
                    MemoryRow(
                        title = item.placeName(),
                        chipText = item.chipText(),
                        chipKind = item.chipKind(),
                        dateText = Fmt.date(item.checkIn.visitedAt),
                        rating = item.checkIn.rating,
                        subText = if (item.isPendingSync()) "Chờ đồng bộ" else item.areaText(),
                        photoPath = item.firstPhotoPath(),
                        tintIndex = index,
                        onClick = { onOpenMemory(item.checkIn.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckInCta(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        androidx.compose.foundation.Image(
            painterResource(R.drawable.photo_alley),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            Modifier.matchParentSize().background(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(BrandPrimaryDark.copy(alpha = 0.92f), BrandPrimaryDark.copy(alpha = 0.55f)),
                ),
            ),
        )
        Row(
            Modifier.matchParentSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StampBadge(R.drawable.ic_map_pin, size = 52.dp, tint = TextOnPrimary, angle = -8f)
            Column(Modifier.weight(1f)) {
                Text("Check-in", style = PdText.H1.copy(color = TextOnPrimary))
                Text("Lưu lại nơi bạn đang ở ngay bây giờ", style = PdText.Caption.copy(color = TextOnPrimary))
            }
            PdIcon(R.drawable.ic_plane, tint = TextOnPrimary.copy(alpha = 0.85f), size = 28.dp)
        }
    }
}

@Composable
private fun StatCard(iconRes: Int, value: String, label: String, modifier: Modifier = Modifier) {
    PdCard(modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            PdIcon(iconRes, tint = BrandPrimary, size = 18.dp)
            Text(value, style = PdText.DisplayNumber.copy(color = BrandPrimaryDark), maxLines = 1)
            Text(label, style = PdText.Caption.copy(color = TextSecondary), maxLines = 1, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
