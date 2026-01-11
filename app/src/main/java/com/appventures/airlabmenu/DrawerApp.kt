package com.appventures.airlabmenu

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerApp(
    viewModel: DrawerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(
        if (uiState.isOpen) DrawerValue.Open else DrawerValue.Closed
    )

    // VM -> DrawerState
    LaunchedEffect(uiState.isOpen) {
        if (uiState.isOpen && drawerState.currentValue != DrawerValue.Open) drawerState.open()
        else if (!uiState.isOpen && drawerState.currentValue != DrawerValue.Closed) drawerState.close()
    }

    // DrawerState -> VM
    LaunchedEffect(drawerState) {
        snapshotFlow { drawerState.currentValue }
            .distinctUntilChanged()
            .collectLatest { value ->
                when (value) {
                    DrawerValue.Open -> if (!uiState.isOpen) viewModel.dispatch(DrawerAction.Open)
                    DrawerValue.Closed -> if (uiState.isOpen) viewModel.dispatch(DrawerAction.Close)
                }
            }
    }

    // Arka ekran küçülme animasyonu
    val targetScale = if (uiState.isOpen) 0.86f else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "contentScale"
    )
    val cornerRadius = if (uiState.isOpen) 12.dp else 0.dp
    val elevation = if (uiState.isOpen) 12.dp else 0.dp

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(Modifier.width(300.dp)) {
                DrawerHeader()
                Spacer(Modifier.height(4.dp))
                uiState.items.forEach { item ->
                    val selected = item.id == uiState.selectedItemId
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = selected,
                        onClick = { viewModel.dispatch(DrawerAction.SelectItem(item.id)) },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(uiState.selectedItem.title) },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.dispatch(DrawerAction.Toggle) }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menüyü Aç/Kapat")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .then(
                        Modifier
                            .padding(8.dp)
                            .shadow(elevation, RoundedCornerShape(cornerRadius))
                            .clip(RoundedCornerShape(cornerRadius))
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            ) {
                ScreenContent(
                    selectedId = uiState.selectedItemId,
                    onBlankTapWhenOpen = {
                        if (uiState.isOpen) viewModel.dispatch(DrawerAction.Close)
                    }
                )
            }
        }
    }
}

@Composable
private fun DrawerHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Uygulama Adı", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Kullanıcı Adı", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ScreenContent(
    selectedId: String,
    onBlankTapWhenOpen: () -> Unit
) {
    when (selectedId) {
        "home" -> HomeScreen(onBlankTapWhenOpen)      // ✅ sadece lambda
        "profile" -> AboutScreen(onBlankTapWhenOpen)
        "settings" -> SettingsScreen(onBlankTapWhenOpen)
        else -> HomeScreen(onBlankTapWhenOpen)
    }
}
