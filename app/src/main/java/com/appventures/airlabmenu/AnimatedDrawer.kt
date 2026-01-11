package com.appventures.airlabmenu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnimatedDrawer(isDrawerOpen: State<Boolean>) {
    AnimatedVisibility(
        visible = isDrawerOpen.value,
        enter = slideInHorizontally(initialOffsetX = { -it }),
        exit = slideOutHorizontally(targetOffsetX = { -it })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f)) // Siyah arka plan
        ) {
            // Drawer içeriği burada olacak (menü öğeleri vb.)
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Dashboard", color = Color.White, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Inverter", color = Color.White, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Reports", color = Color.White, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

