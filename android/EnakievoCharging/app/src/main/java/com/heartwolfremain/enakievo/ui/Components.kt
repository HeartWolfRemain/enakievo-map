package com.heartwolfremain.enakievo.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BorderAll
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartwolfremain.enakievo.data.Point
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AssetPhoto(
    asset: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    background: Color = Panel3
) {
    val context = LocalContext.current
    if (asset == null) {
        Box(modifier.background(background), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Storefront, contentDescription = null, tint = Muted2, modifier = Modifier.size(22.dp))
        }
        return
    }
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, asset) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(asset).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    Box(modifier.background(background)) {
        val bmp = bitmap
        if (bmp != null) {
            Image(bitmap = bmp, contentDescription = null, contentScale = contentScale, modifier = Modifier.matchParentSize())
        } else {
            Icon(
                Icons.Default.Storefront, contentDescription = null, tint = Muted2,
                modifier = Modifier.align(Alignment.Center).size(22.dp)
            )
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Магазин, улица, посёлок…"
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(placeholder, color = Muted2, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted2, modifier = Modifier.size(19.dp)) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Очистить", tint = Muted, modifier = Modifier.size(18.dp))
                }
            }
        },
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Amber.copy(alpha = .65f),
            unfocusedBorderColor = Line,
            focusedContainerColor = Panel2.copy(alpha = .96f),
            unfocusedContainerColor = Panel2.copy(alpha = .92f),
            cursorColor = Amber,
            focusedTextColor = TextMain,
            unfocusedTextColor = TextMain
        )
    )
}

private data class DistrictOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun FilterRow(
    district: String,
    onDistrict: (String) -> Unit,
    photoOnly: Boolean,
    onPhotoOnly: () -> Unit,
    counts: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        DistrictOption("all", "Все", Icons.Default.BorderAll),
        DistrictOption("center", "Центр", Icons.Default.LocationCity),
        DistrictOption("vatutino", "Ватутино", Icons.Default.Apartment),
        DistrictOption("filtr", "Фильтр", Icons.Default.Factory),
        DistrictOption("village", "Посёлки", Icons.Default.Park),
        DistrictOption("satellite", "Спутники", Icons.Default.Train)
    )
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(horizontal = 1.dp)
    ) {
        items(options) { opt ->
            val selected = district == opt.key
            FilterChip(
                selected = selected,
                onClick = { onDistrict(opt.key) },
                label = {
                    Text(
                        "${opt.label} ${counts[opt.key] ?: 0}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                leadingIcon = {
                    Icon(opt.icon, contentDescription = null, modifier = Modifier.size(13.dp))
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (selected) Amber.copy(alpha = .55f) else Line),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Panel2.copy(alpha = .92f),
                    labelColor = Muted,
                    iconColor = Muted,
                    selectedContainerColor = Color(0xFF3A2C12),
                    selectedLabelColor = Amber,
                    selectedLeadingIconColor = Amber
                )
            )
        }
        item {
            FilterChip(
                selected = photoOnly,
                onClick = onPhotoOnly,
                label = { Text("С фото ${counts["photos"] ?: 0}", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                leadingIcon = { Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(13.dp)) },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (photoOnly) Green.copy(alpha = .55f) else Line),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Panel2.copy(alpha = .92f),
                    labelColor = Muted,
                    iconColor = Muted,
                    selectedContainerColor = Color(0xFF163224),
                    selectedLabelColor = Green,
                    selectedLeadingIconColor = Green
                )
            )
        }
    }
}

@Composable
fun PointCard(
    point: Point,
    distance: String?,
    selected: Boolean,
    onClick: () -> Unit,
    onRoute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Amber.copy(alpha = .075f) else Color.White.copy(alpha = .035f)
        ),
        border = BorderStroke(1.dp, if (selected) Amber.copy(alpha = .35f) else Color.Transparent)
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.Top) {
            AssetPhoto(point.photoAsset, Modifier.size(66.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        point.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(7.dp))
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(districtColor(point.district)))
                }
                Spacer(Modifier.height(3.dp))
                Text(point.address, color = Muted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${point.settlement} · ${point.districtLabel}",
                    color = Muted2, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (distance != null) {
                        Text(distance, color = Amber, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                    }
                    TextButton(
                        onClick = onRoute,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Маршрут", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = Amber,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .035f)),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun LinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = .04f))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Amber, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(9.dp))
        Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text(subtitle, color = Muted2, fontSize = 10.sp)
    }
}

@Composable
fun PhotoCaptionGradient(modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            Brush.verticalGradient(
                0f to Color.Transparent,
                .55f to Color.Transparent,
                1f to Background.copy(alpha = .92f)
            )
        )
    )
}
