package com.appventures.airlabmenu

import android.annotation.SuppressLint
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.appventures.airlabmenu.ui.theme.AirlabMenuTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParallaxDrawerApp(
    viewModel: DrawerViewModel = viewModel()
) {
    val ui by viewModel.uiState.collectAsState()

    // —— Görsel ayarlar —— //
    val drawerWidth: Dp = 280.dp
    val targetScale = 0.780f
    val translateFactor = 0.80f
    val scrimMax = 3.0f
    val cornerMax = 24.dp
    val elevMax = 8.dp
    val tiltMaxDeg = -6f
    val dropDp = 70.dp

    // metin boyutları
    val userNameSizeSp = 18.sp
    val roleSizeSp = 16.sp
    val itemTextSizeSp = 14.sp

    // eğriler
    val progressEasing: Easing = CubicBezierEasing(0.20f, 0.00f, 0.00f, 1.00f)
    val snapEasing: Easing = CubicBezierEasing(0.17f, 0.67f, 0.30f, 1.00f)

    val drawerWidthPx = with(LocalDensity.current) { drawerWidth.toPx() }
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(ui.isOpen, drawerWidthPx) {
        offset.animateTo(if (ui.isOpen) drawerWidthPx else 0f, tween(320, easing = snapEasing))
    }

    val p = progressEasing.transform((offset.value / drawerWidthPx).coerceIn(0f, 1f))

    val contentScale = lerp(1f, targetScale, p)
    val contentTx = lerp(0f, drawerWidthPx * translateFactor, p)
    val contentTy = lerp(0f, with(LocalDensity.current) { dropDp.toPx() }, p)
    val corner = lerp(0.dp, cornerMax, p)
    val elevation = lerp(0.dp, elevMax, p)
    val scrimAlpha = lerp(0f, scrimMax, p)
    val tilt = lerp(0f, tiltMaxDeg, p)

    val gradTop = Color(0xFFC05C2E)
    val gradBottom = Color(0xFF231517)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // SOL DRAWER
        Surface(
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .offset { IntOffset((offset.value - drawerWidthPx).roundToInt(), 0) }
                .zIndex(12f),
            color = Color.Transparent
        ) {
            DrawerSheet(
                items = ui.items,
                selectedId = ui.selectedItemId,
                onSelect = { id -> viewModel.dispatch(DrawerAction.SelectItem(id)) },
                onClose = null,
                gradTop = gradTop,
                gradBottom = gradBottom,
                userNameSizeSp = userNameSizeSp,
                roleSizeSp = roleSizeSp,
                itemTextSizeSp = itemTextSizeSp
            )
        }

        // SCRIM
        if (scrimAlpha > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                gradTop.copy(alpha = 0.78f * scrimAlpha),
                                gradBottom.copy(alpha = 0.90f * scrimAlpha)
                            )
                        )
                    )
                    .zIndex(1f)
                    .pointerInput(Unit) {
                        detectTapOrHorizontalDrag(
                            onTap = { viewModel.dispatch(DrawerAction.Close) },
                            onDrag = { dx, _ -> scope.launch { dragBy(offset, dx, drawerWidthPx) } },
                            onDragEnd = { _, v -> scope.launch { settleWithVelocity(offset, drawerWidthPx, v, ui.isOpen, viewModel) } }
                        )
                    }
            )
        }

        // KART + X
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = contentTx
                    translationY = contentTy
                    scaleX = contentScale
                    scaleY = contentScale
                    rotationY = tilt
                    cameraDistance = 12_000f
                }
                .padding(15.dp)
                .zIndex(3f)
        ) {
            // Kart
            Surface(
                modifier = Modifier
                    .matchParentSize()
                    .shadow(elevation, RoundedCornerShape(corner), clip = false)
                    .clip(RoundedCornerShape(corner))
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(drawerWidthPx) {
                        detectTapOrHorizontalDrag(
                            onTap = { if (ui.isOpen) viewModel.dispatch(DrawerAction.Close) },
                            onDrag = { dx, _ -> scope.launch { dragBy(offset, dx, drawerWidthPx) } },
                            onDragEnd = { _, v -> scope.launch { settleWithVelocity(offset, drawerWidthPx, v, ui.isOpen, viewModel) } }
                        )
                    },
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(ui.selectedItem.title) },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.dispatch(DrawerAction.Toggle) }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Menü")
                                }
                            }
                        )
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize()) {
                        when (ui.selectedItemId) {
                            "dashboard" -> HomeScreen { if (ui.isOpen) viewModel.dispatch(DrawerAction.Close) }
                            "analytics" -> AboutScreen { if (ui.isOpen) viewModel.dispatch(DrawerAction.Close) }
                            else -> SettingsScreen { if (ui.isOpen) viewModel.dispatch(DrawerAction.Close) }
                        }
                    }
                }
            }

            // X — KARTIN SOL ÜSTÜ (drawer açıkken görünür)
            if (ui.isOpen) {
                Surface(
                    onClick = { viewModel.dispatch(DrawerAction.Close) },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)   // sol üst
                        .padding(20.dp)              // kartın iç kenar boşluğu
                        .size(36.dp)
                        .zIndex(10f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

/* ================= Helpers ================= */

private suspend fun PointerInputScope.detectTapOrHorizontalDrag(
    onTap: () -> Unit,
    onDrag: (dx: Float, velocityX: Float) -> Unit,
    onDragEnd: (totalDx: Float, velocityX: Float) -> Unit
) = coroutineScope {
    var totalDx = 0f
    val velocity = VelocityTracker()
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent()
            var isDrag = false
            totalDx = 0f
            velocity.resetTracking()

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull() ?: break
                val dx = change.position.x - change.previousPosition.x
                val dy = change.position.y - change.previousPosition.y
                velocity.addPosition(change.uptimeMillis, change.position)

                if (!isDrag && abs(dx) > abs(dy) && abs(dx) > 2f) isDrag = true

                if (isDrag) {
                    change.consume()
                    totalDx += dx
                    onDrag(dx, velocity.calculateVelocity().x)
                }

                if (change.changedToUp()) break
            }

            val v = velocity.calculateVelocity().x
            if (isDrag) onDragEnd(totalDx, v) else onTap()
        }
    }
}

private suspend fun dragBy(anim: Animatable<Float, AnimationVector1D>, dx: Float, width: Float) {
    anim.snapTo((anim.value + dx).coerceIn(0f, width))
}

private suspend fun settleWithVelocity(
    anim: Animatable<Float, AnimationVector1D>,
    width: Float,
    velocityX: Float,
    isOpenNow: Boolean,
    viewModel: DrawerViewModel
) {
    val flingOpen = 900f
    val flingClose = -900f
    val shouldOpen = when {
        velocityX > flingOpen -> true
        velocityX < flingClose -> false
        else -> anim.value > width * 0.5f
    }
    anim.animateTo(if (shouldOpen) width else 0f, tween(280, easing = CubicBezierEasing(0.20f, 0.00f, 0.00f, 1.00f)))
    viewModel.dispatch(if (shouldOpen) DrawerAction.Open else DrawerAction.Close)
}

private fun lerp(start: Float, stop: Float, f: Float) = start + (stop - start) * f
private fun lerp(start: Dp, stop: Dp, f: Float): Dp = start + (stop - start) * f

/* ================= Drawer UI ================= */

@Composable
private fun DrawerSheet(
    items: List<DrawerItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onClose: (() -> Unit)?,
    gradTop: Color,
    gradBottom: Color,
    userNameSizeSp: androidx.compose.ui.unit.TextUnit,
    roleSizeSp: androidx.compose.ui.unit.TextUnit,
    itemTextSizeSp: androidx.compose.ui.unit.TextUnit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(gradTop, gradBottom)))
            .padding(horizontal = 24.dp)
    ) {
        onClose?.let {
            Surface(
                onClick = it,
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp)
            ) { Icon(Icons.Outlined.Close, "Kapat", tint = Color.White, modifier = Modifier.padding(10.dp)) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 132.dp, bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Adem Atmaca", color = Color.White,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = userNameSizeSp))
                    Text("Admin", color = Color.White.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = roleSizeSp))
                }
            }

            items.take(5).forEach {
                DrawerRow(it.icon, it.title, it.id == selectedId, { onSelect(it.id) }, itemTextSizeSp)
            }

            Spacer(Modifier.height(150.dp))
            Divider(color = Color.White.copy(alpha = 0.18f))
            Spacer(Modifier.height(18.dp))

            items.drop(5).forEach {
                DrawerRow(it.icon, it.title, it.id == selectedId, { onSelect(it.id) }, itemTextSizeSp)
            }
        }
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    textSize: androidx.compose.ui.unit.TextUnit
) {
    val shape = RoundedCornerShape(12.dp)
    val bg = Color.White.copy(alpha = 0.09f)
    val border = Color.White.copy(alpha = 0.32f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .width(165.dp)
            .height(52.dp)
            .clip(shape)
            .background(if (selected) bg else Color.Transparent)
            .then(if (selected) Modifier.border(BorderStroke(1.4.dp, border), shape) else Modifier)
            .padding(horizontal = 18.dp)
            .clickable { onClick() }
    ) {
        Icon(icon, contentDescription = label,
            tint = Color.White.copy(alpha = if (selected) 0.96f else 0.90f),
            modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(18.dp))
        Text(label, color = Color.White.copy(alpha = if (selected) 0.96f else 0.90f),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = textSize))
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Airlab Parallax Drawer"
)
@Composable
private fun Preview_AirlabDrawer() {
    AirlabMenuTheme {
        ParallaxDrawerApp()
    }
}