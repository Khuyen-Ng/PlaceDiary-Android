package com.placediary.data.repository

import com.placediary.data.local.AppDatabase
import com.placediary.data.local.NotificationEntity
import com.placediary.data.remote.RemoteDataSource
import com.placediary.data.safeCall
import kotlinx.coroutines.flow.Flow

class NotificationRepository(
    private val db: AppDatabase,
    private val remote: RemoteDataSource,
) {
    private val dao get() = db.notificationDao()

    fun notifications(userId: String): Flow<List<NotificationEntity>> = dao.observeAll(userId)

    suspend fun unreadSince(userId: String, sinceMillis: Long): List<NotificationEntity> =
        dao.getUnreadSince(userId, sinceMillis)

    fun unreadCount(userId: String): Flow<Int> = dao.observeUnreadCount(userId)

    /** Đánh dấu đã đọc trên máy ngay; đồng bộ lên máy chủ khi có thể. */
    suspend fun markRead(notification: NotificationEntity) {
        if (notification.isRead) return
        dao.markRead(notification.id)
        safeCall { remote.markNotificationRead(notification.id) }
    }

    suspend fun markAllRead(userId: String) {
        dao.markAllRead(userId)
        safeCall { remote.markAllNotificationsRead(userId) }
    }
}
