package com.astrasos.police.ui.notifications

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.data.local.AppDatabase
import com.astrasos.police.data.local.NotificationEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).notificationDao()

    val notifications: StateFlow<List<NotificationEntity>> = dao.getAllNotifications()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val unreadCount: StateFlow<Int> = dao.getUnreadCount()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun markRead(id: String) {
        viewModelScope.launch {
            dao.markRead(id)
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            dao.markAllRead()
        }
    }

    fun dismiss(id: String) {
        viewModelScope.launch {
            dao.delete(id)
        }
    }
}
