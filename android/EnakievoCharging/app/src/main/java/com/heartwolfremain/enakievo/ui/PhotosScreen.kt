package com.heartwolfremain.enakievo.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.heartwolfremain.enakievo.data.Point

@Composable
fun PhotosScreen(points: List<Point>, modifier: Modifier = Modifier) {
    val photos = remember(points) { points.filter { it.photo != null } }
    var openIndex by remember { mutableStateOf<Int?>(null) }

    Column(modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Фото", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${photos.size} фото-подтверждений «Пункт зарядки телефонов»",
                color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp)
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(photos, key = { _, p -> p.id }) { index, p ->
                Card(
                    onClick = { openIndex = index },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel3),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Line)
                ) {
                    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                        AssetPhoto(p.photoAsset, Modifier.fillMaxSize())
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    0f to androidx.compose.ui.graphics.Color.Transparent,
                                    .55f to androidx.compose.ui.graphics.Color.Transparent,
                                    1f to Background.copy(alpha = .94f)
                                )
                            )
                        )
                        Column(
                            Modifier.align(Alignment.BottomStart).padding(9.dp)
                        ) {
                            Text(
                                p.name, fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                p.address, color = Muted, fontSize = 9.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(7.dp)
                                .size(24.dp).background(Background.copy(alpha = .65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Green, modifier = Modifier.size(11.dp))
                        }
                    }
                }
            }
        }
    }

    val current = openIndex
    if (current != null) {
        val p = photos[current]
        Dialog(
            onDismissRequest = { openIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(Modifier.fillMaxSize().background(Background)) {
                Column(Modifier.fillMaxSize().padding(14.dp).navigationBarsPadding().padding(bottom = 26.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${current + 1} / ${photos.size}", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { openIndex = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = TextMain)
                        }
                    }
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Crossfade(targetState = current, label = "photo") { idx ->
                            AssetPhoto(
                                photos[idx].photoAsset,
                                Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                                background = Background
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = Panel.copy(alpha = .8f)) {
                                IconButton(onClick = { openIndex = (current - 1 + photos.size) % photos.size }) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "Предыдущее", tint = TextMain)
                                }
                            }
                            Surface(shape = CircleShape, color = Panel.copy(alpha = .8f)) {
                                IconButton(onClick = { openIndex = (current + 1) % photos.size }) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "Следующее", tint = TextMain)
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${p.address} · ${p.settlement}", color = Muted, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}
