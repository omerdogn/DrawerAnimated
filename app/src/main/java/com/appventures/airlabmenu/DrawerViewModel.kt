package com.appventures.airlabmenu

import androidx.lifecycle.ViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class DrawerItem(val id: String, val title: String, val icon: ImageVector)

data class DrawerUiState(
    val isOpen: Boolean = false,
    val items: List<DrawerItem> = listOf(
        DrawerItem("dashboard", "Dashboard", Icons.Outlined.Apps),
        DrawerItem("analytics", "Analizler", Icons.Outlined.Bolt),
        DrawerItem("reports", "Raporlar", Icons.Outlined.FolderOpen),
        DrawerItem("maintenance", "Bakım", Icons.Outlined.Build),
        DrawerItem("notifications", "Bildirimler", Icons.Outlined.Notifications),
        DrawerItem("support", "Yardım & Destek", Icons.Outlined.HeadsetMic),
        DrawerItem("settings", "Ayarlar", Icons.Outlined.Settings),
        DrawerItem("logout", "Çıkış Yap", Icons.Outlined.Logout),
    ),
    val selectedItemId: String = "dashboard"
) {
    val selectedItem: DrawerItem get() = items.first { it.id == selectedItemId }
}

sealed interface DrawerAction {
    data object Open : DrawerAction
    data object Close : DrawerAction
    data object Toggle : DrawerAction
    data class SelectItem(val id: String) : DrawerAction
}

class DrawerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DrawerUiState())
    val uiState: StateFlow<DrawerUiState> = _uiState

    fun dispatch(action: DrawerAction) {
        when (action) {
            DrawerAction.Open -> _uiState.update { it.copy(isOpen = true) }
            DrawerAction.Close -> _uiState.update { it.copy(isOpen = false) }
            DrawerAction.Toggle -> _uiState.update { it.copy(isOpen = !it.isOpen) }
            is DrawerAction.SelectItem -> _uiState.update { it.copy(selectedItemId = action.id, isOpen = false) }
        }
    }
}
