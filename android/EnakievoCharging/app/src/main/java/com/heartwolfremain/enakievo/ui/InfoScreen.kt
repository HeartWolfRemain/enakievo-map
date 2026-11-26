package com.heartwolfremain.enakievo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartwolfremain.enakievo.BuildConfig

const val APP_VERSION = "1.0.0"
const val RELEASES_URL = "https://github.com/HeartWolfRemain/enakievo-map/releases/latest"
const val REPO_URL = "https://github.com/HeartWolfRemain/enakievo-map"
const val PAGES_URL = "https://heartwolfremain.github.io/enakievo-map/"

@Composable
fun InfoScreen(pointsCount: Int, photosCount: Int, modifier: Modifier = Modifier, onOpenUrl: (String) -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Инфо", style = MaterialTheme.typography.headlineLarge)
                Text("Енакиево и городской округ", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard("$pointsCount", "торговых точек", Modifier.weight(1f))
                StatCard("$photosCount", "фото-подтверждений", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard("9", "новых адресов", Modifier.weight(1f))
                StatCard("5", "районов и посёлков", Modifier.weight(1f))
            }
        }
        item {
            InfoCard(
                title = "Проверяйте на месте",
                icon = Icons.Default.Warning,
                accent = Amber
            ) {
                Text(
                    "Координаты получены геокодированием Яндекс.Карт и сверены с OSM, где это возможно. " +
                        "Точность — уровень дома или участка, но не гарантируется.",
                    color = Muted, fontSize = 11.5.sp
                )
            }
        }
        item {
            InfoCard(title = "Карты и данные", icon = Icons.Default.Layers) {
                Text(
                    "По умолчанию — OpenStreetMap. Дополнительно: подробная HOT, рельеф OpenTopoMap, " +
                        "спутник Esri и гибрид с подписями. Слой меняется кнопкой «Слои» на карте.",
                    color = Muted, fontSize = 11.5.sp
                )
                Spacer(Modifier.height(9.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinkRow(Icons.Default.Map, "OpenStreetMap", "ODbL") { onOpenUrl("https://www.openstreetmap.org/copyright") }
                    LinkRow(Icons.Default.Terrain, "OpenTopoMap", "CC-BY-SA") { onOpenUrl("https://opentopomap.org") }
                    LinkRow(Icons.Default.Public, "Esri World Imagery", "спутник") {
                        onOpenUrl("https://www.esri.com/en-us/arcgis/products/arcgis-world-imagery")
                    }
                }
            }
        }
        item {
            InfoCard(title = "Приложение и исходники", icon = Icons.Default.PhoneAndroid) {
                Text(
                    "Это нативное Android-приложение на Kotlin: карта, поиск, фильтры, фото, " +
                        "расстояния и маршруты к точке.",
                    color = Muted, fontSize = 11.5.sp
                )
                Spacer(Modifier.height(9.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinkRow(Icons.Default.Download, "Скачать обновление APK", "GitHub") { onOpenUrl(RELEASES_URL) }
                    LinkRow(Icons.Default.OpenInNew, "Исходный код", "Kotlin") { onOpenUrl(REPO_URL) }
                    LinkRow(Icons.Default.Language, "Веб-версия карты", "сайт") { onOpenUrl(PAGES_URL) }
                }
            }
        }
        item {
            InfoCard(title = "О проекте", icon = Icons.Default.Public) {
                Text(
                    "Список адресов — официальное сообщение городского округа Енакиево. " +
                        "Веб-версия: heartwolfremain.github.io/enakievo-map. " +
                        "Версия приложения ${BuildConfig.VERSION_NAME}.",
                    color = Muted, fontSize = 11.5.sp
                )
            }
        }
        item {
            Text(
                "Сделано для жителей Енакиево · 2026",
                color = Muted2, fontSize = 10.5.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .045f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(value, color = Amber, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text(label, color = Muted, fontSize = 10.5.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

