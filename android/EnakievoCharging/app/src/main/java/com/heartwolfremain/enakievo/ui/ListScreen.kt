package com.heartwolfremain.enakievo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartwolfremain.enakievo.data.Point
import com.heartwolfremain.enakievo.util.distanceMeters
import com.heartwolfremain.enakievo.util.formatDistance

@Composable
fun ListScreen(
    filtered: List<Point>,
    total: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    district: String,
    onDistrict: (String) -> Unit,
    photoOnly: Boolean,
    onPhotoOnly: () -> Unit,
    counts: Map<String, Int>,
    sortByDistance: Boolean,
    hasLocation: Boolean,
    onSortToggle: () -> Unit,
    userLat: Double?,
    userLon: Double?,
    selectedId: String?,
    onOpen: (Point) -> Unit,
    onRoute: (Point) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Точки", style = MaterialTheme.typography.headlineLarge)
            Text(
                if (filtered.size == total) "$total торговых точек в округе"
                else "Найдено ${filtered.size} из $total",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
            Spacer(Modifier.height(12.dp))
            SearchField(value = query, onValueChange = onQueryChange)
            Spacer(Modifier.height(9.dp))
            FilterRow(
                district = district,
                onDistrict = onDistrict,
                photoOnly = photoOnly,
                onPhotoOnly = onPhotoOnly,
                counts = counts
            )
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${filtered.size} точек", color = Muted2, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onSortToggle, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (sortByDistance && hasLocation) "По умолчанию" else "Ближе",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = Muted2, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Ничего не найдено", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Измените запрос или фильтры", color = Muted2, fontSize = 11.5.sp)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { p ->
                    PointCard(
                        point = p,
                        distance = if (userLat != null && userLon != null)
                            formatDistance(distanceMeters(userLat, userLon, p.lat, p.lon)) else null,
                        selected = p.id == selectedId,
                        onClick = { onOpen(p) },
                        onRoute = { onRoute(p) }
                    )
                }
            }
        }
    }
}
