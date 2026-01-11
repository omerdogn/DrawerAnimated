package com.appventures.airlabmenu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(onBlankTapWhenOpen: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onBlankTapWhenOpen() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Anasayfa İçeriği", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Soldan çekmeciyi aç/kapat.")
        }
    }
}

@Composable
fun AboutScreen(onBlankTapWhenOpen: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onBlankTapWhenOpen() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) { Text("Hakkında Ekranı") }
}

@Composable
fun SettingsScreen(onBlankTapWhenOpen: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onBlankTapWhenOpen() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) { Text("Ayarlar Ekranı") }
}
